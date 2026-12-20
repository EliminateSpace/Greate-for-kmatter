package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.AllTags;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import electrolyte.greate.foundation.client.models.CasingCTType;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.decoration.TieredCasingBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SoundType;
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
    public static final Map<Material, CTSpriteShiftEntry> CASING_SHIFTS = new LinkedHashMap<>();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        for (Material material : TIER_MATERIALS) {
            CTSpriteShiftEntry shift = shiftFor(material);
            // 照 Create 的铜/黄铜/安山/列车机壳注册：casing 标签 + CT + Connectivity
            BlockEntry<TieredCasingBlock> entry = GreateRegistries.REGISTRATE
                    .block(material.getName() + "_casing", p -> new TieredCasingBlock(p, material))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.STONE).noLootTable().sound(SoundType.WOOD))
                    .transform(TagGen.axeOrPickaxe())
                    .tag(AllTags.AllBlockTags.CASING.tag)
                    .blockstate(NonNullBiConsumer.noop())
                    .item()
                    .tag(AllTags.AllItemTags.CASING.tag)
                    .model(NonNullBiConsumer.noop()).build()
                    .register();
            CASINGS.put(material, entry);
        }
    }

    /** 材料对应的机壳 CT shift：安山/黄铜沿用 Create，其余使用 Greate 的机壳连接图集。 */
    public static CTSpriteShiftEntry shiftFor(Material material) {
        if (material == AndesiteAlloy) return AllSpriteShifts.ANDESITE_CASING;
        if (material == Brass) return AllSpriteShifts.BRASS_CASING;
        CTSpriteShiftEntry existing = CASING_SHIFTS.get(material);
        if (existing != null) return existing;
        CTSpriteShiftEntry shift = CTSpriteShifter.getCT(CasingCTType.INSTANCE,
                Greate.id("block/" + material.getName() + "_casing"),
                Greate.id("block/" + material.getName() + "_casing_connected"));
        CASING_SHIFTS.put(material, shift);
        return shift;
    }

    /** 材料对应的实际机壳方块贴图。 */
    public static ResourceLocation casingTextureFor(Material material) {
        if (material == AndesiteAlloy) return Create.asResource("block/andesite_casing");
        if (material == Brass) return Create.asResource("block/brass_casing");
        return Greate.id("block/" + material.getName() + "_casing");
    }
}
