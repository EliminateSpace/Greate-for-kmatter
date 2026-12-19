package electrolyte.greate.content.gtceu.machines.alloyfurnace;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * 合金炉使用“编程电路编号”作为固定优先级：编号大的先试。
 * 3 = 5+1 惩罚，2 = 1+5 惩罚，1 = 4+4 平衡。
 * 机器自己写入电路，玩家手动放的电路会被覆盖。
 */
public class AlloyFurnaceRecipeLogic extends RecipeLogic {

    private static final int HIGHEST_CIRCUIT = 3;
    private static final int LOWEST_CIRCUIT = 1;

    public AlloyFurnaceRecipeLogic(IRecipeLogicMachine machine) {
        super(machine);
    }

    @Override
    public Iterator<GTRecipe> searchRecipe() {
        for (int circuit = HIGHEST_CIRCUIT; circuit >= LOWEST_CIRCUIT; circuit--) {
            setCircuit(circuit);
            final int currentCircuit = circuit;
            List<GTRecipe> recipes = new ArrayList<>();
            super.searchRecipe().forEachRemaining(recipes::add);
            // GT 的配方查找可能不会把电路配置当作过滤条件（只按物品/NBT 建索引），
            // 所以这里再按配方 ID 校验一次，避免 4+4 在电路 3 的循环里就被 balanced 配方命中。
            recipes.removeIf(recipe -> recipe.id == null
                    || !recipe.id.getPath().contains("alloy_furnace/")
                    || !circuitMatches(recipe, currentCircuit));
            if (!recipes.isEmpty()) {
                recipes.sort(Comparator.comparingInt(AlloyFurnaceRecipeLogic::priority)
                        .reversed()
                        .thenComparing(recipe -> recipe.id.toString()));
                return recipes.iterator();
            }
        }
        setCircuit(0);
        return Collections.emptyIterator();
    }

    /** 配方实际需要的电路编号；未知配方返回 -1（不限制）。 */
    private static int circuitOf(GTRecipe recipe) {
        if (recipe.id == null) return -1;
        String path = recipe.id.getPath();
        if (path.endsWith("_excess_iron") || path.endsWith("_excess_copper")) return 3;
        if (path.endsWith("_excess_coal") || path.endsWith("_excess_zinc")) return 2;
        if (path.endsWith("_balanced")) return 1;
        return -1;
    }

    private static boolean circuitMatches(GTRecipe recipe, int circuit) {
        int required = circuitOf(recipe);
        return required < 0 || required == circuit;
    }

    private static int priority(GTRecipe recipe) {
        String path = recipe.id.getPath();
        if (path.endsWith("_excess_iron") || path.endsWith("_excess_copper")) return 30;
        if (path.endsWith("_excess_coal") || path.endsWith("_excess_zinc")) return 20;
        if (path.endsWith("_balanced")) return 10;
        return 0;
    }

    private void setCircuit(int circuit) {
        if (!(machine instanceof WorkableMultiblockMachine workable)) return;
        boolean set = false;
        for (IMultiPart part : workable.getParts()) {
            if (!(part instanceof ItemBusPartMachine bus)) continue;
            boolean inputBus = false;
            for (RecipeHandlerList handlerList : bus.getRecipeHandlers()) {
                if (handlerList.getHandlerIO() == IO.IN || handlerList.getHandlerIO() == IO.BOTH) {
                    inputBus = true;
                    break;
                }
            }
            if (!inputBus) continue;
            bus.setCircuitSlotEnabled(true);
            if (!set && circuit > 0) {
                bus.getCircuitInventory().setStackInSlot(0, IntCircuitBehaviour.stack(circuit));
                set = true;
            } else {
                bus.getCircuitInventory().setStackInSlot(0, ItemStack.EMPTY);
            }
        }
    }
}
