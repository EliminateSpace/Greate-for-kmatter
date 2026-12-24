package electrolyte.greate.mixin.belt;

import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import electrolyte.greate.content.kinetics.machine.LowerBeltProcessingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BeltProcessingBehaviour.class)
public class MixinBeltProcessingBehaviour {

    /** 紧贴传送带/置物台正上方一格的 Greate 加工方块本身不应被当作挡路方块。 */
    @Inject(method = "isBlocked", at = @At("HEAD"), cancellable = true, remap = false)
    private static void greate$allowLowerProcessor(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (level.getBlockState(pos.above()).getBlock() instanceof LowerBeltProcessingBlock) {
            cir.setReturnValue(false);
        }
    }
}
