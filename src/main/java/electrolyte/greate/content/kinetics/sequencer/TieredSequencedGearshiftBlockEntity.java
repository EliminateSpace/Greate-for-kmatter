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
     * Create 的 SequencedGearshiftBlock.STATE 只有 0..5，run(i) 会写入 i+1，
     * 因此最多只能执行 5 条指令；超过会抛 IllegalArgumentException 导致服务器崩溃。
     * 这里统一限制为 5（旧存档里多出来的指令通过 getInstruction 截断）。
     */
    public static int getMaxInstructionsForTier(int tier) {
        return 5;
    }

    @Override
    public Instruction getInstruction(int index) {
        if (index >= 5) {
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
