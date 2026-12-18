package electrolyte.greate.content.kinetics.kinetichatch;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * 单方块动能能量仓原型。
 * 继承 Create 的 ShaftBlock，保证它能接入动力网络；
 * 外观/模型后续可以独立换成“能量仓”外壳，不影响动力逻辑。
 */
public class KineticEnergyHatchBlock extends ShaftBlock {

    private final KineticHatchTier hatchTier;

    public KineticEnergyHatchBlock(Properties properties, KineticHatchTier hatchTier) {
        super(properties);
        this.hatchTier = hatchTier;
    }

    public KineticHatchTier getHatchTier() {
        return hatchTier;
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.KINETIC_ENERGY_HATCH.get();
    }
}
