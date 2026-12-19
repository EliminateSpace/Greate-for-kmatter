package electrolyte.greate.util;

import net.minecraft.core.Direction;

/** 以某个面为轴，顺时针（从该面外侧看）旋转 90°。 */
public final class DirectionRotations {

    private DirectionRotations() {}

    public static Direction clockwiseAround(Direction front, Direction axis) {
        int x = front.getStepX();
        int y = front.getStepY();
        int z = front.getStepZ();
        int nx, ny, nz;
        // 以点击面的世界方向为轴，从该面外侧看顺时针 90°。
        switch (axis) {
            case EAST -> { nx = x; ny = z; nz = -y; }
            case WEST -> { nx = x; ny = -z; nz = y; }
            case UP -> { nx = -z; ny = y; nz = x; }
            case DOWN -> { nx = z; ny = y; nz = -x; }
            case SOUTH -> { nx = y; ny = -x; nz = z; }
            case NORTH -> { nx = -y; ny = x; nz = z; }
            default -> { return front; }
        }
        for (Direction d : Direction.values()) {
            if (d.getStepX() == nx && d.getStepY() == ny && d.getStepZ() == nz) return d;
        }
        return front;
    }
}
