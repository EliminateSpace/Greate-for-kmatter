package electrolyte.greate.content.kinetics.rolling;

import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.machine.LowerBeltProcessingBlock;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TieredRollingMillBlock extends TieredSingleBlockMachineBlock implements IBE<TieredRollingMillBlockEntity>, LowerBeltProcessingBlock {

    public TieredRollingMillBlock(Properties properties, MachineTier machineTier) {
        super(properties, machineTier);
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
