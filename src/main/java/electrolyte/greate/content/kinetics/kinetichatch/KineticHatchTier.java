package electrolyte.greate.content.kinetics.kinetichatch;

/**
 * 动能能量仓的等级数据。
 * 目前只做 LLS（Greate 第二级）；后续可在这里继续加 MV/HV/...，
 * 方块、仓容量、应力消耗和发电量都从这里取。
 */
public record KineticHatchTier(
        int gtTier,
        long voltage,
        long amperage,
        long capacity,
        float stressImpact,
        long euPerTickAt64Rpm
) {
    /** LLS：32 EU/t，64 RPM 下消耗 1024 SU。 */
    public static final KineticHatchTier LLS = new KineticHatchTier(1, 32L, 2L, 8192L, 16.0f, 32L);
}
