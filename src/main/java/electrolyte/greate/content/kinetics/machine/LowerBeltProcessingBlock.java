package electrolyte.greate.content.kinetics.machine;

/**
 * 标记方块：仅对车床床身等需要紧贴传送带/置物台正上方一格加工的方块启用。
 * Greate mixin 对该标记方块只查找 above(1)（忽略 above(2)），并放行其对 Create isBlocked 的阻挡；
 * 其他 Create/Greate 单方块机器仍保持原版 above(2) 规则。
 */
public interface LowerBeltProcessingBlock {
}
