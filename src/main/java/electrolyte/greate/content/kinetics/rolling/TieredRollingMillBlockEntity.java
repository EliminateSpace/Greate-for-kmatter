package electrolyte.greate.content.kinetics.rolling;

import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlockEntity;
import electrolyte.greate.registry.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TieredRollingMillBlockEntity extends TieredSingleBlockMachineBlockEntity {

    public TieredRollingMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RecipeType<?> getRecipeType() {
        return ModRecipeTypes.ROLLING.getType();
    }

    @Override
    protected String getRecipeLabel() {
        return "Rolling";
    }
}
