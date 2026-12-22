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
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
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
            relightShaft();
        }
        shaft.setChanged();
    }

    @Override
    public void update(float partialTick) {
        refreshShaft(blockEntity, false);
    }

    @Override
    public void updateLight(float partialTick) {
        if (shaft != null) {
            relightShaft();
        }
    }

    /**
     * 仓体本身是完整不透明方块，光照引擎会把仓体所在格子的存储光照清成 0；
     * 直接 relight(pos) 会读到 0 而把轴头渲染成黑色。这里取仓体及六个相邻格中
     * 最亮的一格光照，和原版方块面的邻格采样一致。
     */
    private void relightShaft() {
        BlockPos bestPos = pos;
        int bestLight = LevelRenderer.getLightColor(level, pos);
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            int light = LevelRenderer.getLightColor(level, neighbor);
            if (light > bestLight) {
                bestLight = light;
                bestPos = neighbor;
            }
        }
        relight(bestPos, shaft);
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
