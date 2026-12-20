package electrolyte.greate.content.gtceu.machines.statusdetector;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.client.model.machine.MachineRenderState;
import com.lowdragmc.lowdraglib.syncdata.managed.MultiManagedStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Comparator;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

public class MultiblockStatusDetectorBlockEntity extends BlockEntity implements IMachineBlockEntity {

    private final DetectorMetaMachine metaMachine = new DetectorMetaMachine(this);
    private final SortedSet<IMultiController> controllers =
            new TreeSet<>(Comparator.comparing(controller -> controller.self().getPos()));
    private final MultiManagedStorage rootStorage = new MultiManagedStorage();

    private MachineRenderState renderState;
    private int redstoneOutput;
    private int pulseTicks;

    public MultiblockStatusDetectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        boolean formed = isFormed();
        if (getBlockState().getValue(MultiblockStatusDetectorBlock.FORMED) != formed) {
            level.setBlock(worldPosition,
                    getBlockState().setValue(MultiblockStatusDetectorBlock.FORMED, formed), 3);
        }
        boolean pulseMode = getBlockState().getValue(MultiblockStatusDetectorBlock.PULSE_MODE);
        int next;
        if (pulseMode) {
            next = pulseTicks > 0 ? 15 : 0;
            if (pulseTicks > 0) pulseTicks--;
        } else {
            next = isControllerWorking() ? 15 : 0;
        }
        if (next != redstoneOutput) {
            redstoneOutput = next;
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
    }

    /** 由 AlloyFurnaceRecipeLogic.onRecipeFinish() 调用。 */
    public void pulse() {
        pulseTicks = 1;
    }

    public int getRedstoneOutput() {
        return redstoneOutput;
    }

    private boolean isControllerWorking() {
        for (IMultiController controller : controllers) {
            if (!controller.isFormed()) continue;
            if (controller.self() instanceof WorkableMultiblockMachine workable
                    && workable.getRecipeLogic().isWorking()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasController(BlockPos controllerPos) {
        return controllers.stream().anyMatch(controller -> controller.self().getPos().equals(controllerPos));
    }

    public boolean isFormed() {
        return controllers.stream().anyMatch(IMultiController::isFormed);
    }

    public SortedSet<IMultiController> getControllers() {
        return controllers;
    }

    public void addedToController(IMultiController controller) {
        controllers.add(controller);
    }

    public void removedFromController(IMultiController controller) {
        controllers.remove(controller);
    }

    @Override
    public MetaMachine getMetaMachine() {
        return metaMachine;
    }

    @Override
    public MachineRenderState getRenderState() {
        return renderState;
    }

    @Override
    public void setRenderState(MachineRenderState renderState) {
        this.renderState = renderState;
    }

    @Override
    public long getOffset() {
        return 0;
    }

    @Override
    public MultiManagedStorage getRootStorage() {
        return rootStorage;
    }

    public static class DetectorMetaMachine extends MetaMachine implements IMultiPart {

        private final MultiblockStatusDetectorBlockEntity detector;

        public DetectorMetaMachine(MultiblockStatusDetectorBlockEntity detector) {
            super(detector);
            this.detector = detector;
        }

        public void pulse() {
            detector.pulse();
        }

        @Override
        public boolean hasController(BlockPos controllerPos) {
            return detector.hasController(controllerPos);
        }

        @Override
        public boolean isFormed() {
            return detector.isFormed();
        }

        @Override
        public SortedSet<IMultiController> getControllers() {
            return detector.getControllers();
        }

        @Override
        public void addedToController(IMultiController controller) {
            detector.addedToController(controller);
        }

        @Override
        public void removedFromController(IMultiController controller) {
            detector.removedFromController(controller);
        }

        @Override
        public List<RecipeHandlerList> getRecipeHandlers() {
            return List.of();
        }

        @Override
        public boolean replacePartModelWhenFormed() {
            return false;
        }

        @Override
        public MachineRenderState getRenderState() {
            MachineRenderState state = detector.getRenderState();
            if (state != null) return state;
            return detector.getControllers().stream().findFirst()
                    .map(controller -> controller.self().getRenderState())
                    .orElse(null);
        }
    }
}
