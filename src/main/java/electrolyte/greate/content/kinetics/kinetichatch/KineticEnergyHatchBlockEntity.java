package electrolyte.greate.content.kinetics.kinetichatch;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.client.model.machine.MachineRenderState;
import net.minecraft.core.Direction;
import com.lowdragmc.lowdraglib.syncdata.managed.MultiManagedStorage;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;

import java.util.Comparator;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * 单方块动能能量仓原型：
 * - 继承 KineticBlockEntity，接入 Create 动力网络并消耗应力
 * - 实现 IMachineBlockEntity，向 GT 暴露一个 MetaMachine 代理
 * - 代理实现 IMultiPart，让 GT 多方块把它当成能量仓部件
 */
public class KineticEnergyHatchBlockEntity extends KineticBlockEntity implements IMachineBlockEntity {

    private final KineticHatchTier tier;
    private final KineticHatchMetaMachine metaMachine;
    private final NotifiableEnergyContainer energyContainer;
    private final SortedSet<IMultiController> controllers =
            new TreeSet<>(Comparator.comparing(controller -> controller.self().getPos()));
    private final MultiManagedStorage rootStorage = new MultiManagedStorage();

    private MachineRenderState renderState;
    private float syncedStressImpact = 0.0f;
    private float lastSyncedImpact = -1.0f;

