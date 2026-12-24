package electrolyte.greate.content.kinetics.coiler;

import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.machine.LowerBeltProcessingBlock;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TieredCoilerBlock extends TieredSingleBlockMachineBlock implements IBE<TieredCoilerBlockEntity>, LowerBeltProcessingBlock {

    public TieredCoilerBlock(Properties properties, MachineTier machineTier) {
        super(properties, machineTier);
    }

    /** 与车床一致：放置时让背面进轴面自动朝向相邻可连接轴所在方向。 */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredHorizontalFacing(context);
        if (preferred != null) {
            return defaultBlockState().setValue(HORIZONTAL_FACING, preferred.getOpposite());
        }
        return super.getStateForPlacement(context);
    }

    @Override
    public Class<TieredCoilerBlockEntity> getBlockEntityClass() {
        return TieredCoilerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TieredCoilerBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.TIERED_COILER.get();
    }
}
