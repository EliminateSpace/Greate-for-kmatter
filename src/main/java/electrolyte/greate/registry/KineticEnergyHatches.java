package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.kinetics.kinetichatch.HatchCasing;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlock;
import electrolyte.greate.content.kinetics.kinetichatch.KineticHatchTier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;

public class KineticEnergyHatches {

    public static final BlockEntry<KineticEnergyHatchBlock> LLS = GreateRegistries.REGISTRATE
            .block("lls_kinetic_energy_hatch", p -> new KineticEnergyHatchBlock(p, KineticHatchTier.LLS, HatchCasing.BRASS))
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.METAL))
            .transform(TagGen.axeOrPickaxe())
            .onRegister(block -> PartAbility.INPUT_ENERGY.register(KineticHatchTier.LLS.gtTier(), block))
            .blockstate(NonNullBiConsumer.noop())
            .item()
            .model(NonNullBiConsumer.noop()).build()
            .register();

    public static final BlockEntry<KineticEnergyHatchBlock> LS = GreateRegistries.REGISTRATE
            .block("ls_kinetic_energy_hatch", p -> new KineticEnergyHatchBlock(p, KineticHatchTier.LS, HatchCasing.STEEL))
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.METAL))
            .transform(TagGen.axeOrPickaxe())
            .onRegister(block -> PartAbility.INPUT_ENERGY.register(KineticHatchTier.LS.gtTier(), block))
            .blockstate(NonNullBiConsumer.noop())
            .item()
            .model(NonNullBiConsumer.noop()).build()
            .register();

    /** 未成型时动能能量仓自身默认机壳方块：LLS 黄铜、LS 钢。 */
    public static Block casingBlockFor(Block hatchBlock) {
        if (hatchBlock instanceof KineticEnergyHatchBlock hatch) {
            return hatch.getDefaultCasing().block();
        }
        return null;
    }

    /** 未成型时动能能量仓自身默认机壳 CT shift。 */
    public static CTSpriteShiftEntry casingShiftFor(Block hatchBlock) {
        if (hatchBlock instanceof KineticEnergyHatchBlock hatch) {
            return hatch.getDefaultCasing().shift();
        }
        return AllSpriteShifts.BRASS_CASING;
    }

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
    }
}
