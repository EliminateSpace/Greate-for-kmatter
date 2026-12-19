package electrolyte.greate.content.gtceu.machines.alloyfurnace;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 合金炉：单一配方类型，三种比例用程序电路区分。
 * 电路由输入数量自动决定，玩家不能通过机器模式手动选平衡配方。
 */
public class AlloyFurnaceRecipeLogic extends RecipeLogic {

    public AlloyFurnaceRecipeLogic(IRecipeLogicMachine machine) {
        super(machine);
    }

    @Override
    public Iterator<GTRecipe> searchRecipe() {
        updateCircuit();
        List<GTRecipe> recipes = new ArrayList<>();
        super.searchRecipe().forEachRemaining(recipes::add);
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

    private void updateCircuit() {
        if (!(machine instanceof WorkableMultiblockMachine workable)) return;
        long[] counts = countInputs(workable);
        int circuit = circuitFor(counts[0], counts[1]);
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
            if (!set) {
                bus.getCircuitInventory().setStackInSlot(0,
                        circuit > 0 ? IntCircuitBehaviour.stack(circuit) : ItemStack.EMPTY);
                set = true;
            } else {
                bus.getCircuitInventory().setStackInSlot(0, ItemStack.EMPTY);
            }
        }
    }

    private static long[] countInputs(WorkableMultiblockMachine machine) {
        long iron = 0;
        long coal = 0;
        long copper = 0;
        long zinc = 0;
        Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> caps = machine.getCapabilitiesFlat();
        Map<RecipeCapability<?>, List<IRecipeHandler<?>>> inputs = caps.get(IO.IN);
        if (inputs == null) return new long[]{0, 0};
        for (IRecipeHandler<?> handler : inputs.getOrDefault(ItemRecipeCapability.CAP, List.of())) {
            if (!(handler instanceof IItemHandler inventory)) continue;
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.isEmpty()) continue;
                var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
                if (key == null) continue;
                String id = key.toString();
                if ("gtceu:iron_dust".equals(id)) iron += stack.getCount();
                else if ("gtceu:coal_dust".equals(id)) coal += stack.getCount();
                else if (id.endsWith("copper_ingot") || id.endsWith("copper_dust")) copper += stack.getCount();
                else if (id.endsWith("zinc_ingot") || id.endsWith("zinc_dust")) zinc += stack.getCount();
            }
        }
        if (copper + zinc > iron + coal) return new long[]{copper, zinc};
        return new long[]{iron, coal};
    }

    private static int circuitFor(long a, long b) {
        // 严格惩罚优先：只要 A 侧 >=5 且 B 侧 >=1，就先走 5+1；
        // 然后 1+5；最后才是 4+4。这样 5+5 / 8+8 也会先被惩罚配方消耗。
        if (a >= 5 && b >= 1) return 2;
        if (b >= 5 && a >= 1) return 3;
        if (a >= 4 && b >= 4) return 1;
        return 0;
    }
}
