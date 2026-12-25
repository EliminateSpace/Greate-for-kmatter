package electrolyte.greate.content.kinetics.machine;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredKineticBlockEntity;
import electrolyte.greate.content.processing.recipe.TieredProcessingRecipe;
import electrolyte.greate.foundation.item.GreateItemHelper;
import electrolyte.greate.foundation.recipe.MachineTuning;
import electrolyte.greate.foundation.recipe.TieredRecipeHelper;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableInt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 新单方块机器的公共核心：
 * - 档位/配方等级过滤、最低转速、档位默认应力、配方级应力覆盖、护目镜信息；
 * - 默认的 Create 世界内加工适配器：机器放在置物台/传送带上方，用 BeltProcessingBehaviour 加工经过的物品。
 *   （后续需要工作盆/内部罐的机器单独替换交互适配器，不把库存假设硬塞进公共核心。）
 */
public abstract class TieredSingleBlockMachineBlockEntity extends KineticBlockEntity implements ITieredKineticBlockEntity {

    protected final MachineTier machineTier;
    protected final int tier;

    protected BeltProcessingBehaviour processingBehaviour;
    protected TieredProcessingRecipe<?> activeRecipe;
    protected double progressTicks;

    private String syncedRecipeId = "";
    private int syncedProgressTicks;

