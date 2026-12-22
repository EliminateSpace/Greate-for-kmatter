package electrolyte.greate.content.kinetics.kinetichatch;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.AbstractInstance;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import electrolyte.greate.Greate;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** 动能能量仓进轴面的可旋转轴头（与齿轮箱的轴头渲染一致）。 */
public class KineticEnergyHatchVisual extends KineticBlockEntityVisual<KineticEnergyHatchBlockEntity> {

    private final RotatingInstance shaft;
    private final Direction facing;

    public KineticEnergyHatchVisual(VisualizationContext context, KineticEnergyHatchBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        facing = blockState.getValue(KineticEnergyHatchBlock.FACING);
        KineticEnergyHatchBlock block = (KineticEnergyHatchBlock) blockState.getBlock();
        String material = block.getDefaultCasing().shaftTextureFolder();
        PartialModel stub = PartialModel.of(Greate.id("block/" + material + "/gearbox_shaft_stub"));
        Instancer<RotatingInstance> instancer = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(stub));
        shaft = instancer.createInstance();
        shaft.setup(blockEntity, facing.getAxis(), blockEntity.getSpeed())
                .setPosition(getVisualPosition())
                .rotateToFace(Direction.SOUTH, facing)
                .setChanged();
    }

    @Override
    public void update(float partialTick) {
        shaft.setup(blockEntity, facing.getAxis(), blockEntity.getSpeed()).setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(shaft);
    }

    @Override
    protected void _delete() {
        shaft.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
        consumer.accept(shaft);
    }
}
