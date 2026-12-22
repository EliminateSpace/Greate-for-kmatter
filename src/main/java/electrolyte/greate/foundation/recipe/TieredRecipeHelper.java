package electrolyte.greate.foundation.recipe;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.List;

public class TieredRecipeHelper {

    public static final TieredRecipeHelper INSTANCE = new TieredRecipeHelper();

    /**
     * 所有配方输出（含概率副产物）在任意机器等级都可参与结算。
     * 原先 Greate 对粉碎/磨粉配方在 HS 以下只保留首个/必出输出；
     * 这里移除 HS+ 门槛，副产物能力仍由配方自身的多输出与概率定义保留。
     */
    public List<ItemStack> getItemResults(Recipe<?> recipe, int machineTier) {
        if (recipe instanceof ProcessingRecipe<?> pr) {
            return new ArrayList<>(pr.rollResults(pr.getRollableResults()));
        }
        return List.of(ItemStack.EMPTY);
    }
}
