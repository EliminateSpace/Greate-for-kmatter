package electrolyte.greate.mixin;

import com.simibubi.create.content.kinetics.crank.HandCrankBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// [PACK PATCH] 手摇曲柄转速 32RPM → 2RPM（Create 硬编码 getRotationSpeed，只能 mixin 改）
@Mixin(HandCrankBlock.class)
public abstract class MixinHandCrank {

    @Inject(method = "getRotationSpeed", at = @At("HEAD"), cancellable = true, remap = false)
    private void kmatter_getRotationSpeed(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(2);
    }
}
