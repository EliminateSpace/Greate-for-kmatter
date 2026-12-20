package electrolyte.greate.content.kinetics.gearbox;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.function.Supplier;

/**
 * Tiered parallel / six-way / inverted gearboxes.
 * The crossing gearbox itself is still Greate's regular tiered gearbox.
 */
public class TieredAdvancedGearboxBlock extends RotatedPillarKineticBlock
        implements IBE<TieredAdvancedGearboxBlockEntity>, ITieredBlock, TieredTransmissionBlock {

    public enum Type {
        PARALLEL,
        SIX_WAY,
        INVERTED
    }

    private final Material material;
    private final Type type;
    private int tier;
    private Supplier<Item> verticalItem;

    public TieredAdvancedGearboxBlock(Properties properties, Material material, Type type) {
        super(properties);
        this.material = material;
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    public void setVerticalItem(Supplier<Item> verticalItem) {
        this.verticalItem = verticalItem;
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.PUSH_ONLY;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, Direction.Axis.Y);
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        if (type == Type.SIX_WAY) return true;
        if (type == Type.INVERTED) return face.getAxis() == state.getValue(AXIS);
        return face.getAxis() != state.getValue(AXIS);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public float getTransmissionSpeedModifier(BlockState state, Direction sourceFace, Direction targetFace) {
        if (sourceFace == null) return type == Type.INVERTED ? -1.0f : 1.0f;
        if (type == Type.SIX_WAY) return TieredTransmissionBlock.sixWayModifier(state, sourceFace, targetFace);
        if (type == Type.PARALLEL) return TieredTransmissionBlock.parallelModifier(sourceFace, targetFace);
        // 逆向：两端同轴，keepFaceClockwise 对相对面返回 -1，即输出反向
        return TieredTransmissionBlock.keepFaceClockwise(sourceFace, targetFace);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        if (state.getValue(AXIS) != Direction.Axis.Y && verticalItem != null) {
            return List.of(new ItemStack(verticalItem.get()));
        }
        return List.of(new ItemStack(asItem()));
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        if (state.getValue(AXIS) != Direction.Axis.Y && verticalItem != null) {
            return new ItemStack(verticalItem.get());
        }
        return new ItemStack(asItem());
    }

    @Override
    public Class<TieredAdvancedGearboxBlockEntity> getBlockEntityClass() {
        return TieredAdvancedGearboxBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TieredAdvancedGearboxBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.TIERED_SPECIAL_GEARBOX.get();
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
