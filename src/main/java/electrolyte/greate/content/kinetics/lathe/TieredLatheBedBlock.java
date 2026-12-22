package electrolyte.greate.content.kinetics.lathe;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraft.server.level.ServerLevel;
import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.registry.Lathes;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * 车床前格：隐藏的通用床身块，状态中的档位决定材质模型。
 * 不注册物品；拆除时与后格主轴箱联动，按当前档位掉落 1 个车床物品。
 */
public class TieredLatheBedBlock extends Block implements IBE<TieredLatheBedBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty TIER = IntegerProperty.create("tier", 0, 7);

    public TieredLatheBedBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(TIER, 2));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TIER);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
        if (state.getBlock() == newState.getBlock() || level.isClientSide || isMoving || TieredLatheBlock.isRemovingCompanion()) {
            return;
        }
        BlockPos mainPos = pos.relative(state.getValue(FACING).getOpposite());
        BlockState mainState = level.getBlockState(mainPos);
        if (mainState.getBlock() instanceof TieredLatheBlock lathe
                && lathe.usesTwoBlockLayout()
                && mainState.getValue(TieredLatheBlock.HORIZONTAL_FACING) == state.getValue(FACING)
                && lathe.getMachineTier().projectTier() == state.getValue(TIER)) {
            TieredLatheBlock.removeCompanion(level, mainPos);
        }
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(level, pos, level.getBlockState(pos), player);
        MinecraftForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            return InteractionResult.SUCCESS;
        }
        Item item = latheItem(state);
        if (item != Items.AIR) {
            if (player != null && !player.isCreative()) {
                player.getInventory().placeItemBackInInventory(new ItemStack(item));
            } else if (player == null) {
                Block.popResource(level, pos, new ItemStack(item));
            }
        }
        state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY, true);
        level.removeBlock(pos, false);
        IWrenchable.playRemoveSound(level, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = state.getValue(FACING);
        BlockPos mainPos = pos.relative(facing.getOpposite());
        BlockState mainState = level.getBlockState(mainPos);
        if (mainState.getBlock() instanceof TieredLatheBlock lathe
                && lathe.usesTwoBlockLayout()
                && mainState.getValue(TieredLatheBlock.HORIZONTAL_FACING) == facing
                && lathe.getMachineTier().projectTier() == state.getValue(TIER)) {
            return lathe.rotateWhole(mainState, level, mainPos, context.getClickedFace());
        }
        return InteractionResult.PASS;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        Item item = latheItem(state);
        return item == Items.AIR ? List.of() : List.of(new ItemStack(item));
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        Item item = latheItem(state);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private Item latheItem(BlockState state) {
        int tier = state.getValue(TIER);
        if (tier < 0 || tier >= Lathes.LATHES.length || Lathes.LATHES[tier] == null) {
            return Items.AIR;
        }
        return Lathes.LATHES[tier].get().asItem();
    }

    @Override
    public Class<TieredLatheBedBlockEntity> getBlockEntityClass() {
        return TieredLatheBedBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TieredLatheBedBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.TIERED_LATHE_BED.get();
    }
}
