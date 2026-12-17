package electrolyte.greate.content.kinetics.gearbox;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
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
 * Port cycling follows the MIT-licensed Create: Simple Gearboxes behaviour.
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
        if (sourceFace == null) return 1.0f;
        if (!hasShaftTowards(null, BlockPos.ZERO, state, sourceFace) || sourceFace == targetFace) return 0.0f;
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
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos pos = context.getClickedPos();
        level.setBlockAndUpdate(pos, cyclePorts(state));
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
        return InteractionResult.SUCCESS;
    }

    private static BlockState cyclePorts(BlockState state) {
        Direction portA = state.getValue(PORT_A);
        Direction portB = state.getValue(PORT_B);
        int currentIndex = 0;
        int index = 0;
        for (Direction candidateA : DIRECTIONS) {
            for (Direction candidateB : DIRECTIONS) {
                if (candidateA.getAxis() == candidateB.getAxis()) continue;
                if (candidateA == portA && candidateB == portB) currentIndex = index;
                index++;
            }
        }
        int targetIndex = (currentIndex + 1) % index;
        index = 0;
        for (Direction candidateA : DIRECTIONS) {
            for (Direction candidateB : DIRECTIONS) {
                if (candidateA.getAxis() == candidateB.getAxis()) continue;
                if (index == targetIndex) {
                    return state.setValue(PORT_A, candidateA).setValue(PORT_B, candidateB);
                }
                index++;
            }
        }
        return state;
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
