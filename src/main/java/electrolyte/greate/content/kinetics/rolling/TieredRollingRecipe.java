package electrolyte.greate.content.kinetics.rolling;

import electrolyte.greate.content.processing.recipe.TieredProcessingRecipe;
import electrolyte.greate.content.processing.recipe.TieredProcessingRecipeBuilder.TieredProcessingRecipeParams;
import electrolyte.greate.registry.ModRecipeTypes;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class TieredRollingRecipe extends TieredProcessingRecipe<RecipeWrapper> {

    public TieredRollingRecipe(TieredProcessingRecipeParams params) {
        super(ModRecipeTypes.ROLLING, params);
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    public boolean canSpecifyDuration() {
        return true;
    }

    @Override
    public boolean matches(RecipeWrapper container, Level level) {
        if (container.isEmpty() || ingredients.isEmpty()) {
            return false;
        }
        return ingredients.get(0).test(container.getItem(0));
    }
}
