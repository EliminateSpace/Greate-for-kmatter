package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;
import electrolyte.greate.content.kinetics.sequencer.TieredSequencedGearshiftBlock;
import electrolyte.greate.infrastructure.config.GStress;
import net.minecraft.world.level.material.MapColor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static electrolyte.greate.registry.GreateMaterials.*;

public class SequencedGearshifts {

    public static final List<Material> TIER_MATERIALS = List.of(
            AndesiteAlloy, Brass, Steel, Aluminium, StainlessSteel, Titanium, TungstenSteel, Neutronium
    );
    public static final Map<Material, BlockEntry<TieredSequencedGearshiftBlock>> SEQUENCERS = new LinkedHashMap<>();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        for (Material material : TIER_MATERIALS) {
            int tier = material.getProperty(GreatePropertyKeys.KINETIC).getTier();
            BlockEntry<TieredSequencedGearshiftBlock> entry = GreateRegistries.REGISTRATE
                    .block(material.getName() + "_sequenced_gearshift", p -> new TieredSequencedGearshiftBlock(p, material))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL).noLootTable())
                    .transform(TagGen.axeOrPickaxe())
                    .transform(GStress.setImpact(0.0))
                    .blockstate(NonNullBiConsumer.noop())
                    .onRegister(c -> c.setTier(tier))
                    .item()
                    .model(NonNullBiConsumer.noop()).build()
                    .register();
            SEQUENCERS.put(material, entry);
        }
    }
}
