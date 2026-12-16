package electrolyte.greate.mixin;

import com.simibubi.create.content.kinetics.crank.HandCrankBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// [PACK PATCH] 手摇曲柄转速：Create 硬编码 32 → 读 config/kmatter-hand-crank.txt（默认 2 RPM）
// 注意：类里不能调用 MC 方法（官方 mappings 编译 vs 运行时 SRG），只用 JDK API。
@Mixin(HandCrankBlock.class)
public abstract class MixinHandCrank {

    @Unique
    private static int km$rpm = km$loadRpm();

    @Unique
    private static int km$loadRpm() {
        try {
            Path path = Paths.get("config", "kmatter-hand-crank.txt");
            if (Files.isRegularFile(path)) {
                String raw = new String(Files.readAllBytes(path)).trim();
                int value = Integer.parseInt(raw);
                return Math.max(0, value);
            }
        } catch (Exception ignored) {
            // 文件缺失/格式错 → 用默认值
        }
        return 2;
    }

    @Inject(method = "getRotationSpeed", at = @At("HEAD"), cancellable = true, remap = false)
    private void kmatter_getRotationSpeed(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(km$rpm);
    }
}
