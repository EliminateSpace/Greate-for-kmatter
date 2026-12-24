package electrolyte.greate.mixin.belt;

import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.BeltInventory;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import electrolyte.greate.content.kinetics.machine.LowerBeltProcessingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BeltInventory.class)
public abstract class MixinBeltInventory {

    @Shadow(remap = false)
    @Final
    BeltBlockEntity belt;

    /**
     * Create 原生机器仍查找 above(2)；Greate 标记机器只允许紧贴传送带正上方一格 (above(1))，
     * 旧的 above(2) 摆法不再被识别。
     */
    @Inject(method = "getBeltProcessingAtSegment", at = @At("RETURN"), cancellable = true, remap = false)
    private void greate$lowerProcessingOnly(int segment, CallbackInfoReturnable<BeltProcessingBehaviour> cir) {
        Level level = belt.getLevel();
        if (level == null) {
            return;
        }
        BlockPos upperPos = BeltHelper.getPositionForOffset(belt, segment).above(2);
        BlockState upperState = level.getBlockState(upperPos);
        BeltProcessingBehaviour original = cir.getReturnValue();
        if (original != null && !(upperState.getBlock() instanceof LowerBeltProcessingBlock)) {
            return;
        }
        BlockPos lowerPos = upperPos.below();
        BlockState lowerState = level.getBlockState(lowerPos);
        if (lowerState.getBlock() instanceof LowerBeltProcessingBlock) {
            BlockEntityBehaviour behaviour = BlockEntityBehaviour.get(level, lowerPos, BeltProcessingBehaviour.TYPE);
            if (behaviour instanceof BeltProcessingBehaviour bpb) {
                cir.setReturnValue(bpb);
                return;
            }
        }
        if (original != null) {
            cir.setReturnValue(null);
        }
    }
}
