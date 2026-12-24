package electrolyte.greate.registry;

import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.content.kinetics.rolling.TieredRollingMillBlock;
import electrolyte.greate.infrastructure.config.GStress;
import net.minecraft.world.level.material.MapColor;

/**
 * 双辊轧机：T0→T7 八档，按 MachineTier 的材料/转速/应力表注册。
 * 单方块、世界内加工；外观模型由资源文件按档位材料生成。
 */
public class RollingMills {

    public static final BlockEntry<TieredRollingMillBlock>[] ROLLING_MILLS = new BlockEntry[8];

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        for (MachineTier tier : MachineTier.values()) {
            ROLLING_MILLS[tier.projectTier()] = rollingMill(tier);
        }
    }

    private static BlockEntry<TieredRollingMillBlock> rollingMill(MachineTier machineTier) {
        return GreateRegistries.REGISTRATE
                .block(machineTier.materialName() + "_rolling_mill", p -> new TieredRollingMillBlock(p, machineTier))
                .initialProperties(SharedProperties::stone)
                .properties(p -> p.noOcclusion().mapColor(MapColor.METAL))
                .transform(TagGen.axeOrPickaxe())
                .transform(GStress.setImpact(machineTier.stressImpact()))
                .onRegister(block -> block.setTier(machineTier.greateTier()))
                .blockstate(NonNullBiConsumer.noop())
                .item()
                .model(NonNullBiConsumer.noop()).build()
                .register();
    }

    public static BlockEntry<TieredRollingMillBlock> rollingMillForRecipeTier(int greateTier) {
        return ROLLING_MILLS[MachineTier.fromGreateTier(greateTier).projectTier()];
    }
}
