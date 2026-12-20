package electrolyte.greate.content.kinetics.sequencer;

import com.simibubi.create.content.kinetics.transmission.sequencer.Instruction;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class TieredSequencedGearshiftBlockEntity extends SequencedGearshiftBlockEntity implements ITieredKineticBlockEntity {

    private final int maxInstructions;

    public TieredSequencedGearshiftBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.maxInstructions = state.getBlock() instanceof TieredSequencedGearshiftBlock block
                ? getMaxInstructionsForTier(block.getTier()) : 5;
    }

    public int getMaxInstructions() {
        return maxInstructions;
    }

    /**
     * STATE 已通过 Mixin 扩到 [0..64]，run(i) 写入 i+1，因此最多 64 条指令。
     */
    public static int getMaxInstructionsForTier(int tier) {
        return switch (tier) {
            case 0 -> 5;
            case 1 -> 8;
            case 2 -> 12;
            case 3 -> 16;
            case 4 -> 24;
            case 5 -> 32;
            case 6 -> 48;
            default -> 64;
        };
    }

    @Override
    public Instruction getInstruction(int index) {
        if (index >= 64) {
            return null;
        }
        return super.getInstruction(index);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (getBlockState().getBlock() instanceof TieredSequencedGearshiftBlock block) {
            return ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, block.getMaterial(), speed);
        }
        return false;
    }
}
