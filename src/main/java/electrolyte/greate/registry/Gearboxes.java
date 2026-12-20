package electrolyte.greate.registry;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;
import electrolyte.greate.content.gtceu.material.KineticProperty;
import electrolyte.greate.content.kinetics.gearbox.TieredAdvancedGearboxBlock;
import electrolyte.greate.content.kinetics.gearbox.TieredElbowGearboxBlock;
import electrolyte.greate.content.kinetics.gearbox.TieredGearboxBlock;
import electrolyte.greate.content.kinetics.gearbox.TieredVerticalGearboxItem;
import electrolyte.greate.content.kinetics.gearbox.TieredVerticalSpecialGearboxItem;
import electrolyte.greate.foundation.client.models.SpecialGearboxModel;
import electrolyte.greate.foundation.client.models.GearboxModel;
import electrolyte.greate.infrastructure.config.GStress;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.LinkedHashMap;
import java.util.Map;

import static electrolyte.greate.registry.GreateTagPrefixes.gearbox;
import static electrolyte.greate.registry.GreateTagPrefixes.verticalGearbox;

public class Gearboxes {

    static ImmutableTable.Builder<TagPrefix, Material, BlockEntry<TieredGearboxBlock>> GEARBOXES_BUILDER = ImmutableTable.builder();
    static ImmutableTable.Builder<TagPrefix, Material, ItemEntry<TieredVerticalGearboxItem>> VERTICAL_GEARBOXES_BUILDER = ImmutableTable.builder();
    public static Table<TagPrefix, Material, BlockEntry<TieredGearboxBlock>> GEARBOXES;
    public static Table<TagPrefix, Material, ItemEntry<TieredVerticalGearboxItem>> VERTICAL_GEARBOXES;

