package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * 成型部件的机壳连接纹理：连接对象是「控制器 partAppearance 指定的机壳方块」，
 * 因此合金炉（黄铜机壳）的总线会和黄铜机壳一致，换成其它控制器的机壳也同理。
 *
 * 未成型时（仅对非 GT 机器方块）不连接，保留基础模型边框。
 */
public class PartCasingCTBehaviour extends ConnectedTextureBehaviour.Base {

    private final CTSpriteShiftEntry shift;
    private final Block appearanceBlock;

    public PartCasingCTBehaviour(CTSpriteShiftEntry shift, Block appearanceBlock) {
        this.shift = shift;
        this.appearanceBlock = appearanceBlock;
    }

    @Override
    public boolean connectsTo(BlockState state, BlockState neighbour, BlockAndTintGetter level,
                              BlockPos pos, BlockPos neighbourPos, Direction face) {
        if (!(state.getBlock() instanceof IMachineBlock) && !isFormed(state, level, pos)) {
            return false;
        }
        if (isBeingBlocked(state, level, pos, neighbourPos, face)) {
            return false;
        }
        if (neighbour.getBlock() == appearanceBlock || neighbour.getBlock() == state.getBlock()) {
            return true;
        }
        // 同一个多方块里的其它部件（总线/仓/状态检测器/动能仓）也算机壳的一部分，彼此之间不画边框
        return isSameMultiblockPart(level, pos, neighbourPos);
    }

    private static boolean isSameMultiblockPart(BlockAndTintGetter level, BlockPos pos, BlockPos neighbourPos) {
        if (!(MetaMachine.getMachine(level, pos) instanceof IMultiPart part)
                || !(MetaMachine.getMachine(level, neighbourPos) instanceof IMultiPart neighbourPart)) {
            return false;
        }
        if (!part.isFormed() || !neighbourPart.isFormed()) {
            return false;
        }
        for (IMultiController controller : part.getControllers()) {
            if (neighbourPart.hasController(controller.self().getPos())) {
                return true;
            }
        }
        return false;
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
