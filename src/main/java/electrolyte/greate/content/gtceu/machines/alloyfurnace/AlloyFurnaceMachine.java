package electrolyte.greate.content.gtceu.machines.alloyfurnace;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;

public class AlloyFurnaceMachine extends WorkableElectricMultiblockMachine {

    public AlloyFurnaceMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new AlloyFurnaceRecipeLogic(this);
    }
}
