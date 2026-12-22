package electrolyte.greate.content.kinetics.machine;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import electrolyte.greate.GreateValues;

/**
 * 新单方块机器的 T0→T7 档位表。
 *
 * 对外统一使用项目档位 T0→T7；内部显式映射到 Greate 的 GT 档位索引
 * （跳过 RhPd / Naquadah 两个历史档：T7 中子素对应 GT 索引 9）。
 * 现有 Greate 机器不接入此表，保持原样。
 */
public enum MachineTier {
    T0(0, 0, "andesite_alloy", 8, 1.0),
    T1(1, 1, "brass", 32, 2.0),
    T2(2, 2, "steel", 128, 3.0),
    T3(3, 3, "aluminium", 512, 4.0),
    T4(4, 4, "stainless_steel", 2048, 5.0),
    T5(5, 5, "titanium", 8192, 6.0),
    T6(6, 6, "tungsten_steel", 32768, 7.0),
    T7(7, 9, "neutronium", 131072, 10.0);

    private final int projectTier;
    private final int greateTier;
    private final String materialName;
    private final int thresholdRpm;
    private final double stressImpact;

    MachineTier(int projectTier, int greateTier, String materialName, int thresholdRpm, double stressImpact) {
        this.projectTier = projectTier;
        this.greateTier = greateTier;
        this.materialName = materialName;
        this.thresholdRpm = thresholdRpm;
        this.stressImpact = stressImpact;
    }

    public int projectTier() {
        return projectTier;
    }

    public int greateTier() {
        return greateTier;
    }

    public String materialName() {
        return materialName;
    }

    public int thresholdRpm() {
        return thresholdRpm;
    }

    public double stressImpact() {
        return stressImpact;
    }

    public Material material() {
        return GreateValues.TM[greateTier];
    }

    public static MachineTier fromGreateTier(int greateTier) {
        for (MachineTier tier : values()) {
            if (tier.greateTier == greateTier) {
                return tier;
            }
        }
        return T2;
    }
}
