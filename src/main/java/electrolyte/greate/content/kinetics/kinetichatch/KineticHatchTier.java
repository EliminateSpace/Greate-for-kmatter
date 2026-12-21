package electrolyte.greate.content.kinetics.kinetichatch;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import electrolyte.greate.Greate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 动能能量仓的等级数据。
 * 数值从 config/kmatter-kinetic-hatches.json 读取（与配方表 HTML「动能能量仓」页签同步），
 * 缺失时回退到这里写的默认值。
 */
public record KineticHatchTier(
        int gtTier,
        long voltage,
        long amperage,
        long capacity,
        float stressImpact,
        long euPerTickAt64Rpm
) {
    /** LLS：默认 32 EU/t，64 RPM 下消耗 1024 SU。 */
    public static final KineticHatchTier LLS = load("lls_kinetic_energy_hatch",
            new KineticHatchTier(1, 32L, 2L, 8192L, 16.0f, 32L));

    /** LS：下一级动能仓，默认 4 倍缩放；应力消耗可通过配置重调。 */
    public static final KineticHatchTier LS = load("ls_kinetic_energy_hatch",
            new KineticHatchTier(2, 128L, 2L, 32768L, 64.0f, 128L));

    private static KineticHatchTier load(String id, KineticHatchTier fallback) {
        Path path = Paths.get("config", "kmatter-kinetic-hatches.json");
        try {
            if (!Files.isRegularFile(path)) {
                return fallback;
            }
            JsonElement root = JsonParser.parseString(Files.readString(path));
            if (!root.isJsonObject()) {
                return fallback;
            }
            JsonElement arr = root.getAsJsonObject().get("hatches");
            if (arr == null || !arr.isJsonArray()) {
                return fallback;
            }
            for (JsonElement el : arr.getAsJsonArray()) {
                if (!el.isJsonObject()) continue;
                JsonObject o = el.getAsJsonObject();
                if (!o.has("id") || !id.equals(o.get("id").getAsString())) continue;
                int gtTier = o.has("gt_tier") ? o.get("gt_tier").getAsInt() : fallback.gtTier();
                long voltage = o.has("voltage") ? o.get("voltage").getAsLong() : fallback.voltage();
                long amperage = o.has("amperage") ? o.get("amperage").getAsLong() : fallback.amperage();
                long capacity = o.has("capacity") ? o.get("capacity").getAsLong() : fallback.capacity();
                float stress = o.has("stress_impact") ? o.get("stress_impact").getAsFloat() : fallback.stressImpact();
                long eut = o.has("eu_per_tick_at_64rpm") ? o.get("eu_per_tick_at_64rpm").getAsLong() : fallback.euPerTickAt64Rpm();
                return new KineticHatchTier(Math.max(0, gtTier), Math.max(1L, voltage), Math.max(1L, amperage),
                        Math.max(1L, capacity), Math.max(0f, stress), Math.max(1L, eut));
            }
        } catch (Exception ex) {
            Greate.LOGGER.warn("[kmatter] failed to read kinetic hatch tier {} from config", id, ex);
        }
        return fallback;
    }
}
