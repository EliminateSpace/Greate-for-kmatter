package electrolyte.greate.content.gtceu.machines.alloyfurnace;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * 合金炉配方优先级：
 * 5+1 / 1+5 先于 4+4；只接受 kmatter:alloy_furnace/ 下的配方。
 */
public class AlloyFurnaceRecipeLogic extends RecipeLogic {

    public AlloyFurnaceRecipeLogic(IRecipeLogicMachine machine) {
        super(machine);
    }

    @Override
    public Iterator<GTRecipe> searchRecipe() {
        List<GTRecipe> recipes = new ArrayList<>();
        for (GTRecipeType type : machine.getRecipeTypes()) {
            type.searchRecipe(machine, recipe -> true).forEachRemaining(recipes::add);
        }
        recipes.removeIf(recipe -> recipe.id == null
                || !recipe.id.getPath().contains("alloy_furnace/"));
        recipes.sort(Comparator.comparingInt(AlloyFurnaceRecipeLogic::priority)
                .reversed()
                .thenComparing(recipe -> recipe.id.toString()));
        return recipes.iterator();
    }

    private static int priority(GTRecipe recipe) {
        String path = recipe.id.getPath();
        if (path.endsWith("_excess_iron") || path.endsWith("_excess_copper")) return 30;
        if (path.endsWith("_excess_coal") || path.endsWith("_excess_zinc")) return 20;
        if (path.endsWith("_balanced")) return 10;
        return 0;
    }
}
