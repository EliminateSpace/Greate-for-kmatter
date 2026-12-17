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

    /** Parallel gearbox: perpendicular outputs turn the same way. */
    static float parallelModifier(Direction sourceFace, Direction targetFace) {
        if (sourceFace == null) return 1.0f;
        if (sourceFace.getAxis() == targetFace.getAxis()) {
            return sourceFace == targetFace ? 1.0f : -1.0f;
        }
        return 1.0f;
    }

    /** Six-way: four sides parallel; top/bottom are half speed. */
    static float sixWayModifier(BlockState state, Direction sourceFace, Direction targetFace) {
        if (sourceFace == null) return 1.0f;
        Direction.Axis axis = state.getValue(TieredAdvancedGearboxBlock.AXIS);
        boolean sourceOnAxis = sourceFace.getAxis() == axis;
        boolean targetOnAxis = targetFace.getAxis() == axis;
        if (sourceOnAxis) {
            if (targetOnAxis) return sourceFace == targetFace ? 1.0f : -1.0f;
            return 2.0f * parallelModifier(sourceFace, targetFace);
        }
        if (targetOnAxis) {
            return 0.5f * keepFaceClockwise(sourceFace, targetFace);
        }
        return parallelModifier(sourceFace, targetFace);
    }
}
