package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import electrolyte.greate.content.gtceu.machines.statusdetector.MultiblockStatusDetectorBlock;
import electrolyte.greate.content.kinetics.kinetichatch.HatchCasing;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlock;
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
        if (state.getBlock() instanceof KineticEnergyHatchBlock && !state.getValue(KineticEnergyHatchBlock.FORMED)) {
            return false;
        }
        if (neighbour.getBlock() == appearanceBlock) {
            return true;
        }
        if (neighbour.getBlock() == state.getBlock()) {
            if (state.getBlock() instanceof KineticEnergyHatchBlock) {
                return neighbour.getValue(KineticEnergyHatchBlock.FORMED)
                        && HatchCasing.fromState(neighbour).block() == appearanceBlock;
            }
            return true;
        }
        return isCasingNeighbour(level, neighbourPos, neighbour);
    }

    /**
     * 只有这些方块算机壳模型的一部分：总线/仓（GT 部件，外观与控制器机壳一致）、
     * 状态检测器、动能能量仓、多方块控制器。齿轮、玻璃等普通方块都不算。
     */
    private boolean isCasingNeighbour(BlockAndTintGetter level, BlockPos neighbourPos, BlockState neighbour) {
        if (neighbour.getBlock() instanceof KineticEnergyHatchBlock) {
            return neighbour.getValue(KineticEnergyHatchBlock.FORMED)
                    && HatchCasing.fromState(neighbour).block() == appearanceBlock;
        }
        if (neighbour.getBlock() instanceof MultiblockStatusDetectorBlock) {
            return true;
        }
        MetaMachine machine = MetaMachine.getMachine(level, neighbourPos);
        if (machine instanceof IMultiController) {
            return true;
        }
        if (machine instanceof IMultiPart part && part.isFormed()) {
            BlockState appearance = part.getFormedAppearance(neighbour, neighbourPos, null);
            return appearance != null && appearance.getBlock() == appearanceBlock;
        }
        return false;
    }

    @Override
    public CTSpriteShiftEntry getShift(BlockState state, Direction direction, TextureAtlasSprite sprite) {
        // 动能能量仓未成型时不做 CTM 融合，成型后才按控制器/自身外观连接。
        if (state.getBlock() instanceof KineticEnergyHatchBlock && !state.getValue(KineticEnergyHatchBlock.FORMED)) {
            return null;
        }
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
