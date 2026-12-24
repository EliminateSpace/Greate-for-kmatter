package electrolyte.greate.content.kinetics.machine;

/**
 * 标记方块：允许被 Create 传送带/置物台在正上方一格直接加工（不再强制留一格空气）。
 * Greate mixin 会在标准 above(2) 查找失败时回退到 above(1)，并放行该方块对 isBlocked 的阻挡。
 */
public interface LowerBeltProcessingBlock {
}
