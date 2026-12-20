package electrolyte.greate.content.gtceu.machines.statusdetector;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import electrolyte.greate.registry.ModBlockEntityTypes;
import electrolyte.greate.util.DirectionRotations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 多方块状态检测器：
 * - 模式 A（pulse_mode=true）：配方完成时输出 1 tick 强度 15 的红石脉冲
 * - 模式 B（pulse_mode=false）：控制器运行时输出 15，其余为 0
 * 只有 FACING 那一面有指示灯并输出红石信号；空手右键切换模式，扳手旋转。
 */
public class MultiblockStatusDetectorBlock extends Block implements EntityBlock, IWrenchable {

    public static final BooleanProperty PULSE_MODE = BooleanProperty.create("pulse_mode");
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public MultiblockStatusDetectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(PULSE_MODE, true)
                .setValue(FORMED, false)
                .setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PULSE_MODE, FORMED, FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;
        // 以点击面为轴，从该面外侧看顺时针旋转 90°
        Direction clicked = context.getClickedFace();
        Direction next = DirectionRotations.clockwiseAround(state.getValue(FACING), clicked);
        context.getLevel().setBlock(context.getClickedPos(), state.setValue(FACING, next), 3);
        IWrenchable.playRotateSound(context.getLevel(), context.getClickedPos());
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        // 原版 getSignal 的 side 是“从接收方指向信号源”的方向。
        // 指示灯在 FACING 那一面，所以接收方在 FACING 方向时，side 是 FACING 的反方向。
        if (side != state.getValue(FACING).getOpposite()) return 0;
        if (level.getBlockEntity(pos) instanceof MultiblockStatusDetectorBlockEntity detector) {
            return detector.getRedstoneOutput();
        }
        return 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return getSignal(state, level, pos, side);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide) {
            boolean next = !state.getValue(PULSE_MODE);
            level.setBlock(pos, state.setValue(PULSE_MODE, next), 3);
            player.displayClientMessage(Component.translatable(next
                    ? "greate.status_detector.mode.pulse"
                    : "greate.status_detector.mode.running"), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntityTypes.STATUS_DETECTOR.get().create(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (lvl, pos, st, be) -> {
            if (be instanceof MultiblockStatusDetectorBlockEntity detector) detector.tick();
        };
    }
}