    public static final Map<Material, BlockEntry<TieredAdvancedGearboxBlock>> PARALLEL_GEARBOXES = new LinkedHashMap<>();
    public static final Map<Material, BlockEntry<TieredAdvancedGearboxBlock>> SIX_WAY_GEARBOXES = new LinkedHashMap<>();
    public static final Map<Material, BlockEntry<TieredAdvancedGearboxBlock>> INVERTED_GEARBOXES = new LinkedHashMap<>();
    public static final Map<Material, BlockEntry<TieredElbowGearboxBlock>> ELBOW_GEARBOXES = new LinkedHashMap<>();
    public static final Map<Material, ItemEntry<TieredVerticalSpecialGearboxItem>> VERTICAL_PARALLEL_GEARBOXES = new LinkedHashMap<>();
    public static final Map<Material, ItemEntry<TieredVerticalSpecialGearboxItem>> VERTICAL_SIX_WAY_GEARBOXES = new LinkedHashMap<>();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        generateGearboxes();
        generateVerticalGearboxes();
        generateSpecialGearboxes();
    }

    public static void generateGearboxes() {
        for(Material mat : GTCEuAPI.materialManager.getRegisteredMaterials()) {
            if(!mat.hasProperty(GreatePropertyKeys.KINETIC)) continue;
            if(!mat.hasProperty(GreatePropertyKeys.COGWHEEL)) continue;
            KineticProperty prop = mat.getProperty(GreatePropertyKeys.KINETIC);
            int tier = prop.getTier();
            var gearboxEntry = GreateRegistries.REGISTRATE
                    .block(mat.getName() + "_gearbox", p -> new TieredGearboxBlock(p, mat))
                    .blockstate(NonNullBiConsumer.noop())
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL).pushReaction(PushReaction.PUSH_ONLY).noLootTable())
                    .transform(GStress.setNoImpact())
                    .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(Casings.shiftFor(mat))))
                    .onRegister(CreateRegistrate.casingConnectivity((gb, c) -> c.make(gb, Casings.shiftFor(mat),
                            (s, f) -> f.getAxis() == s.getValue(GearboxBlock.AXIS))))
                    .onRegister(c -> c.setTier(tier))
                    .onRegister(GearboxModel::create)
                    .item()
                    .transform(GTItems.unificationItem(gearbox, mat))
                    .model(NonNullBiConsumer.noop()).build()
                    .register();
            GEARBOXES_BUILDER.put(gearbox, mat, gearboxEntry);
        }
        GEARBOXES = GEARBOXES_BUILDER.build();
    }

    public static void generateVerticalGearboxes() {
        for(Material mat : GTCEuAPI.materialManager.getRegisteredMaterials()) {
            if(!mat.hasProperty(GreatePropertyKeys.KINETIC)) continue;
            if(!mat.hasProperty(GreatePropertyKeys.COGWHEEL)) continue;
            var gearboxEntry = GreateRegistries.REGISTRATE
                    .item(mat.getName() + "_vertical_gearbox", p -> new TieredVerticalGearboxItem(p, mat))
                    .transform(GTItems.unificationItem(verticalGearbox, mat))
                    .model(NonNullBiConsumer.noop())
                    .register();
            VERTICAL_GEARBOXES_BUILDER.put(verticalGearbox, mat, gearboxEntry);
        }
        VERTICAL_GEARBOXES = VERTICAL_GEARBOXES_BUILDER.build();
    }

    private static void generateSpecialGearboxes() {
        for (Material mat : GTCEuAPI.materialManager.getRegisteredMaterials()) {
            if (!mat.hasProperty(GreatePropertyKeys.KINETIC)) continue;
            if (!mat.hasProperty(GreatePropertyKeys.COGWHEEL)) continue;
            int tier = mat.getProperty(GreatePropertyKeys.KINETIC).getTier();

            BlockEntry<TieredAdvancedGearboxBlock> parallel = registerAdvancedGearbox(
                    mat, tier, "parallel_gearbox", TieredAdvancedGearboxBlock.Type.PARALLEL,
                    SpecialGearboxModel.Kind.PARALLEL, true);
            PARALLEL_GEARBOXES.put(mat, parallel);

            BlockEntry<TieredAdvancedGearboxBlock> sixWay = registerAdvancedGearbox(
                    mat, tier, "six_way_gearbox", TieredAdvancedGearboxBlock.Type.SIX_WAY,
                    SpecialGearboxModel.Kind.SIX_WAY, true);
            SIX_WAY_GEARBOXES.put(mat, sixWay);

            BlockEntry<TieredAdvancedGearboxBlock> inverted = registerAdvancedGearbox(
                    mat, tier, "inverted_gearbox", TieredAdvancedGearboxBlock.Type.INVERTED,
                    SpecialGearboxModel.Kind.INVERTED, false);
            INVERTED_GEARBOXES.put(mat, inverted);

            BlockEntry<TieredElbowGearboxBlock> elbow = GreateRegistries.REGISTRATE
                    .block(mat.getName() + "_l_shaped_gearbox", p -> new TieredElbowGearboxBlock(p, mat))
                    .blockstate(NonNullBiConsumer.noop())
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL).pushReaction(PushReaction.PUSH_ONLY).noLootTable())
                    .transform(GStress.setNoImpact())
                    .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(Casings.shiftFor(mat))))
                    .onRegister(CreateRegistrate.casingConnectivity((gb, c) -> c.make(gb, Casings.shiftFor(mat),
                            (s, f) -> f != s.getValue(TieredElbowGearboxBlock.PORT_A)
                                    && f != s.getValue(TieredElbowGearboxBlock.PORT_B))))
                    .onRegister(c -> c.setTier(tier))
                    .onRegister(c -> SpecialGearboxModel.create(c, mat, "l_shaped_gearbox",
                            SpecialGearboxModel.Kind.ELBOW, false, false))
                    .item()
                    .model(NonNullBiConsumer.noop()).build()
                    .register();
            ELBOW_GEARBOXES.put(mat, elbow);
        }
    }

    private static BlockEntry<TieredAdvancedGearboxBlock> registerAdvancedGearbox(
            Material mat, int tier, String suffix, TieredAdvancedGearboxBlock.Type type,
            SpecialGearboxModel.Kind kind, boolean vertical) {
        BlockEntry<TieredAdvancedGearboxBlock> block = GreateRegistries.REGISTRATE
                .block(mat.getName() + "_" + suffix, p -> new TieredAdvancedGearboxBlock(p, mat, type))
                .blockstate(NonNullBiConsumer.noop())
                .initialProperties(SharedProperties::stone)
                .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL).pushReaction(PushReaction.PUSH_ONLY).noLootTable())
                .transform(GStress.setNoImpact())
                .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(Casings.shiftFor(mat))))
                .onRegister(CreateRegistrate.casingConnectivity((gb, c) -> c.make(gb, Casings.shiftFor(mat),
                        (s, f) -> isFullFace(type, s, f))))
                .onRegister(c -> c.setTier(tier))
                .onRegister(c -> SpecialGearboxModel.create(c, mat, suffix, kind, true, vertical))
                .item()
                .model(NonNullBiConsumer.noop()).build()
                .register();

        if (vertical) {
            ItemEntry<TieredVerticalSpecialGearboxItem> item = GreateRegistries.REGISTRATE
                    .item(mat.getName() + "_vertical_" + suffix,
                            p -> new TieredVerticalSpecialGearboxItem(p, mat, block.get()))
                    .model(NonNullBiConsumer.noop())
                    .onRegister(i -> block.get().setVerticalItem(() -> i))
                    .register();
            if (type == TieredAdvancedGearboxBlock.Type.PARALLEL) {
                VERTICAL_PARALLEL_GEARBOXES.put(mat, item);
            } else if (type == TieredAdvancedGearboxBlock.Type.SIX_WAY) {
                VERTICAL_SIX_WAY_GEARBOXES.put(mat, item);
            }
        }
        return block;
    }

    private static boolean isFullFace(TieredAdvancedGearboxBlock.Type type, BlockState state, Direction face) {
        return switch (type) {
            case PARALLEL -> face.getAxis() == state.getValue(TieredAdvancedGearboxBlock.AXIS);
            case INVERTED -> face.getAxis() != state.getValue(TieredAdvancedGearboxBlock.AXIS);
            case SIX_WAY -> false;
        };
    }
}
