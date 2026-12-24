package electrolyte.greate.content.kinetics.machine;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import electrolyte.greate.foundation.client.models.GreateModelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** 单方块机器背面外露转轴的通用旋转视觉。 */
public class TieredMachineShaftVisual<T extends KineticBlockEntity> extends KineticBlockEntityVisual<T> {

    private final RotatingInstance shaft;
    private final Direction facing;

    public TieredMachineShaftVisual(VisualizationContext context, T blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        BlockState state = blockEntity.getBlockState();
        facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        PartialModel stub = GreateModelUtils.getPartialModel(state.getBlock(), "/gearbox_shaft_stub");
        Instancer<RotatingInstance> instancer = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(stub));
        shaft = instancer.createInstance();
        shaft.setup(blockEntity, facing.getAxis(), blockEntity.getSpeed())
                .setPosition(getVisualPosition())
                .rotateToFace(Direction.SOUTH, facing.getOpposite())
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
