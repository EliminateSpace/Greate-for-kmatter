package electrolyte.greate.content.kinetics.gearbox;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Transmission logic for parallel / six-way / L-shaped / inverted tiered gearboxes.
 * Direction maths adapted from the MIT-licensed Create: Simple Gearboxes mod.
 */
public class TieredAdvancedGearboxBlockEntity extends GearboxBlockEntity implements ITieredKineticBlockEntity {

    public TieredAdvancedGearboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean isNoisy() {
        return false;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (getBlockState().getBlock() instanceof TieredAdvancedGearboxBlock block) {
            return ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, block.getMaterial(), speed);
        }
        if (getBlockState().getBlock() instanceof TieredElbowGearboxBlock block) {
            return ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, block.getMaterial(), speed);
        }
        return false;
    }

    @Override
    public float propagateRotationTo(KineticBlockEntity target, BlockState stateFrom, BlockState stateTo,
                                     BlockPos diff, boolean connectedViaAxes, boolean connectedViaCogs) {
        if (!connectedViaAxes) return 0.0f;
        if (!(stateFrom.getBlock() instanceof TieredTransmissionBlock transmission)) return 0.0f;

        Direction targetFace = Direction.getNearest(diff.getX(), diff.getY(), diff.getZ());
        Direction sourceFace = (hasSource() || isSource()) ? getSourceFacing() : null;

        float modifier = transmission.getTransmissionSpeedModifier(stateFrom, sourceFace, targetFace);
        if (modifier == 0.0f) return 0.0f;

        float targetModifier = getConnectedAxisModifier(target, targetFace.getOpposite());
        return targetModifier == 0.0f ? 0.0f : modifier / targetModifier;
    }

    private static float getConnectedAxisModifier(KineticBlockEntity blockEntity, Direction direction) {
        if (!blockEntity.hasSource() && !blockEntity.isSource()) return 1.0f;
        if (blockEntity instanceof GearboxBlockEntity) {
            Direction sourceFace = getSourceFace(blockEntity);
            return sourceFace == null ? 1.0f : TieredTransmissionBlock.keepFaceClockwise(sourceFace, direction);
        }
        if (blockEntity instanceof SplitShaftBlockEntity splitShaft) {
            return splitShaft.getRotationSpeedModifier(direction);
        }
        return 1.0f;
    }

    private static Direction getSourceFace(KineticBlockEntity blockEntity) {
        if (!blockEntity.hasSource() && !blockEntity.isSource()) return null;
        return ((GearboxBlockEntity) blockEntity).getSourceFacing();
    }
}
