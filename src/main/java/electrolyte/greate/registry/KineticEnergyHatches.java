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
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlock;
import electrolyte.greate.content.kinetics.kinetichatch.KineticHatchTier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;

public class KineticEnergyHatches {

    public static final BlockEntry<KineticEnergyHatchBlock> LLS = GreateRegistries.REGISTRATE
            .block("lls_kinetic_energy_hatch", p -> new KineticEnergyHatchBlock(p, KineticHatchTier.LLS))
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.METAL))
            .transform(TagGen.axeOrPickaxe())
            .onRegister(block -> PartAbility.INPUT_ENERGY.register(KineticHatchTier.LLS.gtTier(), block))
            .blockstate(NonNullBiConsumer.noop())
            .item()
            .model(NonNullBiConsumer.noop()).build()
            .register();

    public static final BlockEntry<KineticEnergyHatchBlock> LS = GreateRegistries.REGISTRATE
            .block("ls_kinetic_energy_hatch", p -> new KineticEnergyHatchBlock(p, KineticHatchTier.LS))
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.METAL))
            .transform(TagGen.axeOrPickaxe())
            .onRegister(block -> PartAbility.INPUT_ENERGY.register(KineticHatchTier.LS.gtTier(), block))
            .blockstate(NonNullBiConsumer.noop())
            .item()
            .model(NonNullBiConsumer.noop()).build()
            .register();

    /** 动能能量仓对应的机壳方块：LLS 是黄铜机壳，LS 是钢机壳。 */
    public static Block casingBlockFor(Block hatchBlock) {
        if (hatchBlock == LLS.get()) {
            return AllBlocks.BRASS_CASING.get();
        }
        if (hatchBlock == LS.get()) {
            return Casings.CASINGS.get(GTMaterials.Steel).get();
        }
        return null;
    }

    /** 动能能量仓对应的机壳 CT shift。 */
    public static CTSpriteShiftEntry casingShiftFor(Block hatchBlock) {
        if (hatchBlock == LS.get()) {
            return Casings.shiftFor(GTMaterials.Steel);
        }
        return AllSpriteShifts.BRASS_CASING;
    }

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
    }
}
