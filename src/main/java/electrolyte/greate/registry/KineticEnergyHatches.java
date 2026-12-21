package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlock;
import electrolyte.greate.content.kinetics.kinetichatch.KineticHatchTier;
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

    public static final BlockEntry<KineticEnergyHatchBlock> MV = GreateRegistries.REGISTRATE
            .block("mv_kinetic_energy_hatch", p -> new KineticEnergyHatchBlock(p, KineticHatchTier.MV))
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.METAL))
            .transform(TagGen.axeOrPickaxe())
            .onRegister(block -> PartAbility.INPUT_ENERGY.register(KineticHatchTier.MV.gtTier(), block))
            .blockstate(NonNullBiConsumer.noop())
            .item()
            .model(NonNullBiConsumer.noop()).build()
            .register();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
    }
}
