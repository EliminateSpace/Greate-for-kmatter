package electrolyte.greate.content.kinetics.machine;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredShaftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

import static electrolyte.greate.GreateValues.TM;
import static electrolyte.greate.registry.GreateTagPrefixes.shaft;

/**
 * 新单方块机器的公共方块层：水平朝向 + 沿朝向轴进出轴 + T0→T7 材料档位。
 * 交互与配方行为由 BlockEntity/交互适配器提供；此处不绑定库存模型。
 */
public abstract class TieredSingleBlockMachineBlock extends HorizontalKineticBlock implements ITieredBlock, ITieredShaftBlock, IWrenchable, LowerBeltProcessingBlock {

    private int tier;
    private final MachineTier machineTier;
    private final Supplier<Block> shaftBlock;

    protected TieredSingleBlockMachineBlock(Properties properties, MachineTier machineTier) {
        super(properties);
        this.machineTier = machineTier;
        this.tier = machineTier.greateTier();
        this.shaftBlock = () -> ChemicalHelper.getBlock(shaft, machineTier.material());
    }

    public MachineTier getMachineTier() {
        return machineTier;
    }

    @Override
    public int getTier() {
        return tier;
    }

    @Override
    public void setTier(int tier) {
        this.tier = tier;
    }

    @Override
    public Material getMaterial() {
        return TM[tier];
    }

    @Override
    public Block getShaft() {
        return shaftBlock.get();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        // 默认进轴面为背面（facing 的反方向）；机器模型在背面露出转轴/齿轮。
        return face == state.getValue(HORIZONTAL_FACING).getOpposite();
    }
}
