package electrolyte.greate.content.kinetics.lathe;

import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlockEntity;
import electrolyte.greate.registry.Lathes;
import electrolyte.greate.registry.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TieredLatheBlockEntity extends TieredSingleBlockMachineBlockEntity {

    public TieredLatheBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean shouldAddBeltProcessingBehaviour() {
        BlockState state = getBlockState();
        return !(state.getBlock() instanceof TieredLatheBlock lathe && lathe.usesTwoBlockLayout());
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof TieredLatheBlock lathe) || !lathe.usesTwoBlockLayout()) {
            return;
        }
        BlockPos front = worldPosition.relative(state.getValue(TieredLatheBlock.HORIZONTAL_FACING));
        BlockState frontState = level.getBlockState(front);
        if (!(frontState.getBlock() instanceof TieredLatheBedBlock) && frontState.canBeReplaced()) {
            level.setBlock(front, Lathes.LATHE_BED.get().defaultBlockState()
                    .setValue(TieredLatheBedBlock.FACING, state.getValue(TieredLatheBlock.HORIZONTAL_FACING))
                    .setValue(TieredLatheBedBlock.TIER, lathe.getMachineTier().projectTier()), Block.UPDATE_ALL);
        }
    }

    @Override
    protected BlockPos getParticleSourcePos() {
        BlockState state = getBlockState();
        if (state.getBlock() instanceof TieredLatheBlock lathe && lathe.usesTwoBlockLayout()) {
            return worldPosition.relative(state.getValue(TieredLatheBlock.HORIZONTAL_FACING)).below();
        }
        return super.getParticleSourcePos();
    }

    @Override
    protected RecipeType<?> getRecipeType() {
        return ModRecipeTypes.TURNING.getType();
    }

    @Override
    protected String getRecipeLabel() {
        return "Turning";
    }
}
