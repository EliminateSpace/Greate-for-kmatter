package electrolyte.greate.registry;

import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.kinetics.lathe.TieredLatheBedBlock;
import electrolyte.greate.content.kinetics.lathe.TieredLatheBlock;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import electrolyte.greate.infrastructure.config.GStress;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * 车床：T0→T7 八档，按 MachineTier 的材料/转速/应力表注册。
 * 外观模型由资源文件按档位材料生成；方块实体共用一个 TieredLatheBlockEntity。
 */
public class Lathes {

    public static final BlockEntry<TieredLatheBlock>[] LATHES = new BlockEntry[8];
    public static BlockEntry<TieredLatheBedBlock> LATHE_BED;

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        LATHE_BED = GreateRegistries.REGISTRATE
                .block("lathe_bed", TieredLatheBedBlock::new)
                .initialProperties(SharedProperties::stone)
                .properties(p -> p.noOcclusion()
                        .noLootTable()
                        .mapColor(MapColor.METAL)
                        .pushReaction(PushReaction.BLOCK))
                .blockstate(NonNullBiConsumer.noop())
                .register();
        for (MachineTier tier : MachineTier.values()) {
            LATHES[tier.projectTier()] = lathe(tier);
        }
    }

    private static BlockEntry<TieredLatheBlock> lathe(MachineTier machineTier) {
        return GreateRegistries.REGISTRATE
                .block(machineTier.materialName() + "_lathe", p -> new TieredLatheBlock(p, machineTier))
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

    public static BlockEntry<TieredLatheBlock> latheForRecipeTier(int greateTier) {
        return LATHES[MachineTier.fromGreateTier(greateTier).projectTier()];
    }
}
