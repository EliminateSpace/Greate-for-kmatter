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
        switch (axis.getAxis()) {
            case X -> { nx = x; ny = z; nz = -y; }
            case Y -> { nx = -z; ny = y; nz = x; }
            case Z -> { nx = y; ny = -x; nz = z; }
            default -> { return front; }
        }
        for (Direction d : Direction.values()) {
            if (d.getStepX() == nx && d.getStepY() == ny && d.getStepZ() == nz) return d;
        }
        return front;
    }
}
