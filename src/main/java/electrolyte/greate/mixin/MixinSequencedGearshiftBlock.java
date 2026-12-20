package electrolyte.greate.mixin;

import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 把可编程齿轮箱的 STATE 上限从 5 扩到 64。
 * SequencedGearshiftBlockEntity.run(i) 会写入 STATE = i + 1，所以 [0..64] 最多支持 64 条指令。
 */
@Mixin(SequencedGearshiftBlock.class)
public class MixinSequencedGearshiftBlock {

    @ModifyArg(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/properties/IntegerProperty;create(Ljava/lang/String;II)Lnet/minecraft/world/level/block/state/properties/IntegerProperty;"
            ),
            index = 2
    )
    private static int greate$expandStateRange(int max) {
        return 64;
    }
}
