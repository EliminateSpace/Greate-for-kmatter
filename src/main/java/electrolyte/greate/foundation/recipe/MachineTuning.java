package electrolyte.greate.foundation.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import electrolyte.greate.content.kinetics.machine.MachineTier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 新单方块机器的共用调参入口：
 * - config/kmatter-machine-speeds.properties：方块最低工作转速（缺省用档位门槛）
 * - config/kmatter-recipe-params.json：配方级 min_rpm / stress_per_rpm 覆盖
 *
 * 配置在首次使用时读取，修改后重启游戏生效。
 */
public final class MachineTuning {

    private static volatile Map<String, Float> speeds;
    private static volatile Map<String, RecipeParam> recipeParams;

    private MachineTuning() {
    }

    public record RecipeParam(Float minRpm, Float stressPerRpm, Integer timeAtMinTicks) {
    }

    public static float blockMinRpm(Block block, MachineTier tier) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        Map<String, Float> values = speeds;
        if (values == null) {
            values = loadSpeeds();
            speeds = values;
        }
        Float configured = id == null ? null : values.get(id.toString());
        return configured != null && configured > 0f ? configured : tier.thresholdRpm();
    }

    public static float effectiveMinRpm(Block block, MachineTier tier, Recipe<?> recipe) {
        float min = blockMinRpm(block, tier);
        Float recipeMin = recipeMinRpm(recipe);
        if (recipeMin != null && recipeMin > min) {
            min = recipeMin;
        }
        return min;
    }

    public static Float recipeMinRpm(Recipe<?> recipe) {
        RecipeParam param = recipeParam(recipe);
        return param == null ? null : param.minRpm();
    }

    public static Float recipeStressPerRpm(Recipe<?> recipe) {
        RecipeParam param = recipeParam(recipe);
        return param == null ? null : param.stressPerRpm();
    }

    public static Integer timeAtMinTicks(Recipe<?> recipe) {
        RecipeParam param = recipeParam(recipe);
        return param == null ? null : param.timeAtMinTicks();
    }

    /** 计时基准只取配方 min_rpm；缺失时回退到传入的方块门槛。 */
    public static float timingMinRpm(Recipe<?> recipe, float fallback) {
        Float recipeMin = recipeMinRpm(recipe);
        return recipeMin != null && recipeMin > 0f ? recipeMin : fallback;
    }

    private static RecipeParam recipeParam(Recipe<?> recipe) {
        if (recipe == null || recipe.getId() == null) {
            return null;
        }
        Map<String, RecipeParam> values = recipeParams;
        if (values == null) {
            values = loadRecipeParams();
            recipeParams = values;
        }
        return values.get(normalize(recipe.getId()));
    }

    private static String normalize(ResourceLocation id) {
        String s = id.toString();
        if (!"greate".equals(id.getNamespace())) {
            return s;
        }
        String path = id.getPath();
        String marker = "integration/";
        int idx = path.indexOf(marker);
        if (idx < 0) {
            return s;
        }
        String rest = path.substring(idx + marker.length());
        int slash = rest.indexOf('/');
        if (slash > 0) {
            String namespace = rest.substring(0, slash);
            String recipePath = rest.substring(slash + 1);
            // KubeJS/ResourceLocation 会给数字开头的路径补一个前导下划线
            if (recipePath.length() > 1 && recipePath.charAt(0) == '_' && Character.isDigit(recipePath.charAt(1))) {
                recipePath = recipePath.substring(1);
            }
            return namespace + ":" + recipePath;
        }
        return s;
    }

    private static synchronized Map<String, Float> loadSpeeds() {
        Map<String, Float> values = new HashMap<>();
        Path path = Paths.get("config", "kmatter-machine-speeds.properties");
        try {
            if (!Files.isRegularFile(path)) {
                return values;
            }
            for (String raw : Files.readAllLines(path)) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                try {
                    values.put(parts[0].trim(), Float.parseFloat(parts[1].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return values;
    }

    private static synchronized Map<String, RecipeParam> loadRecipeParams() {
        Map<String, RecipeParam> values = new HashMap<>();
        Path path = Paths.get("config", "kmatter-recipe-params.json");
        try {
            if (!Files.isRegularFile(path)) {
                return values;
            }
            JsonElement root = JsonParser.parseString(Files.readString(path));
            if (!root.isJsonObject()) {
                return values;
            }
            for (Map.Entry<String, JsonElement> e : root.getAsJsonObject().entrySet()) {
                if (!e.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject o = e.getValue().getAsJsonObject();
                Float min = o.has("min_rpm") ? o.get("min_rpm").getAsFloat() : null;
                Float stress = o.has("stress_per_rpm") ? o.get("stress_per_rpm").getAsFloat() : null;
                Integer time = o.has("time_at_min_ticks") ? o.get("time_at_min_ticks").getAsInt() : null;
                if (min != null || stress != null || time != null) {
                    values.put(e.getKey(), new RecipeParam(min, stress, time));
                }
            }
        } catch (Exception ignored) {
        }
        return values;
    }
}
