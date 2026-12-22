package electrolyte.greate.content.kinetics.lathe;

import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 车床前格工作台：承载 Create 传送带/置物台加工行为，把物品加工委托给后格控制器。
 * 配方、进度与应力仍由后格 TieredLatheBlockEntity 持有。
 */
public class TieredLatheBedBlockEntity extends SmartBlockEntity {

    private BeltProcessingBehaviour processingBehaviour;

    public TieredLatheBedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        processingBehaviour = new BeltProcessingBehaviour(this);
        processingBehaviour.whenItemEnters(this::onItemEnter);
        processingBehaviour.whileItemHeld(this::whileItemHeld);
        behaviours.add(processingBehaviour);
    }

    private ProcessingResult onItemEnter(TransportedItemStack item, TransportedItemStackHandlerBehaviour handler) {
        if (level == null || level.isClientSide || item.stack.isEmpty()) {
            return ProcessingResult.PASS;
        }
        TieredLatheBlockEntity controller = getController();
        if (controller == null) {
            return ProcessingResult.PASS;
        }
        return controller.processItemEnter(item, handler);
    }

    private ProcessingResult whileItemHeld(TransportedItemStack item, TransportedItemStackHandlerBehaviour handler) {
        if (level == null || level.isClientSide) {
            return ProcessingResult.PASS;
        }
        TieredLatheBlockEntity controller = getController();
        if (controller == null) {
            return ProcessingResult.PASS;
        }
        return controller.processItemHeld(item, handler);
    }

    @Nullable
    private TieredLatheBlockEntity getController() {
        if (level == null) {
            return null;
        }
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof TieredLatheBedBlock)) {
            return null;
        }
        Direction facing = state.getValue(TieredLatheBedBlock.FACING);
        BlockPos mainPos = worldPosition.relative(facing.getOpposite());
        if (!level.isLoaded(mainPos)) {
            return null;
        }
        BlockState mainState = level.getBlockState(mainPos);
        if (!(mainState.getBlock() instanceof TieredLatheBlock lathe)
                || !lathe.usesTwoBlockLayout()
                || mainState.getValue(TieredLatheBlock.HORIZONTAL_FACING) != facing
                || lathe.getMachineTier().projectTier() != state.getValue(TieredLatheBedBlock.TIER)) {
            return null;
        }
        return level.getBlockEntity(mainPos) instanceof TieredLatheBlockEntity controller ? controller : null;
    }
}
