package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import electrolyte.greate.Greate;
import electrolyte.greate.content.kinetics.gearbox.TieredElbowGearboxBlock;
import electrolyte.greate.registry.Casings;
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
        ResourceLocation casing = Casings.casingTextureFor(model.material());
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

        ResourceLocation axisTex = modelId.withSuffix("axis");
        ResourceLocation axisTopTex = modelId.withSuffix("axis_top");
        if (model.kind() == Kind.PARALLEL) {
            // 平行齿轮箱与普通十字齿轮箱图标一致：侧面轴面、顶底完整面
            GTDynamicResourcePack.addItemModel(blockId, new ExtendedDelegatedModel(Create.asResource("block/gearbox/item"),
                    Map.of("particle", axisTex,
                            "0", casing,
                            "1", gearboxTex,
                            "1_0", axisTex,
                            "1_1", axisTopTex)));
        } else {
            Set<Direction> itemShaftFaces = switch (model.kind()) {
                case SIX_WAY -> GearboxFaceModel.allFaces();
                case INVERTED -> GearboxFaceModel.axisEnds();
                // 图标可见面：顶、左下(EAST)、右下(NORTH)。L 形左下改完整面，保留右下轴面
                case ELBOW -> Set.of(Direction.NORTH, Direction.WEST);
                default -> throw new IllegalStateException();
            };
            GTDynamicResourcePack.addItemModel(blockId, GearboxFaceModel.createItem(
                    casing.toString(), gearbox, axisTex.toString(), axisTopTex.toString(), itemShaftFaces));
        }

        if (model.verticalItem()) {
            if (model.kind() == Kind.SIX_WAY) {
                // 6 向所有面都是轴面，竖直物品图标同样三面都是轴面
                GTDynamicResourcePack.addItemModel(Greate.id(model.material().getName() + "_vertical_" + model.suffix()),
                        GearboxFaceModel.createItem(casing.toString(), gearbox, axisTex.toString(), axisTopTex.toString(),
                                GearboxFaceModel.allFaces()));
            } else {
                GTDynamicResourcePack.addItemModel(Greate.id(model.material().getName() + "_vertical_" + model.suffix()),
                        new ExtendedDelegatedModel(Create.asResource("block/gearbox/item_vertical"),
                                Map.of("particle", axisTex,
                                        "0", axisTex,
                                        "1", axisTopTex,
                                        "gearbox_top", casing,
                                        "gearbox", gearboxTex)));
            }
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


}
