package electrolyte.greate.content.kinetics.base;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.AbstractInstance;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import electrolyte.greate.foundation.client.models.GreateModelUtils;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * 双半轴视觉（可编程齿轮箱等 SplitShaftBlockEntity）。
 * 左右两侧分别按 getRotationSpeedModifier(direction) 计算转速：
 * 输入侧始终随网络转动，输出侧仅在 TURN_ANGLE / TURN_DISTANCE 等驱动指令期间转动，
 * DELAY、AWAIT、空闲时为 0，与 Create 原版 SplitShaftVisual 一致。
 */
public class TieredSplitShaftVisual extends KineticBlockEntityVisual<SplitShaftBlockEntity> {

    protected final ArrayList<RotatingInstance> keys = new ArrayList<>(2);

    public TieredSplitShaftVisual(VisualizationContext context, SplitShaftBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        float speed = blockEntity.getSpeed();
        for (Direction direction : Iterate.directionsInAxis(rotationAxis())) {
            float instanceSpeed = speed * blockEntity.getRotationSpeedModifier(direction);
            RotatingInstance instance = instancerProvider()
                    .instancer(AllInstanceTypes.ROTATING,
                            Models.partial(GreateModelUtils.getPartialModel(blockEntity.getBlockState().getBlock(), "/shaft_half")))
                    .createInstance();
            instance.setup(blockEntity, instanceSpeed)
                    .setPosition(getVisualPosition())
                    .rotateToFace(Direction.SOUTH, direction)
                    .setChanged();
            keys.add(instance);
        }
    }

    @Override
    public void update(float partialTick) {
        Axis axis = ((IRotate) blockState.getBlock()).getRotationAxis(blockState);
        Direction[] directions = Iterate.directionsInAxis(axis);
        for (int i = 0; i < keys.size(); i++) {
            Direction direction = directions[i];
            keys.get(i)
                    .setup(blockEntity, blockEntity.getSpeed() * blockEntity.getRotationSpeedModifier(direction))
                    .setChanged();
        }
    }

    @Override
    public void updateLight(float partialTick) {
        relight(keys.toArray(FlatLit[]::new));
    }

    @Override
    protected void _delete() {
        keys.forEach(AbstractInstance::delete);
        keys.clear();
    }

    @Override
    public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
        keys.forEach(consumer);
    }
}
