package electrolyte.greate.content.kinetics.coiler;

import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.machine.LowerBeltProcessingBlock;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class TieredCoilerBlock extends TieredSingleBlockMachineBlock implements IBE<TieredCoilerBlockEntity>, LowerBeltProcessingBlock {

    public TieredCoilerBlock(Properties properties, MachineTier machineTier) {
        super(properties, machineTier);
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
