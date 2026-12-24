package electrolyte.greate.content.kinetics.gearbox;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.AbstractInstance;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import electrolyte.greate.foundation.client.models.GreateModelUtils;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** 并行 / 6向 / L形 / 逆向齿轮箱的轴视觉。 */
public class TieredAdvancedGearboxVisual extends KineticBlockEntityVisual<TieredAdvancedGearboxBlockEntity> {

    protected final EnumMap<Direction, RotatingInstance> keys = new EnumMap<>(Direction.class);
    protected final Set<Direction> renderedFaces = EnumSet.noneOf(Direction.class);
    protected final Instancer<RotatingInstance> instancer;
    protected Direction sourceFacing;

    public TieredAdvancedGearboxVisual(VisualizationContext context, TieredAdvancedGearboxBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        Block block = blockEntity.getBlockState().getBlock();
        this.instancer = instancerProvider().instancer(
                AllInstanceTypes.ROTATING,
                Models.partial(GreateModelUtils.getPartialModel(block, "/gearbox_shaft_stub")));
        updateSourceFacing();
        rebuildKeys();
    }

    private Set<Direction> currentShaftFaces() {
        Set<Direction> faces = EnumSet.noneOf(Direction.class);
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof IRotate rotate)) return faces;
        for (Direction direction : Iterate.directions) {
            if (rotate.hasShaftTowards(blockEntity.getLevel(), blockEntity.getBlockPos(), state, direction)) {
                faces.add(direction);
            }
        }
        return faces;
    }

    private void rebuildKeys() {
        for (RotatingInstance instance : keys.values()) {
            instance.delete();
        }
        keys.clear();
        renderedFaces.clear();
        Set<Direction> faces = currentShaftFaces();
        for (Direction direction : faces) {
            RotatingInstance instance = instancer.createInstance();
            instance.setup(blockEntity, direction.getAxis(), getSpeed(direction))
                    .setPosition(getVisualPosition())
                    .rotateToFace(Direction.SOUTH, direction)
                    .setChanged();
            keys.put(direction, instance);
            renderedFaces.add(direction);
        }
    }

    private float getSpeed(Direction direction) {
        float speed = blockEntity.getSpeed();
        if (speed == 0 || sourceFacing == null || direction == sourceFacing) return speed;
        Block block = blockEntity.getBlockState().getBlock();
        if (block instanceof TieredTransmissionBlock transmission) {
            float modifier = transmission.getTransmissionSpeedModifier(
                    blockEntity.getBlockState(), sourceFacing, direction);
            return speed * modifier;
        }
        return speed;
    }

    protected void updateSourceFacing() {
        if (blockEntity.hasSource()) {
            BlockPos source = blockEntity.source.subtract(pos);
            sourceFacing = Direction.getNearest(source.getX(), source.getY(), source.getZ());
        } else {
            sourceFacing = null;
        }
    }

    @Override
    public void update(float partialTick) {
        updateSourceFacing();
        if (!currentShaftFaces().equals(renderedFaces)) {
            rebuildKeys();
            return;
        }
        for (Map.Entry<Direction, RotatingInstance> key : keys.entrySet()) {
            Direction direction = key.getKey();
            key.getValue().setup(blockEntity, direction.getAxis(), getSpeed(direction)).setChanged();
        }
    }

    @Override
    public void updateLight(float partialTick) {
        relight(keys.values().toArray(FlatLit[]::new));
    }

    @Override
    protected void _delete() {
        keys.values().forEach(AbstractInstance::delete);
        keys.clear();
    }

    @Override
    public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
        keys.values().forEach(consumer);
    }
}