    protected TieredSingleBlockMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.machineTier = ((TieredSingleBlockMachineBlock) state.getBlock()).getMachineTier();
        this.tier = ((TieredSingleBlockMachineBlock) state.getBlock()).getTier();
    }

    /** 机器家族的配方类型（例如 greate:turning）。 */
    protected abstract RecipeType<?> getRecipeType();

    /** 护目镜进度标签（例如 Turning / Rolling / Coiling）。 */
    protected abstract String getRecipeLabel();

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        if (!shouldAddBeltProcessingBehaviour()) {
            return;
        }
        processingBehaviour = new BeltProcessingBehaviour(this);
        processingBehaviour.whenItemEnters(this::processItemEnter);
        processingBehaviour.whileItemHeld(this::processItemHeld);
        behaviours.add(processingBehaviour);
    }

    /** 两格车床由前格床身承载加工行为，后格控制器只接收委托。 */
    protected boolean shouldAddBeltProcessingBehaviour() {
        return true;
    }

    public ProcessingResult processItemEnter(TransportedItemStack item, TransportedItemStackHandlerBehaviour handler) {
        if (level == null || level.isClientSide || item.stack.isEmpty()) {
            return ProcessingResult.PASS;
        }
        // 一个工作位只保持一份加工；新物品进入时清理失效状态。
        activeRecipe = null;
        progressTicks = 0;
        Optional<TieredProcessingRecipe<?>> found = findValidRecipe(item.stack);
        if (found.isEmpty() || !canRun(found.get())) {
            return ProcessingResult.PASS;
        }
        activeRecipe = found.get();
        progressTicks = 0;
        refreshStress();
        syncProgress(true);
        return ProcessingResult.HOLD;
    }

    public ProcessingResult processItemHeld(TransportedItemStack item, TransportedItemStackHandlerBehaviour handler) {
        if (level == null || level.isClientSide) {
            return ProcessingResult.PASS;
        }
        if (activeRecipe == null) {
            return ProcessingResult.PASS;
        }
        int required = requiredCount(activeRecipe);
        if (item.stack.isEmpty() || item.stack.getCount() < required
                || !firstIngredient(activeRecipe).test(item.stack) || !canRun(activeRecipe)) {
            resetProgress();
            return ProcessingResult.PASS;
        }

        float rpm = Math.abs(getSpeed());
        float gateMinRpm = MachineTuning.effectiveMinRpm(getBlockState().getBlock(), machineTier, activeRecipe);
        if (gateMinRpm <= 0f || rpm < gateMinRpm) {
            resetProgress();
            return ProcessingResult.PASS;
        }
        // 启动门槛用 gateMinRpm；计时基准与机器档位解耦，只取配方显式 min_rpm（缺失回退方块门槛）
        float timingMinRpm = MachineTuning.timingMinRpm(activeRecipe,
                MachineTuning.blockMinRpm(getBlockState().getBlock(), machineTier));
        double rate = Math.min(1_000_000.0, (double) rpm / timingMinRpm);
        progressTicks += rate;
        if (level.getGameTime() % 2 == 0) {
            spawnProcessingParticles(item.stack);
        }

        Integer configuredTime = MachineTuning.timeAtMinTicks(activeRecipe);
        int duration = configuredTime != null && configuredTime > 0
                ? configuredTime
                : Math.max(1, activeRecipe.getProcessingDuration());
        if (progressTicks < duration) {
            if (level.getGameTime() % 10 == 0) {
                syncProgress(false);
            }
            return ProcessingResult.HOLD;
        }

        finishRecipe(item, handler, required);
        return ProcessingResult.HOLD;
    }

    private void finishRecipe(TransportedItemStack item, TransportedItemStackHandlerBehaviour handler, int required) {
        TieredProcessingRecipe<?> recipe = activeRecipe;
        List<ItemStack> results = TieredRecipeHelper.INSTANCE.getItemResults(recipe, tier);
        List<TransportedItemStack> outputs = new ArrayList<>();
        for (ItemStack result : results) {
            if (!result.isEmpty()) {
                outputs.add(withStack(item, result));
            }
        }

        TransportedItemStack remaining = item.copy();
        remaining.stack = item.stack.copy();
        remaining.stack.shrink(required);

        if (remaining.stack.isEmpty()) {
            if (outputs.isEmpty()) {
                handler.handleProcessingOnItem(item, TransportedResult.removeItem());
            } else {
                handler.handleProcessingOnItem(item, TransportedResult.convertTo(outputs));
            }
        } else {
            remaining.locked = true;
            if (outputs.isEmpty()) {
                handler.handleProcessingOnItem(item, TransportedResult.convertTo(remaining));
            } else {
                handler.handleProcessingOnItem(item, TransportedResult.convertToAndLeaveHeld(outputs, remaining));
            }
        }

        activeRecipe = null;
        progressTicks = 0;
        refreshStress();
        syncProgress(true);
    }

    /** 粒子发射位置：默认是机器所在格（车床取前格床身所在格）。 */
    protected BlockPos getParticleSourcePos() {
        return worldPosition;
    }

    /** 加工进行中生成类似 Create 石磨/搅拌器的输入物品碎屑粒子。 */
    protected void spawnProcessingParticles(ItemStack stack) {
        if (!(level instanceof ServerLevel serverLevel) || stack.isEmpty()) {
            return;
        }
        BlockPos pos = getParticleSourcePos();
        ItemParticleOption data = new ItemParticleOption(ParticleTypes.ITEM, stack.copyWithCount(1));
        serverLevel.sendParticles(data,
                pos.getX() + 0.5, pos.getY() + 1.02, pos.getZ() + 0.5,
                1, 0.3, 0.04, 0.3, 0.06);
    }

    private TransportedItemStack withStack(TransportedItemStack template, ItemStack stack) {
        TransportedItemStack copy = template.copy();
        copy.stack = stack.copy();
        copy.clearFanProcessingData();
        copy.locked = true;
        copy.angle = BeltHelper.isItemUpright(stack) ? 180 : template.angle;
        return copy;
    }

    protected Optional<TieredProcessingRecipe<?>> findValidRecipe(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return Optional.empty();
        }
        for (Recipe<?> recipe : level.getRecipeManager().getRecipes()) {
            if (recipe.getType() != getRecipeType() || !(recipe instanceof TieredProcessingRecipe<?> tiered)) {
                continue;
            }
            if (tiered.getRecipeTier() > tier || tiered.getIngredients().isEmpty()) {
                continue;
            }
            Pair<Ingredient, MutableInt> first = GreateItemHelper.condenseIngredients(tiered.getIngredients()).get(0);
            if (first.getFirst().test(stack) && stack.getCount() >= first.getSecond().getValue()) {
                return Optional.of(tiered);
            }
        }
        return Optional.empty();
    }

    protected Ingredient firstIngredient(TieredProcessingRecipe<?> recipe) {
        return GreateItemHelper.condenseIngredients(recipe.getIngredients()).get(0).getFirst();
    }

    protected int requiredCount(TieredProcessingRecipe<?> recipe) {
        return GreateItemHelper.condenseIngredients(recipe.getIngredients()).get(0).getSecond().getValue();
    }

    protected boolean canRun(Recipe<?> recipe) {
        if (level == null || level.isClientSide || isOverStressed()) {
            return false;
        }
        float rpm = Math.abs(getSpeed());
        if (rpm <= 0f) {
            return false;
        }
        return rpm >= MachineTuning.effectiveMinRpm(getBlockState().getBlock(), machineTier, recipe);
    }

    protected void resetProgress() {
        boolean hadRecipe = activeRecipe != null;
        activeRecipe = null;
        progressTicks = 0;
        if (hadRecipe) {
            refreshStress();
            syncProgress(true);
        }
    }

    protected void syncProgress(boolean force) {
        String id = activeRecipe == null ? "" : activeRecipe.getId().toString();
        int progress = (int) progressTicks;
        if (!force && id.equals(syncedRecipeId) && progress == syncedProgressTicks) {
            return;
        }
        syncedRecipeId = id;
        syncedProgressTicks = progress;
        if (level != null && !level.isClientSide) {
            sendData();
        }
    }

    protected void refreshStress() {
        if (level == null || level.isClientSide) {
            return;
        }
        if (hasNetwork()) {
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
        }
    }

    @Override
    public float calculateStressApplied() {
        if (activeRecipe != null) {
            Float override = MachineTuning.recipeStressPerRpm(activeRecipe);
            if (override != null) {
                lastStressApplied = override;
                return override;
            }
        }
        return super.calculateStressApplied();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        Material material = machineTier.material();
        ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, material, speed);
        tooltip.add(Component.literal(" Tier: T" + machineTier.projectTier() + " (threshold "
                + MachineTuning.blockMinRpm(getBlockState().getBlock(), machineTier) + " RPM)"));
        if (!syncedRecipeId.isEmpty()) {
            Integer configuredTime = activeRecipe == null ? null : MachineTuning.timeAtMinTicks(activeRecipe);
            int duration = configuredTime != null && configuredTime > 0
                    ? configuredTime
                    : (activeRecipe != null ? Math.max(1, activeRecipe.getProcessingDuration()) : 0);
            tooltip.add(Component.literal(" " + getRecipeLabel() + ": " + syncedProgressTicks + "/" + duration + "t"));
        }
        return true;
    }

    @Override
    protected void write(CompoundTag tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        tag.putString("KmRecipe", activeRecipe == null ? "" : activeRecipe.getId().toString());
        tag.putDouble("KmProgress", progressTicks);
        Integer configuredTime = activeRecipe == null ? null : MachineTuning.timeAtMinTicks(activeRecipe);
        tag.putInt("KmDuration", configuredTime != null && configuredTime > 0
                ? configuredTime
                : (activeRecipe != null ? activeRecipe.getProcessingDuration() : 0));
    }

    @Override
    protected void read(CompoundTag tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        syncedRecipeId = tag.getString("KmRecipe");
        syncedProgressTicks = (int) tag.getDouble("KmProgress");
    }
}
