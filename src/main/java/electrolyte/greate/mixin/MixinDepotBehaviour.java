package electrolyte.greate.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import electrolyte.greate.content.kinetics.machine.LowerBeltProcessingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DepotBehaviour.class)
public class MixinDepotBehaviour {

    /**
     * Create 原生机器仍按 above(2) 查找；Greate 标记机器只接受紧贴置物台正上方一格 (above(1))，
     * above(2) 的 Greate 机器会被忽略。
     */
    @WrapOperation(
            method = "tick()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/BlockEntityBehaviour;get(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lcom/simibubi/create/foundation/blockEntity/behaviour/BehaviourType;)Lcom/simibubi/create/foundation/blockEntity/behaviour/BlockEntityBehaviour;"
            ),
            remap = false
    )
    @SuppressWarnings("unchecked")
    private static <T extends BlockEntityBehaviour> T greate$lowerDepotProcessing(BlockGetter level, BlockPos pos, BehaviourType<T> type, Operation<T> original) {
        T value = original.call(level, pos, type);
        if (value != null && !(level.getBlockState(pos).getBlock() instanceof LowerBeltProcessingBlock)) {
            return value;
        }
        if (type != BeltProcessingBehaviour.TYPE) {
            return value;
        }
        BlockPos lowerPos = pos.below();
        if (level.getBlockState(lowerPos).getBlock() instanceof LowerBeltProcessingBlock) {
            T lower = BlockEntityBehaviour.get(level, lowerPos, type);
            if (lower != null) {
                return lower;
            }
        }
        return null;
    }
}
