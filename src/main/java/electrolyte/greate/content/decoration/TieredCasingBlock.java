package electrolyte.greate.content.decoration;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class TieredCasingBlock extends CasingBlock {

    private final Material material;

    public TieredCasingBlock(Properties properties, Material material) {
        super(properties);
        this.material = material;
    }

    public Material getMaterial() {
        return material;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(asItem()));
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(asItem());
    }
}
