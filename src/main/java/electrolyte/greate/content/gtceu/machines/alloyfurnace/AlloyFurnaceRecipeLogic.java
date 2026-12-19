package electrolyte.greate.content.gtceu.machines.alloyfurnace;

import electrolyte.greate.Greate;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import electrolyte.greate.content.gtceu.machines.statusdetector.MultiblockStatusDetectorBlockEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * 合金炉使用“编程电路编号”作为固定优先级：编号大的先试。
 * 3 = 5+1 惩罚，2 = 1+5 惩罚，1 = 4+4 平衡。
 * 机器自己写入电路，玩家手动放的电路会被覆盖。
 */
public class AlloyFurnaceRecipeLogic extends RecipeLogic {

    private static final int HIGHEST_CIRCUIT = 3;
    private static final int LOWEST_CIRCUIT = 1;
    private static final Set<String> LOGGED = new HashSet<>();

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
                    || !circuitMatches(recipe, currentCircuit)
                    // super.searchRecipe() 只按物品类型给候选，不校验数量；
                    // 必须自己 matchRecipe，否则 4+4 会先选中 5+1 的候选并把电路写成 3。
                    || !matchRecipe(recipe).isSuccess());
            if (!recipes.isEmpty()) {
                recipes.sort(Comparator.comparingInt(AlloyFurnaceRecipeLogic::priority)
                        .reversed()
                        .thenComparing(recipe -> recipe.id.toString()));
                GTRecipe chosen = recipes.get(0);
                int required = requiredCircuit(chosen);
                if (required > 0) {
                    setCircuit(required);
                    if (LOGGED.add(chosen.id + "=>" + required)) {
                        Greate.LOGGER.info("[AlloyFurnace] recipe {} -> circuit {}", chosen.id, required);
                    }
                }
                return recipes.iterator();
            }
        }
        setCircuit(0);
        return Collections.emptyIterator();
    }

    /**
     * 关键：GT 在 lastRecipe 仍然匹配时不会重新 searchRecipe，
     * 所以必须在每次 setupRecipe 时也把电路纠正到配方需要的编号。
     * 否则之前误设成 3 的电路会一直留在总线里。
     */
    @Override
    public void onRecipeFinish() {
        super.onRecipeFinish();
        if (machine instanceof WorkableMultiblockMachine workable) {
            for (IMultiPart part : workable.getParts()) {
                if (part instanceof MultiblockStatusDetectorBlockEntity.DetectorMetaMachine detector) {
                    detector.pulse();
                }
            }
        }
    }

    @Override
    public void setupRecipe(GTRecipe recipe) {
        int required = requiredCircuit(recipe);
        if (required > 0) {
            setCircuit(required);
            if (LOGGED.add(recipe.id + "=>" + required)) {
                Greate.LOGGER.info("[AlloyFurnace] setup {} -> circuit {}", recipe.id, required);
            }
        }
        super.setupRecipe(recipe);
    }

    /**
     * 直接读配方里的 IntCircuitIngredient 配置。
     * 不能只靠配方 ID：KubeJS 可能会给重复 ID 加后缀，而且 GT 的查找不一定把电路当过滤条件。
     */
    private static int requiredCircuit(GTRecipe recipe) {
        for (Content content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            Object value = content.content;
            if (value instanceof ItemStack stack) {
                if (IntCircuitBehaviour.isIntegratedCircuit(stack)) {
                    return IntCircuitBehaviour.getCircuitConfiguration(stack);
                }
                continue;
            }
            if (value instanceof Ingredient ingredient) {
                for (int i = 1; i <= 32; i++) {
                    if (ingredient.test(IntCircuitBehaviour.stack(i))) {
                        return i;
                    }
                }
            }
        }
        return circuitFromId(recipe);
    }

    private static int circuitFromId(GTRecipe recipe) {
        if (recipe.id == null) return -1;
        String path = recipe.id.getPath();
        if (path.endsWith("_excess_iron") || path.endsWith("_excess_copper")) return 3;
        if (path.endsWith("_excess_coal") || path.endsWith("_excess_zinc")) return 2;
        if (path.endsWith("_balanced")) return 1;
        return -1;
    }

    private static boolean circuitMatches(GTRecipe recipe, int circuit) {
        int required = requiredCircuit(recipe);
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
