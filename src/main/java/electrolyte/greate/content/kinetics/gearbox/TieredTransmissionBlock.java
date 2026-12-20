package electrolyte.greate.content.kinetics.gearbox;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared direction/speed logic for the tiered special gearboxes.
 * Implementation is based on the MIT-licensed Create: Simple Gearboxes
 * transmission behaviour, adapted for Greate's material tiers.
 */
public interface TieredTransmissionBlock {

    float getTransmissionSpeedModifier(BlockState state, Direction sourceFace, Direction targetFace);

    static float keepFaceClockwise(Direction sourceFace, Direction targetFace) {
        if (sourceFace == null || targetFace == null) return 1.0f;
        if (sourceFace.getAxis() == targetFace.getAxis()) {
            return sourceFace == targetFace ? 1.0f : -1.0f;
        }
        return sourceFace.getAxisDirection() == targetFace.getAxisDirection() ? -1.0f : 1.0f;
    }

    /**
     * Parallel gearbox (Create: Connected):
     * 拐弯保持方向，直通反向。
     */
    static float parallelModifier(Direction sourceFace, Direction targetFace) {
        if (sourceFace == null) return 1.0f;
        return sourceFace.getAxisDirection() == targetFace.getAxisDirection() ? 1.0f : -1.0f;
    }

    /**
     * Six-way gearbox (Create: Connected):
     * 同轴直通 1，轴向与侧向之间 -2 / -0.5。
     */
    static float sixWayModifier(BlockState state, Direction sourceFace, Direction targetFace) {
        if (sourceFace == null) return 1.0f;
        float modifier = sourceFace.getAxisDirection() == targetFace.getAxisDirection() ? 1.0f : -1.0f;
        Direction.Axis axis = state.getValue(TieredAdvancedGearboxBlock.AXIS);
        if ((targetFace.getAxis() == axis) != (sourceFace.getAxis() == axis)) {
            modifier *= targetFace.getAxis() == axis ? -0.5f : -2.0f;
        }
        return modifier;
    }
}
