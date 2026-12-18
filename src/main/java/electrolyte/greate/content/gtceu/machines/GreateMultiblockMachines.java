package electrolyte.greate.content.gtceu.machines;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlockEntity;
import electrolyte.greate.registry.KineticEnergyHatches;
import net.minecraft.network.chat.Component;

import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.gregtechceu.gtceu.common.data.GCYMBlocks.CASING_WATERTIGHT;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static electrolyte.greate.GreateRegistries.REGISTRATE;
import static electrolyte.greate.content.gtceu.machines.GreateRecipeTypes.WIRE_COATING_RECIPES;

public class GreateMultiblockMachines {

    public static void register() {}

    public static final MultiblockMachineDefinition WIRE_COATING_FACTORY = REGISTRATE
            .multiblock("wire_coating_factory", CoilWorkableElectricMultiblockMachine::new)
            .langValue("Wire Coating Factory")
            .tooltips(Component.translatable("gtceu.multiblock.parallelizable.tooltip"))
            .tooltips(Component.translatable("gtceu.machine.available_recipe_map_1.tooltip",
                    Component.translatable("gtceu.wire_coating")))
            .rotationState(RotationState.ALL)
            .recipeType(WIRE_COATING_RECIPES)
            .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH,
                    GTRecipeModifiers.ELECTRIC_OVERCLOCK.apply(OverclockingLogic.NON_PERFECT_OVERCLOCK_SUBTICK))
            .appearanceBlock(CASING_WATERTIGHT)
            .pattern(d -> FactoryBlockPattern.start()
                    .aisle("XXXXX", "XXGXX", "XXGXX", "XXGXX", "XXXXX")
                    .aisle("XXXXX", "XA#AX", "XA#AX", "XA#AX", "XXXXX")
                    .aisle("XXXXX", "G#D#G", "G###G", "G#P#G", "XXXXX")
                    .aisle("XXXXX", "XA#AX", "XA#AX", "XA#AX", "XXXXX")
                    .aisle("XXSXX", "XXGXX", "XXGXX", "XXGXX", "XXXXX")
                    .where('S', controller(blocks(d.get())))
                    .where('X', blocks(CASING_WATERTIGHT.get()).setMinGlobalLimited(70)
                            .or(autoAbilities(d.getRecipeTypes()))
                            .or(autoAbilities(true, false, true)))
                    .where('C', blocks(CASING_TITANIUM_GEARBOX.get()))
                    .where('G', blocks(CASING_TEMPERED_GLASS.get()))
                    .where('A', blocks(CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                    .where('#', Predicates.air())
                    .where('D', blocks(AllBlocks.DEPOT.get()))
                    .where('P', blocks(AllBlocks.SPOUT.get()))
                    .build())
            //TODO: fix model
            .workableCasingModel(GTCEu.id("block/casings/gcym/watertight_casing"),
                    GTCEu.id("block/multiblock/gcym/large_wiremill"))
            .register();

    /** 原型验证用：3×3×3 多方块，任意外壳位置可放动能能量仓/输入输出仓。 */
    public static final MultiblockMachineDefinition KINETIC_TEST = REGISTRATE
            .multiblock("kinetic_test", WorkableElectricMultiblockMachine::new)
            .langValue("Kinetic Test Multiblock")
            .recipeType(GTRecipeTypes.MACERATOR_RECIPES)
            .appearanceBlock(AllBlocks.ANDESITE_CASING)
            .pattern(d -> FactoryBlockPattern.start()
                    .aisle("XXX", "XXX", "XXX")
                    .aisle("XSX", "X#X", "XXX")
                    .aisle("XXX", "XXX", "XXX")
                    .where('S', controller(blocks(d.get())))
                    .where('X', blocks(AllBlocks.ANDESITE_CASING.get())
                            .or(autoAbilities(d.getRecipeTypes()))
                            .or(custom(state -> state.getTileEntity() instanceof KineticEnergyHatchBlockEntity,
                                    () -> new BlockInfo[]{BlockInfo.fromBlock(KineticEnergyHatches.LV.get())})))
                    .where('#', Predicates.air())
                    .build())
            .workableCasingModel(Create.asResource("block/andesite_casing"),
                    Create.asResource("block/andesite_casing"))
            .register();
}
