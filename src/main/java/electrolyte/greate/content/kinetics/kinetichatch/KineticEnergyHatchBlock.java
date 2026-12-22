package electrolyte.greate.content.kinetics.kinetichatch;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import electrolyte.greate.registry.ModBlockEntityTypes;
import electrolyte.greate.util.DirectionRotations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

/**
 * 单面进轴的动能能量仓：只有 FACING 那一面接传动杆，其余五面是完整机壳。
 * 进轴面复刻黄铜逆向齿轮箱轴面几何/贴图（核心贴图仅将绿环像素改成绿色），
 * 并由 KineticEnergyHatchVisual 渲染同款旋转轴头。
 * 放置时进轴面朝向玩家，可用 Create 扳手旋转。
 */
public class KineticEnergyHatchBlock extends Block implements EntityBlock, IRotate {

    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final EnumProperty<HatchCasing> APPEARANCE = EnumProperty.create("appearance", HatchCasing.class);
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private final KineticHatchTier hatchTier;
    private final HatchCasing defaultCasing;

    public KineticEnergyHatchBlock(Properties properties, KineticHatchTier hatchTier, HatchCasing defaultCasing) {
        super(properties);
        this.hatchTier = hatchTier;
        this.defaultCasing = defaultCasing;
        registerDefaultState(stateDefinition.any()
                .setValue(FORMED, false)
                .setValue(APPEARANCE, defaultCasing)
                .setValue(FACING, Direction.UP));
    }

    public HatchCasing getDefaultCasing() {
        return defaultCasing;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMED, APPEARANCE, FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    public KineticHatchTier getHatchTier() {
        return hatchTier;
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;
        // 以点击面为轴，从该面外侧看顺时针旋转 90°
        Direction clicked = context.getClickedFace();
        Direction next = DirectionRotations.clockwiseAround(state.getValue(FACING), clicked);
        context.getLevel().setBlock(context.getClickedPos(), state.setValue(FACING, next), 3);
        IWrenchable.playRotateSound(context.getLevel(), context.getClickedPos());
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntityTypes.KINETIC_ENERGY_HATCH.get().create(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (lvl, pos, st, be) -> {
            if (be instanceof KineticBlockEntity kinetic) {
                kinetic.tick();
            }
        };
    }
}