    public KineticEnergyHatchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.tier = ((KineticEnergyHatchBlock) state.getBlock()).getHatchTier();
        this.metaMachine = new KineticHatchMetaMachine(this);
        this.energyContainer = NotifiableEnergyContainer.receiverContainer(
                metaMachine, tier.capacity(), tier.voltage(), tier.amperage());
    }

    public KineticHatchTier getHatchTier() {
        return tier;
    }

    /** 成型后像总线一样跟随控制器 partAppearance；未成型保留自身默认机壳且不与周围融合。 */
    private void syncFormedAppearance() {
        boolean formed = isFormed();
        KineticEnergyHatchBlock block = (KineticEnergyHatchBlock) getBlockState().getBlock();
        HatchCasing appearance = block.getDefaultCasing();
        if (formed) {
            var state = metaMachine.getFormedAppearance(getBlockState(), worldPosition, null);
            if (state != null) {
                HatchCasing matched = HatchCasing.fromBlock(state.getBlock());
                if (matched != null) {
                    appearance = matched;
                }
            }
        }
        if (getBlockState().getValue(KineticEnergyHatchBlock.FORMED) != formed
                || getBlockState().getValue(KineticEnergyHatchBlock.APPEARANCE) != appearance) {
            level.setBlock(worldPosition, getBlockState()
                    .setValue(KineticEnergyHatchBlock.FORMED, formed)
                    .setValue(KineticEnergyHatchBlock.APPEARANCE, appearance), 3);
        }
    }

    public NotifiableEnergyContainer getEnergyContainer() {
        return energyContainer;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;
        syncFormedAppearance();

        long capacity = dynamicCapacity();
        if (energyContainer.getEnergyCapacity() != capacity) {
            energyContainer.resetBasicInfo(capacity, tier.voltage(), tier.amperage(), 0L, 0L);
            if (energyContainer.getEnergyStored() > capacity) {
                energyContainer.setEnergyStored(capacity);
            }
        }
        float impact = calculateStressApplied();
        if (impact != lastSyncedImpact) {
            lastSyncedImpact = impact;
            sendData();
        }
        if (capacity <= 0) {
            energyContainer.setEnergyStored(0L);
            return;
        }
        if (getSpeed() == 0 || isOverStressed()) return;

        long euPerTick = Math.round(tier.euPerTickAt64Rpm() * Math.abs(getSpeed()) / 64.0);
        euPerTick = Math.min(euPerTick, capacity);
        if (euPerTick > 0) {
            energyContainer.addEnergy(euPerTick);
            // 护目镜/客户端需要看到真实储量，每秒同步一次即可
            if (level.getGameTime() % 20 == 0) {
                sendData();
            }
        }
    }

    /**
     * 缓冲容量：
     * - 没有控制器 / 机器里没有输入：0
     * - 有输入、还没有配方：本等级满输入，用于启动配方
     * - 配方运行中/等待能量：等于配方每 tick 消耗的 EU
     */
    private long dynamicCapacity() {
        RecipeLogic logic = activeRecipeLogic();
        if (logic != null) {
            return Math.max(1L, logic.getLastRecipe().getInputEUt().getTotalEU());
        }
        if (hasInputItems()) {
            return tier.voltage() * tier.amperage();
        }
        return 0L;
    }

    private RecipeLogic activeRecipeLogic() {
        for (IMultiController controller : controllers) {
            if (!(controller.self() instanceof WorkableMultiblockMachine workable)) continue;
            RecipeLogic logic = workable.getRecipeLogic();
            if (logic.getLastRecipe() == null) continue;
            if (logic.getStatus() == RecipeLogic.Status.WORKING
                    || logic.getStatus() == RecipeLogic.Status.WAITING) {
                return logic;
            }
        }
        return null;
    }

    /** 机器里是否有输入物品；有输入才进入“搜索配方”状态并消耗启动应力。 */
    private boolean hasInputItems() {
        for (IMultiController controller : controllers) {
            if (!(controller.self() instanceof WorkableMultiblockMachine workable)) continue;
            for (IMultiPart part : workable.getParts()) {
                for (RecipeHandlerList handlerList : part.getRecipeHandlers()) {
                    if (handlerList.getHandlerIO() != IO.IN && handlerList.getHandlerIO() != IO.BOTH) continue;
                    for (IRecipeHandler<?> handler : handlerList.getCapability(ItemRecipeCapability.CAP)) {
                        if (!(handler instanceof IItemHandler itemHandler)) continue;
                        for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
                            if (!itemHandler.getStackInSlot(slot).isEmpty()) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override
    protected void write(net.minecraft.nbt.CompoundTag tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        tag.putLong("KmEu", energyContainer.getEnergyStored());
        tag.putLong("KmEuCap", energyContainer.getEnergyCapacity());
        tag.putFloat("KmImpact", calculateStressApplied());
    }

    @Override
    protected void read(net.minecraft.nbt.CompoundTag tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        if (tag.contains("KmEuCap")) {
            long capacity = tag.getLong("KmEuCap");
            energyContainer.resetBasicInfo(capacity, tier.voltage(), tier.amperage(), 0L, 0L);
        }
        if (tag.contains("KmEu")) {
            energyContainer.setEnergyStored(tag.getLong("KmEu"));
        }
        if (tag.contains("KmImpact")) {
            syncedStressImpact = tag.getFloat("KmImpact");
            lastSyncedImpact = syncedStressImpact;
        }
    }

    @Override
    public float calculateStressApplied() {
        if (level != null && level.isClientSide) {
            return syncedStressImpact;
        }
        boolean activeOrStarting = activeRecipeLogic() != null || hasInputItems();
        float impact = activeOrStarting ? tier.stressImpact() : 0.0f;
        this.lastStressApplied = impact;
        return impact;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        // 空闲时 Create 不输出动力学行，单独一行会和护目镜图标重叠；先补一行空行。
        if (!added) {
            tooltip.add(Component.literal(" "));
        }
        // 与 Create forGoggles 的 4px 基础缩进对齐（一个空格）
        tooltip.add(Component.literal(" EU: " + energyContainer.getEnergyStored()
                + " / " + energyContainer.getEnergyCapacity()));
        return true;
    }

    // ---- IMachineBlockEntity ----

    @Override
    public MetaMachine getMetaMachine() {
        return metaMachine;
    }

    @Override
    public MachineRenderState getRenderState() {
        return renderState;
    }

    @Override
    public void setRenderState(MachineRenderState renderState) {
        this.renderState = renderState;
    }

    @Override
    public long getOffset() {
        return 0;
    }

    @Override
    public MultiManagedStorage getRootStorage() {
        return rootStorage;
    }

    // ---- 供代理调用的多方块部件状态 ----

    public boolean hasController(BlockPos controllerPos) {
        return controllers.stream().anyMatch(controller -> controller.self().getPos().equals(controllerPos));
    }

    public boolean isFormed() {
        return controllers.stream().anyMatch(IMultiController::isFormed);
    }

    public SortedSet<IMultiController> getControllers() {
        return controllers;
    }

    public void addedToController(IMultiController controller) {
        controllers.add(controller);
    }

    public void removedFromController(IMultiController controller) {
        controllers.remove(controller);
    }

    /** 代理：让 GT 看到一个 MetaMachine + IMultiPart + IEnergyContainer。 */
    public static class KineticHatchMetaMachine extends MetaMachine implements IMultiPart, IEnergyContainer {

        private final KineticEnergyHatchBlockEntity hatch;

        public KineticHatchMetaMachine(KineticEnergyHatchBlockEntity hatch) {
            super(hatch);
            this.hatch = hatch;
        }

        @Override
        public boolean hasController(BlockPos controllerPos) {
            return hatch.hasController(controllerPos);
        }

        @Override
        public boolean isFormed() {
            return hatch.isFormed();
        }

        @Override
        public SortedSet<IMultiController> getControllers() {
            return hatch.getControllers();
        }

        @Override
        public void removedFromController(IMultiController controller) {
            hatch.removedFromController(controller);
        }

        @Override
        public void addedToController(IMultiController controller) {
            hatch.addedToController(controller);
        }

        @Override
        public List<RecipeHandlerList> getRecipeHandlers() {
            return List.of(RecipeHandlerList.of(IO.IN, hatch.getEnergyContainer()));
        }

        @Override
        public boolean replacePartModelWhenFormed() {
            return false;
        }

        @Override
        public MachineRenderState getRenderState() {
            MachineRenderState state = hatch.getRenderState();
            if (state != null) {
                return state;
            }
            // GT 的 notifyStatusChanged() 会对每个部件调用 getRenderState() 再 setValue；
            // 这里借用控制器的已初始化 render state，避免自建 StateHolder 时属性表未初始化。
            return hatch.getControllers().stream().findFirst()
                    .map(controller -> controller.self().getRenderState())
                    .orElse(null);
        }

        // ---- IEnergyContainer：让 WorkableElectricMultiblockMachine 的 getEnergyContainer() 能收集到 ----

        @Override
        public long acceptEnergyFromNetwork(Direction side, long voltage, long amperage) {
            return hatch.getEnergyContainer().acceptEnergyFromNetwork(side, voltage, amperage);
        }

        @Override
        public boolean inputsEnergy(Direction side) {
            return hatch.getEnergyContainer().inputsEnergy(side);
        }

        @Override
        public long changeEnergy(long amount) {
            return hatch.getEnergyContainer().changeEnergy(amount);
        }

        @Override
        public long getEnergyStored() {
            return hatch.getEnergyContainer().getEnergyStored();
        }

        @Override
        public long getEnergyCapacity() {
            return hatch.getEnergyContainer().getEnergyCapacity();
        }

        @Override
        public long getInputAmperage() {
            return hatch.getEnergyContainer().getInputAmperage();
        }

        @Override
        public long getInputVoltage() {
            return hatch.getEnergyContainer().getInputVoltage();
        }
    }
}
