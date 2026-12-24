package electrolyte.greate.content.kinetics.rolling;

import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.machine.LowerBeltProcessingBlock;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TieredRollingMillBlock extends TieredSingleBlockMachineBlock implements IBE<TieredRollingMillBlockEntity>, LowerBeltProcessingBlock {

    public TieredRollingMillBlock(Properties properties, MachineTier machineTier) {
        super(properties, machineTier);
    }

    /** 放置时识别相邻轴所在方向，自动调整朝向使左右侧辊轴与相邻轴同轴。 */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        Direction preferred = getPreferredHorizontalFacing(context);
        if (preferred != null && getRotationAxis(state) != preferred.getAxis()) {
            state = state.setValue(HORIZONTAL_FACING, state.getValue(HORIZONTAL_FACING).getClockWise());
        }
        return state;
    }

    /** 轧机转轴与上下双辊同轴：沿机器左右方向，而不是前后朝向。 */
    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getClockWise().getAxis();
    }

    /** 左右两侧均可进轴，双侧贯通。 */
    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<TieredRollingMillBlockEntity> getBlockEntityClass() {
        return TieredRollingMillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TieredRollingMillBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.TIERED_ROLLING_MILL.get();
    }
}
