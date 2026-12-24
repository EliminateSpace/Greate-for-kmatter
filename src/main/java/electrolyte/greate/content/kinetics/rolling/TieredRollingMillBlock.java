package electrolyte.greate.content.kinetics.rolling;

import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class TieredRollingMillBlock extends TieredSingleBlockMachineBlock implements IBE<TieredRollingMillBlockEntity> {

    public TieredRollingMillBlock(Properties properties, MachineTier machineTier) {
        super(properties, machineTier);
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
