package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import electrolyte.greate.Greate;
import net.minecraft.core.Direction.Axis;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.blockstates.VariantProperties.Rotation;
import net.minecraft.data.models.model.DelegatedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Dynamic block/item models for the tiered parallel / six-way / elbow / inverted gearboxes. */
public record SpecialGearboxModel(Block block, Material material, String suffix, boolean axis, boolean verticalItem) {

    private static final Set<SpecialGearboxModel> MODELS = new HashSet<>();

    public static void create(Block block, Material material, String suffix, boolean axis, boolean verticalItem) {
        if (!GTCEu.isClientSide()) return;
        MODELS.add(new SpecialGearboxModel(block, material, suffix, axis, verticalItem));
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

        GTDynamicResourcePack.addBlockModel(modelIdNoBlock.withSuffix(model.suffix()),
                new ExtendedDelegatedModel(Create.asResource("block/gearbox/block"),
                        Map.of("0", casingTexture(model.material().getName()),
                                "1", Greate.id("block/" + model.material().getName() + "_gearbox"),
                                "particle", casingTexture(model.material().getName()))));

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

        if (model.axis()) {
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

    private static net.minecraft.resources.ResourceLocation casingTexture(String material) {
        if ("andesite_alloy".equals(material)) return Create.asResource("block/andesite_casing");
        if ("brass".equals(material)) return Create.asResource("block/brass_casing");
        return Greate.id("block/" + material + "_casing");
    }
}
