package electrolyte.greate.content.kinetics.kinetichatch;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import electrolyte.greate.Greate;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** 动能能量仓进轴面的可旋转轴头（与齿轮箱的轴头渲染一致），轴材质跟随当前机壳外观。 */
public class KineticEnergyHatchVisual extends KineticBlockEntityVisual<KineticEnergyHatchBlockEntity> {

    private RotatingInstance shaft;
    private String shaftMaterial;
    private Direction facing;

    public KineticEnergyHatchVisual(VisualizationContext context, KineticEnergyHatchBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        facing = blockState.getValue(KineticEnergyHatchBlock.FACING);
        refreshShaft(blockEntity, true);
    }

    private void refreshShaft(KineticEnergyHatchBlockEntity blockEntity, boolean initial) {
        HatchCasing casing = blockState.getValue(KineticEnergyHatchBlock.APPEARANCE);
        String material = casing.shaftTextureFolder();
        Direction currentFacing = blockState.getValue(KineticEnergyHatchBlock.FACING);
        if (shaft == null || !material.equals(shaftMaterial) || currentFacing != facing) {
            if (shaft != null) {
                shaft.delete();
            }
            shaftMaterial = material;
            facing = currentFacing;
            PartialModel stub = PartialModel.of(Greate.id("block/" + material + "/gearbox_shaft_stub"));
            Instancer<RotatingInstance> instancer = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(stub));
            shaft = instancer.createInstance();
            initial = true;
        }
        shaft.setup(blockEntity, facing.getAxis(), blockEntity.getSpeed());
        if (initial) {
            shaft.setPosition(getVisualPosition())
                    .rotateToFace(Direction.SOUTH, facing);
            // 新建实例后立即赋予当前世界光照；否则首帧/重建时可能停留在 light=0，渲染成近黑色。
            relight(shaft);
        }
        shaft.setChanged();
    }

    @Override
    public void update(float partialTick) {
        refreshShaft(blockEntity, false);
    }

    @Override
    public void updateLight(float partialTick) {
        relight(shaft);
    }

    @Override
    protected void _delete() {
        if (shaft != null) {
            shaft.delete();
        }
    }

    @Override
    public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
        if (shaft != null) {
            consumer.accept(shaft);
        }
    }
}
