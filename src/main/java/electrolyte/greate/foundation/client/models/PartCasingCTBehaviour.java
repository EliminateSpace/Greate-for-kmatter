package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * 成型部件（GT 总线/仓、状态检测器、动能仓）的机壳连接纹理。
 *
 * 连接规则完全沿用 Create 的黄铜机壳（EncasedCTBehaviour + CasingConnectivity），
 * 因此边角/台阶处的边框逻辑与黄铜机壳一致；只额外加一条：
 * 未成型时不连接，保留基础模型的边框。
 */
public class PartCasingCTBehaviour extends EncasedCTBehaviour {

    public PartCasingCTBehaviour() {
        super(AllSpriteShifts.BRASS_CASING);
    }

    @Override
    public boolean connectsTo(BlockState state, BlockState neighbour, BlockAndTintGetter level,
                              BlockPos pos, BlockPos neighbourPos, Direction face) {
        // GT 机器（总线/仓）：未成型时用的是电压机壳贴图，本身就不会被黄铜机壳贴图替换，
        // 不需要再看成型状态；这样做也避免区块网格线程里拿不到方块实体而误判为未成型。
        if (!(state.getBlock() instanceof IMachineBlock) && !isFormed(state, level, pos)) {
            return false;
        }
        return super.connectsTo(state, neighbour, level, pos, neighbourPos, face);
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
