package electrolyte.greate.content.kinetics.rolling;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import electrolyte.greate.foundation.client.models.GreateModelUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** 双辊轧机左右两侧与辊轴同轴的外露转轴（双侧贯通）。 */
public class TieredRollingMillVisual extends KineticBlockEntityVisual<TieredRollingMillBlockEntity> {

    private final RotatingInstance shaftLeft;
    private final RotatingInstance shaftRight;
    private final Direction.Axis axis;

    public TieredRollingMillVisual(VisualizationContext context, TieredRollingMillBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        BlockState state = blockEntity.getBlockState();
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        axis = facing.getClockWise().getAxis();
        PartialModel stub = GreateModelUtils.getPartialModel(state.getBlock(), "/gearbox_shaft_stub");
        Instancer<RotatingInstance> instancer = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(stub));
        shaftLeft = instancer.createInstance();
        shaftRight = instancer.createInstance();
        shaftLeft.setup(blockEntity, axis, blockEntity.getSpeed())
                .setPosition(getVisualPosition())
                .rotateToFace(Direction.SOUTH, facing.getCounterClockWise())
                .setChanged();
        shaftRight.setup(blockEntity, axis, blockEntity.getSpeed())
                .setPosition(getVisualPosition())
                .rotateToFace(Direction.SOUTH, facing.getClockWise())
                .setChanged();
    }

    @Override
    public void update(float partialTick) {
        shaftLeft.setup(blockEntity, axis, blockEntity.getSpeed()).setChanged();
        shaftRight.setup(blockEntity, axis, blockEntity.getSpeed()).setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(shaftLeft, shaftRight);
    }

    @Override
    protected void _delete() {
        shaftLeft.delete();
        shaftRight.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
        consumer.accept(shaftLeft);
        consumer.accept(shaftRight);
    }
}
