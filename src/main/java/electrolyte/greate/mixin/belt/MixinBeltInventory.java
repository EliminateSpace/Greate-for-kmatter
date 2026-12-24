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

    @Inject(method = "getBeltProcessingAtSegment", at = @At("RETURN"), cancellable = true, remap = false)
    private void greate$lowerProcessingFallback(int segment, CallbackInfoReturnable<BeltProcessingBehaviour> cir) {
        if (cir.getReturnValue() != null) {
            return;
        }
        Level level = belt.getLevel();
        if (level == null) {
            return;
        }
        BlockPos lowerPos = BeltHelper.getPositionForOffset(belt, segment).above();
        BlockState lowerState = level.getBlockState(lowerPos);
        if (!(lowerState.getBlock() instanceof LowerBeltProcessingBlock)) {
            return;
        }
        BlockEntityBehaviour behaviour = BlockEntityBehaviour.get(level, lowerPos, BeltProcessingBehaviour.TYPE);
        if (behaviour instanceof BeltProcessingBehaviour bpb) {
            cir.setReturnValue(bpb);
        }
    }
}
