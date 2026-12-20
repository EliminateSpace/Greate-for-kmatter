package electrolyte.greate.content.kinetics.sequencer;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.fml.DistExecutor;

public class TieredSequencedGearshiftBlock extends SequencedGearshiftBlock implements ITieredBlock {

    private final Material material;
    private int tier;

    public TieredSequencedGearshiftBlock(Properties properties, Material material) {
        super(properties);
        this.material = material;
    }

    @Override
    public java.util.List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return java.util.List.of(new ItemStack(asItem()));
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(asItem());
    }

    @Override
    protected void displayScreen(SequencedGearshiftBlockEntity be, Player player) {
        // Create 的 use() 在客户端和集成服务端都会走到这里；必须只在客户端打开界面，
        // 否则会在服务器线程调用 setScreen 导致 "Rendersystem called from wrong thread"。
        if (player.level().isClientSide && be instanceof TieredSequencedGearshiftBlockEntity tiered) {
            DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> electrolyte.greate.content.kinetics.sequencer.client.TieredSequencerClient.open(tiered));
        }
    }

    @Override
    public BlockEntityType<? extends SequencedGearshiftBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.TIERED_SEQUENCED_GEARSHIFT.get();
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
        return material;
    }
}
