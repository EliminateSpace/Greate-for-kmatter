package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * 成型部件（GT 总线/仓、状态检测器、动能仓）的机壳连接纹理：
 * - 未成型：完全不连接，保留基础模型的黄铜边框；
 * - 成型后：把相邻的黄铜机壳（以及同一多方块里的其它成型部件）当成同一种机壳连接，
 *   于是只在多方块最外沿显示边框，内部与墙面无缝。
 *
 * 成型状态优先从方块状态属性读取（GT 的 is_formed 或自定义的 formed），
 * 这样在区块网格构建线程里也能正确判断，不依赖方块实体。
 */
public class PartCasingCTBehaviour extends ConnectedTextureBehaviour.Base {

    private final CTSpriteShiftEntry shift = AllSpriteShifts.BRASS_CASING;

    @Override
    public boolean connectsTo(BlockState state, BlockState neighbour, BlockAndTintGetter level,
                              BlockPos pos, BlockPos neighbourPos, Direction face) {
        if (!isFormed(state, level, pos)) {
            return false;
        }
        if (isBeingBlocked(state, level, pos, neighbourPos, face)) {
            return false;
        }
        return neighbour.is(AllBlocks.BRASS_CASING.get())
                || neighbour.getBlock() == state.getBlock()
                || isFormedPart(level, neighbourPos);
    }

    @Override
    public CTSpriteShiftEntry getShift(BlockState state, Direction direction, TextureAtlasSprite sprite) {
        return shift;
    }

    public static boolean isFormedState(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof BooleanProperty bool && isFormedProperty(property)) {
                return state.getValue(bool);
            }
        }
        return false;
    }

    private static boolean isFormed(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof BooleanProperty bool && isFormedProperty(property)) {
                return state.getValue(bool);
            }
        }
        return isFormedPart(level, pos);
    }

    private static boolean isFormedProperty(Property<?> property) {
        String name = property.getName();
        return name.equals("formed") || name.equals("is_formed");
    }

    public static boolean isFormedPart(BlockAndTintGetter level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IMultiPart part) {
            return part.isFormed();
        }
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        return machine instanceof IMultiPart part && part.isFormed();
    }
}
