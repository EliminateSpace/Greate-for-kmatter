package electrolyte.greate.content.kinetics.gearbox;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;

import java.util.List;

/**
 * Tiered L-shaped (elbow) gearbox: exactly two perpendicular shaft ports.
 * Wrenching rotates both ports around the clicked face axis, clockwise as seen
 * from the clicked face (including the negative faces, hence the axis-direction check).
 */
public class TieredElbowGearboxBlock extends KineticBlock
        implements IBE<TieredAdvancedGearboxBlockEntity>, ITieredBlock, TieredTransmissionBlock {

    public static final DirectionProperty PORT_A = DirectionProperty.create("port_a");
    public static final DirectionProperty PORT_B = DirectionProperty.create("port_b");
    private static final Direction[] DIRECTIONS = Direction.values();

    private final Material material;
    private int tier;

    public TieredElbowGearboxBlock(Properties properties, Material material) {
        super(properties);
        this.material = material;
        registerDefaultState(defaultBlockState().setValue(PORT_A, Direction.NORTH).setValue(PORT_B, Direction.EAST));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PORT_A, PORT_B);
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.PUSH_ONLY;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(PORT_A).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(PORT_A) || face == state.getValue(PORT_B);
    }

    @Override
    public float getTransmissionSpeedModifier(BlockState state, Direction sourceFace, Direction targetFace) {
        if (!hasShaftTowards(null, BlockPos.ZERO, state, targetFace)) return 0.0f;
        // SplitShaft 传播会查询输入面自身（targetFace == sourceFace）来确认上游连接，必须返回 1；
        // 返回 0 会让整条输入边失效，齿轮箱拿到 0 RPM。
        if (sourceFace == null || sourceFace == targetFace) return 1.0f;
        if (!hasShaftTowards(null, BlockPos.ZERO, state, sourceFace)) return 0.0f;
        return TieredTransmissionBlock.keepFaceClockwise(sourceFace, targetFace);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction playerFacing = context.getHorizontalDirection();
        return defaultBlockState()
                .setValue(PORT_A, playerFacing.getOpposite())
                .setValue(PORT_B, playerFacing.getClockWise());
    }

    @Override
    public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation) {
        return rotatePorts(state, rotation);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return rotatePorts(state, rotation);
    }

    private static BlockState rotatePorts(BlockState state, Rotation rotation) {
        return state.setValue(PORT_A, rotation.rotate(state.getValue(PORT_A)))
                .setValue(PORT_B, rotation.rotate(state.getValue(PORT_B)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(PORT_A, mirror.mirror(state.getValue(PORT_A)))
                .setValue(PORT_B, mirror.mirror(state.getValue(PORT_B)));
    }

    @Override
    protected boolean areStatesKineticallyEquivalent(BlockState state1, BlockState state2) {
        return state1.getBlock() == state2.getBlock()
                && state1.getValue(PORT_A) == state2.getValue(PORT_A)
                && state1.getValue(PORT_B) == state2.getValue(PORT_B);
    }

    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        if (targetedFace == null) {
            return originalState;
        }
        Direction.Axis axis = targetedFace.getAxis();
        boolean clockwise = targetedFace.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        Direction portA = originalState.getValue(PORT_A);
        Direction portB = originalState.getValue(PORT_B);
        return originalState
                .setValue(PORT_A, clockwise ? portA.getClockWise(axis) : portA.getCounterClockWise(axis))
                .setValue(PORT_B, clockwise ? portB.getClockWise(axis) : portB.getCounterClockWise(axis));
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockState rotated = getRotatedBlockState(state, context.getClickedFace());
        BlockPos pos = context.getClickedPos();
        if (rotated.equals(state) || !rotated.canSurvive(level, pos)) return InteractionResult.PASS;
        // 端口集合改变时不能当作同一动力学状态：先让 Create 拆掉旧网络，再刷新相邻连接。
        KineticBlockEntity.switchToBlockState(level, pos, rotated);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof KineticBlockEntity kinetic) {
            kinetic.clearKineticInformation();
            kinetic.updateSpeed = true;
            kinetic.preventSpeedUpdate = 0;
        }
        level.updateNeighborsAt(pos, this);
        for (Direction direction : DIRECTIONS) {
            level.updateNeighborsAt(pos.relative(direction), this);
        }
        IWrenchable.playRotateSound(level, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(asItem()));
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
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
