package electrolyte.greate.foundation.client.models;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;
import com.simibubi.create.Create;
import electrolyte.greate.Greate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 链式传动箱 / 可调节链式传动箱的分材料模型。
 * 连接模型（start/middle/end/single 及各轴向旋转）直接复用 Create 的 blockstate JSON，
 * 只把模型路径和贴图替换成当前材料，避免重写连接状态逻辑。
 */
public record ChainDriveModel(Block block, Material material, boolean gearshift) {

    private static final Set<ChainDriveModel> MODELS = new HashSet<>();

    public static void create(Block block, Material material, boolean gearshift) {
        if (!GTCEu.isClientSide()) return;
        MODELS.add(new ChainDriveModel(block, material, gearshift));
    }

    public static void reinitModels() {
        for (ChainDriveModel model : MODELS) {
            generate(model);
        }
    }

    private static void generate(ChainDriveModel model) {
        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(model.block());
        if (blockId == null) return;
        String mat = model.material().getName();
        ResourceLocation modelIdNoBlock = Greate.id(mat + "/");
        ResourceLocation side = Greate.id("block/" + mat + "_encased_chain_drive");
        ResourceLocation end = Greate.id("block/" + mat + "_encased_chain_drive_end");
        ResourceLocation middle = Greate.id("block/" + mat + "_encased_chain_drive_middle");
        ResourceLocation gearbox = Greate.id("block/" + mat + "_gearbox");
        ResourceLocation axis = Greate.id("block/" + mat + "/axis");
        ResourceLocation axisTop = Greate.id("block/" + mat + "/axis_top");

        if (!model.gearshift()) {
            addBlockModel(modelIdNoBlock, "encased_chain_drive/end_horizontal",
                    "block/encased_chain_drive/end_horizontal",
                    Map.of("side", side, "2", end, "particle", side));
            addBlockModel(modelIdNoBlock, "encased_chain_drive/end_vertical",
                    "block/encased_chain_drive/end_vertical",
                    Map.of("side", side, "2", end, "particle", side));
            addBlockModel(modelIdNoBlock, "encased_chain_drive/middle_horizontal",
                    "block/encased_chain_drive/middle_horizontal",
                    Map.of("side", side, "1", middle, "particle", side));
            addBlockModel(modelIdNoBlock, "encased_chain_drive/middle_vertical",
                    "block/encased_chain_drive/middle_vertical",
                    Map.of("side", side, "1", middle, "particle", side));
            // 单块大面沿用 Create 原版 gearbox 木纹面（与可调节链式传动箱一致），只给侧边/顶面上材料色
            addBlockModel(modelIdNoBlock, "encased_chain_drive/single",
                    "block/encased_chain_drive/single",
                    Map.of("side", side, "1", Create.asResource("block/gearbox"), "particle", side));

            GTDynamicResourcePack.addItemModel(blockId, new ExtendedDelegatedModel(
                    Create.asResource("block/encased_chain_drive/item"),
                    Map.of("side", side, "1", gearbox,
                            "1_0", axis, "1_1", axisTop,
                            "particle", side)));
            copyBlockState(blockId, "encased_chain_drive",
                    "create:block/encased_chain_drive/",
                    "greate:block/" + mat + "/encased_chain_drive/");
        } else {
            ResourceLocation gearshiftOff = Greate.id("block/" + mat + "_adjustable_chain_gearshift");
            ResourceLocation gearshiftOn = Greate.id("block/" + mat + "_adjustable_chain_gearshift_powered");
            for (String variant : new String[]{"single", "end_horizontal", "end_vertical", "middle_horizontal", "middle_vertical"}) {
                addBlockModel(modelIdNoBlock, "adjustable_chain_gearshift_" + variant,
                        "block/adjustable_chain_gearshift_" + variant,
                        Map.of("side", gearshiftOff));
                addBlockModel(modelIdNoBlock, "adjustable_chain_gearshift_" + variant + "_powered",
                        "block/adjustable_chain_gearshift_" + variant + "_powered",
                        Map.of("side", gearshiftOn));
            }

            GTDynamicResourcePack.addItemModel(blockId, new ExtendedDelegatedModel(
                    Create.asResource("block/encased_chain_drive/item"),
                    Map.of("side", gearshiftOff, "1", gearbox,
                            "1_0", axis, "1_1", axisTop,
                            "particle", gearshiftOff)));
            copyBlockState(blockId, "adjustable_chain_gearshift",
                    "create:block/adjustable_chain_gearshift_",
                    "greate:block/" + mat + "/adjustable_chain_gearshift_");
        }
    }

    private static void addBlockModel(ResourceLocation modelIdNoBlock, String suffix,
                                      String createModel, Map<String, ResourceLocation> textures) {
        GTDynamicResourcePack.addBlockModel(modelIdNoBlock.withSuffix(suffix),
                new ExtendedDelegatedModel(Create.asResource(createModel), textures));
    }

    private static void copyBlockState(ResourceLocation blockId, String template,
                                       String createPrefix, String greatePrefix) {
        try (InputStream in = ChainDriveModel.class.getResourceAsStream(
                "/assets/greate/chain_drive_templates/" + template + ".json")) {
            if (in == null) {
                Greate.LOGGER.error("Missing Create blockstate template {}", template);
                return;
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .replace(createPrefix, greatePrefix);
            JsonElement element = JsonParser.parseString(json);
            GTDynamicResourcePack.addBlockState(blockId, () -> element);
        } catch (IOException e) {
            Greate.LOGGER.error("Failed to copy Create blockstate {}", template, e);
        }
    }
}
