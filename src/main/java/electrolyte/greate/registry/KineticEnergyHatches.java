package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.foundation.data.CreateRegistrate;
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
            .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(AllSpriteShifts.BRASS_CASING)))
            .onRegister(CreateRegistrate.casingConnectivity((block, c) -> c.makeCasing(block, AllSpriteShifts.BRASS_CASING)))
            .blockstate(NonNullBiConsumer.noop())
            .item()
            .model(NonNullBiConsumer.noop()).build()
            .register();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
    }
}
