package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;
import electrolyte.greate.content.kinetics.deployer.TieredDeployerBlock;
import electrolyte.greate.infrastructure.config.GStress;
import net.minecraft.world.level.material.MapColor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static electrolyte.greate.registry.GreateMaterials.*;

public class Deployers {

    public static final List<Material> TIER_MATERIALS = List.of(
            AndesiteAlloy, Brass, Steel, Aluminium, StainlessSteel, Titanium, TungstenSteel, Neutronium
    );
    public static final Map<Material, BlockEntry<TieredDeployerBlock>> DEPLOYERS = new LinkedHashMap<>();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        for (Material material : TIER_MATERIALS) {
            int tier = material.getProperty(GreatePropertyKeys.KINETIC).getTier();
            BlockEntry<TieredDeployerBlock> entry = GreateRegistries.REGISTRATE
                    .block(material.getName() + "_deployer", p -> new TieredDeployerBlock(p, material))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL).noLootTable())
                    .transform(TagGen.axeOrPickaxe())
                    .transform(GStress.setImpact(4.0))
                    .blockstate(NonNullBiConsumer.noop())
                    .onRegister(c -> c.setTier(tier))
                    .item()
                    .model(NonNullBiConsumer.noop()).build()
                    .register();
            DEPLOYERS.put(material, entry);
        }
    }
}
