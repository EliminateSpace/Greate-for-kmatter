package electrolyte.greate.content.kinetics.gearbox;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.content.kinetics.base.IRotate;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Map;

/** Places a parallel / six-way gearbox on a horizontal axis. */
public class TieredVerticalSpecialGearboxItem extends BlockItem {

    private final Material material;

    public TieredVerticalSpecialGearboxItem(Properties properties, Material material, Block block) {
        super(block, properties);
        this.material = material;
    }

    public Material getMaterial() {
        return material;
    }

    @Override
    public void registerBlocks(Map<Block, Item> blockToItemMap, Item item) {
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, Player player, ItemStack stack, BlockState state) {
        Direction.Axis axis = null;
        for (Direction dir : Iterate.horizontalDirections) {
            BlockState neighbour = level.getBlockState(pos.relative(dir));
            if (neighbour.getBlock() instanceof IRotate rotate
                    && rotate.hasShaftTowards(level, pos.relative(dir), neighbour, dir.getOpposite())) {
                if (axis != null && axis != dir.getAxis()) {
                    axis = null;
                    break;
                }
                axis = dir.getAxis();
            }
        }
        Direction.Axis placementAxis = axis == null
                ? player.getDirection().getClockWise().getAxis()
                : axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.AXIS, placementAxis));
        return super.updateCustomBlockEntityTag(pos, level, player, stack, state);
    }
}
