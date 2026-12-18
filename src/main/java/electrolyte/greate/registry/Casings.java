package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.decoration.TieredCasingBlock;
import net.minecraft.world.level.material.MapColor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static electrolyte.greate.registry.GreateMaterials.*;

public class Casings {

    public static final List<Material> TIER_MATERIALS = List.of(
            Steel, Aluminium, StainlessSteel, Titanium, TungstenSteel, Neutronium
    );
    public static final Map<Material, BlockEntry<TieredCasingBlock>> CASINGS = new LinkedHashMap<>();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        for (Material material : TIER_MATERIALS) {
            BlockEntry<TieredCasingBlock> entry = GreateRegistries.REGISTRATE
                    .block(material.getName() + "_casing", p -> new TieredCasingBlock(p, material))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.STONE).noLootTable())
                    .transform(TagGen.axeOrPickaxe())
                    .blockstate(NonNullBiConsumer.noop())
                    .item()
                    .model(NonNullBiConsumer.noop()).build()
                    .register();
            CASINGS.put(material, entry);
        }
    }
}
