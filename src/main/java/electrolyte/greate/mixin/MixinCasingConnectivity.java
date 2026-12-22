package electrolyte.greate.mixin;

import com.simibubi.create.content.decoration.encasing.CasingConnectivity;
import electrolyte.greate.content.kinetics.kinetichatch.HatchCasing;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 动能能量仓只在成型后参与外部机壳的连接表，并按当前外观（控制器 partAppearance）
 * 返回对应机壳条目；未成型返回 null，周围机壳不会与它融合。
 */
@Mixin(value = CasingConnectivity.class, remap = false)
public abstract class MixinCasingConnectivity {

    @Inject(method = "get", at = @At("HEAD"), cancellable = true, remap = false)
    private void greate$dynamicHatchCasing(BlockState state, CallbackInfoReturnable<CasingConnectivity.Entry> cir) {
        if (!(state.getBlock() instanceof KineticEnergyHatchBlock)) {
            return;
        }
        if (!state.getValue(KineticEnergyHatchBlock.FORMED)) {
            cir.setReturnValue(null);
            return;
        }
        HatchCasing casing = state.getValue(KineticEnergyHatchBlock.APPEARANCE);
        CasingConnectivity self = (CasingConnectivity) (Object) this;
        cir.setReturnValue(self.get(casing.block().defaultBlockState()));
    }
}
