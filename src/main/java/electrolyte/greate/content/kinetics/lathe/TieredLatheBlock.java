package electrolyte.greate.content.kinetics.lathe;

import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class TieredLatheBlock extends TieredSingleBlockMachineBlock implements IBE<TieredLatheBlockEntity> {

    public TieredLatheBlock(Properties properties, MachineTier machineTier) {
        super(properties, machineTier);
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
