package electrolyte.greate.mixin;

import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.config.CStress;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(CStress.class)
public class MixinCStress {

    @Shadow(remap = false) @Final protected Map<ResourceLocation, ConfigValue<Double>> capacities;

    // [PACK PATCH] 手摇/水车不再覆盖默认容量：
    // 原实现会重复 define 同一配置路径，导致 create-server.toml 里的值读不到
    // （实测恒为 hand_crank=0.25 / water_wheel=1 / large_water_wheel=8）。
    // 包内需要靠配置文件调容量（手摇 128 / 小水车 256 / 大水车 1024），
    // 所以这三个键交还给 Create 自己的原始 ConfigValue。
    // 注意：路径必须写死字符串，不能调 ResourceLocation.getPath()
    //      （本 fork 用官方 mappings 编译，MC 方法名与运行时 SRG 不一致会 NoSuchMethodError）。
    @Unique private static final Map<String, Double> greate_NEW_DEFAULT_CAPACITIES = Map.of(
            "windmill_bearing", 128d,
            "steam_engine", 256d,
            "creative_motor", 2097152d
    );

    @Inject(method = "registerAll", at = @At("RETURN"), remap = false)
    private void greate_setDefaultCapacity(Builder builder, CallbackInfo ci) {
        greate_NEW_DEFAULT_CAPACITIES.forEach((path, value) ->
                this.capacities.put(Create.asResource(path), builder.define(path, value)));
    }
}
