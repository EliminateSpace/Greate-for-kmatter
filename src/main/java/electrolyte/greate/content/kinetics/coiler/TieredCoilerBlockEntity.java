package electrolyte.greate.content.kinetics.coiler;

import electrolyte.greate.content.kinetics.machine.TieredSingleBlockMachineBlockEntity;
import electrolyte.greate.registry.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TieredCoilerBlockEntity extends TieredSingleBlockMachineBlockEntity {

    public TieredCoilerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RecipeType<?> getRecipeType() {
        return ModRecipeTypes.COILING.getType();
    }

    @Override
    protected String getRecipeLabel() {
        return "Coiling";
    }
}
