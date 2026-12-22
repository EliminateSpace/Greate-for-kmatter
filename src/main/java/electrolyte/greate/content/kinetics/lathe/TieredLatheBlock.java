package electrolyte.greate.content.kinetics.lathe;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlock;
import electrolyte.greate.registry.Lathes;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TieredLatheBlock extends TieredSingleBlockMachineBlock implements IBE<TieredLatheBlockEntity> {

    private static final ThreadLocal<Boolean> REMOVING_COMPANION = ThreadLocal.withInitial(() -> false);

    public TieredLatheBlock(Properties properties, MachineTier machineTier) {
        super(properties, machineTier);
    }

    /** 先只让 T2 钢车床试装两格结构，其余档位保持旧单方块行为。 */
    public boolean usesTwoBlockLayout() {
        return getMachineTier().projectTier() == 2;
    }

    static boolean isRemovingCompanion() {
        return REMOVING_COMPANION.get();
    }

    static void removeCompanion(Level level, BlockPos pos) {
        if (REMOVING_COMPANION.get()) {
            return;
        }
        REMOVING_COMPANION.set(true);
        try {
            level.removeBlock(pos, false);
        } finally {
            REMOVING_COMPANION.set(false);
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredHorizontalFacing(context);
        BlockState state = preferred != null
                ? defaultBlockState().setValue(HORIZONTAL_FACING, preferred.getOpposite())
                : super.getStateForPlacement(context);
        if (state == null || !usesTwoBlockLayout()) {
            return state;
        }
        BlockPos front = context.getClickedPos().relative(state.getValue(HORIZONTAL_FACING));
        if (!context.getLevel().isInWorldBounds(front)
                || !context.getLevel().getBlockState(front).canBeReplaced(context)) {
            return null;
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || !usesTwoBlockLayout()) {
            return;
        }
        BlockPos front = pos.relative(state.getValue(HORIZONTAL_FACING));
        if (!level.getBlockState(front).canBeReplaced()) {
            level.removeBlock(pos, false);
            if (placer instanceof Player player && !player.getAbilities().instabuild) {
                Block.popResource(level, pos, new ItemStack(asItem()));
            }
            return;
        }
        level.setBlock(front, Lathes.LATHE_BED.get().defaultBlockState()
                .setValue(TieredLatheBedBlock.FACING, state.getValue(HORIZONTAL_FACING))
                .setValue(TieredLatheBedBlock.TIER, getMachineTier().projectTier()), Block.UPDATE_ALL);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        if (state.getBlock() == newState.getBlock() || level.isClientSide || isMoving || isRemovingCompanion()
                || !usesTwoBlockLayout()) {
            return;
        }
        BlockPos front = pos.relative(state.getValue(HORIZONTAL_FACING));
        BlockState frontState = level.getBlockState(front);
        if (frontState.getBlock() instanceof TieredLatheBedBlock
                && frontState.getValue(TieredLatheBedBlock.FACING) == state.getValue(HORIZONTAL_FACING)
                && frontState.getValue(TieredLatheBedBlock.TIER) == getMachineTier().projectTier()) {
            removeCompanion(level, front);
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(asItem()));
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(asItem());
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(level, pos, level.getBlockState(pos), player);
        MinecraftForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            return InteractionResult.SUCCESS;
        }
        if (player == null || !player.isCreative()) {
            Block.popResource(level, pos, new ItemStack(asItem()));
        }
        state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY, true);
        level.removeBlock(pos, false);
        IWrenchable.playRemoveSound(level, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return rotateWhole(state, context.getLevel(), context.getClickedPos(), context.getClickedFace());
    }

    public InteractionResult rotateWhole(BlockState state, Level level, BlockPos pos, Direction clickedFace) {
        BlockState rotated = getRotatedBlockState(state, clickedFace);
        if (!rotated.canSurvive(level, pos)) {
            return InteractionResult.PASS;
        }
        Direction oldFacing = state.getValue(HORIZONTAL_FACING);
        Direction newFacing = rotated.getValue(HORIZONTAL_FACING);
        if (oldFacing != newFacing && usesTwoBlockLayout()) {
            BlockPos newFront = pos.relative(newFacing);
            if (!level.isInWorldBounds(newFront) || !level.getBlockState(newFront).canBeReplaced()) {
                return InteractionResult.PASS;
            }
        }
        if (!level.isClientSide) {
            if (oldFacing != newFacing && usesTwoBlockLayout()) {
                moveBed(level, state, pos, newFacing);
            }
            KineticBlockEntity.switchToBlockState(level, pos, rotated);
            if (!state.equals(rotated)) {
                IWrenchable.playRotateSound(level, pos);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private void moveBed(Level level, BlockState mainState, BlockPos mainPos, Direction newFacing) {
        Direction oldFacing = mainState.getValue(HORIZONTAL_FACING);
        BlockPos oldFront = mainPos.relative(oldFacing);
        BlockPos newFront = mainPos.relative(newFacing);
        BlockState oldFrontState = level.getBlockState(oldFront);
        if (oldFrontState.getBlock() instanceof TieredLatheBedBlock
                && oldFrontState.getValue(TieredLatheBedBlock.FACING) == oldFacing
                && oldFrontState.getValue(TieredLatheBedBlock.TIER) == getMachineTier().projectTier()) {
            removeCompanion(level, oldFront);
        }
        if (newFront.equals(oldFront)) {
            return;
        }
        level.setBlock(newFront, Lathes.LATHE_BED.get().defaultBlockState()
                .setValue(TieredLatheBedBlock.FACING, newFacing)
                .setValue(TieredLatheBedBlock.TIER, getMachineTier().projectTier()), Block.UPDATE_ALL);
    }

    @Override
    public Class<TieredLatheBlockEntity> getBlockEntityClass() {
        return TieredLatheBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TieredLatheBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.TIERED_LATHE.get();
    }
}
