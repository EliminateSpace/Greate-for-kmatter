package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import electrolyte.greate.Greate;
import electrolyte.greate.content.kinetics.gearbox.TieredElbowGearboxBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.blockstates.VariantProperties.Rotation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Dynamic block/item models for the tiered parallel / six-way / elbow / inverted gearboxes. */
public record SpecialGearboxModel(Block block, Material material, String suffix, Kind kind,
                                  boolean axis, boolean verticalItem) {

    public enum Kind {
        PARALLEL,
        SIX_WAY,
        INVERTED,
        ELBOW
    }

    private static final Set<SpecialGearboxModel> MODELS = new HashSet<>();

    public static void create(Block block, Material material, String suffix, Kind kind,
                              boolean axis, boolean verticalItem) {
        if (!GTCEu.isClientSide()) return;
        MODELS.add(new SpecialGearboxModel(block, material, suffix, kind, axis, verticalItem));
    }

    public static void reinitModels() {
        for (SpecialGearboxModel model : MODELS) {
            generate(model);
        }
    }

    private static void generate(SpecialGearboxModel model) {
        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(model.block());
        if (blockId == null) return;
        ResourceLocation modelId = Greate.id("block/" + model.material().getName() + "/");
        ResourceLocation modelIdNoBlock = Greate.id(model.material().getName() + "/");
        ResourceLocation blockModel = modelId.withSuffix(model.suffix());
        ResourceLocation casing = casingTexture(model.material().getName());
        ResourceLocation gearboxTex = Greate.id("block/" + model.material().getName() + "_gearbox");
        String gearbox = gearboxTex.toString();

        switch (model.kind()) {
            case PARALLEL -> GTDynamicResourcePack.addBlockModel(modelIdNoBlock.withSuffix(model.suffix()),
                    new ExtendedDelegatedModel(Create.asResource("block/gearbox/block"),
                            Map.of("0", casing,
                                    "1", gearboxTex,
                                    "particle", casing)));
            case INVERTED -> GTDynamicResourcePack.addBlockModel(modelIdNoBlock.withSuffix(model.suffix()),
                    GearboxFaceModel.create(casing.toString(), gearbox, GearboxFaceModel.axisEnds()));
            case SIX_WAY -> GTDynamicResourcePack.addBlockModel(modelIdNoBlock.withSuffix(model.suffix()),
                    GearboxFaceModel.create(casing.toString(), gearbox, GearboxFaceModel.allFaces()));
            case ELBOW -> generateElbowModels(modelIdNoBlock, casing.toString(), gearbox);
        }

        GTDynamicResourcePack.addItemModel(blockId, new ExtendedDelegatedModel(Create.asResource("block/gearbox/item"),
                Map.of("particle", modelId.withSuffix("axis"),
                        "1_0", modelId.withSuffix("axis"),
                        "1_1", modelId.withSuffix("axis_top"))));

        if (model.verticalItem()) {
            GTDynamicResourcePack.addItemModel(Greate.id(model.material().getName() + "_vertical_" + model.suffix()),
                    new ExtendedDelegatedModel(Create.asResource("block/gearbox/item_vertical"),
                            Map.of("particle", modelId.withSuffix("axis"),
                                    "0", modelId.withSuffix("axis"),
                                    "1", modelId.withSuffix("axis_top"))));
        }

        if (model.kind() == Kind.ELBOW) {
            addElbowBlockState(model, blockId, modelId);
        } else if (model.axis()) {
            PropertyDispatch dispatch = PropertyDispatch.property(ShaftBlock.AXIS)
                    .generate(axis -> Variant.variant()
                            .with(VariantProperties.MODEL, blockModel)
                            .with(VariantProperties.X_ROT, axis == Axis.X ? Rotation.R90 : axis == Axis.Z ? Rotation.R90 : Rotation.R0)
                            .with(VariantProperties.Y_ROT, axis == Axis.X ? Rotation.R90 : axis == Axis.Z ? Rotation.R180 : Rotation.R0)
                            .with(VariantProperties.UV_LOCK, true));
            GTDynamicResourcePack.addBlockState(blockId, MultiVariantGenerator.multiVariant(model.block()).with(dispatch));
        } else {
            GTDynamicResourcePack.addBlockState(blockId, MultiVariantGenerator.multiVariant(model.block(),
                    Variant.variant().with(VariantProperties.MODEL, blockModel)));
        }
    }

    private static void generateElbowModels(ResourceLocation modelIdNoBlock, String casing, String gearbox) {
        // 默认模型用于非法端口组合，朝向与实际默认状态一致
        addElbowModel(modelIdNoBlock, casing, gearbox, Direction.NORTH, Direction.EAST);
        for (Direction a : Direction.values()) {
            for (Direction b : Direction.values()) {
                if (a.getAxis() == b.getAxis()) continue;
                if (a.ordinal() > b.ordinal()) continue;
                addElbowModel(modelIdNoBlock, casing, gearbox, a, b);
            }
        }
    }

    private static void addElbowModel(ResourceLocation modelIdNoBlock, String casing, String gearbox,
                                      Direction a, Direction b) {
        GTDynamicResourcePack.addBlockModel(
                modelIdNoBlock.withSuffix("l_shaped_gearbox_" + pairKey(a, b)),
                GearboxFaceModel.create(casing, gearbox, GearboxFaceModel.pair(a, b)));
    }

    private static void addElbowBlockState(SpecialGearboxModel model, ResourceLocation blockId, ResourceLocation modelId) {
        ResourceLocation defaultModel = modelId.withSuffix("l_shaped_gearbox_north_east");
        PropertyDispatch dispatch = PropertyDispatch
                .properties(TieredElbowGearboxBlock.PORT_A, TieredElbowGearboxBlock.PORT_B)
                .generate((a, b) -> {
                    ResourceLocation location = a.getAxis() == b.getAxis()
                            ? defaultModel
                            : modelId.withSuffix("l_shaped_gearbox_" + pairKey(a, b));
                    return Variant.variant().with(VariantProperties.MODEL, location);
                });
        GTDynamicResourcePack.addBlockState(blockId,
                MultiVariantGenerator.multiVariant(model.block()).with(dispatch));
    }

    private static String pairKey(Direction a, Direction b) {
        return (a.ordinal() <= b.ordinal() ? a : b).getName() + "_"
                + (a.ordinal() <= b.ordinal() ? b : a).getName();
    }

    private static ResourceLocation casingTexture(String material) {
        if ("andesite_alloy".equals(material)) return Create.asResource("block/andesite_casing");
        if ("brass".equals(material)) return Greate.id("block/brass_casing");
        return Greate.id("block/" + material + "_casing");
    }
}
