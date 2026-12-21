package electrolyte.greate.content.gtceu.machines;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import electrolyte.greate.Greate;
import electrolyte.greate.content.gtceu.machines.alloyfurnace.AlloyFurnaceMachine;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlockEntity;
import electrolyte.greate.registry.KineticEnergyHatches;
import electrolyte.greate.registry.MultiblockStatusDetectors;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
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
                                    () -> new BlockInfo[]{BlockInfo.fromBlock(KineticEnergyHatches.LLS.get()), BlockInfo.fromBlock(KineticEnergyHatches.LS.get())})))
                    .where('#', Predicates.air())
                    .build())
            .workableCasingModel(Create.asResource("block/andesite_casing"),
                    Create.asResource("block/andesite_casing"))
            .register();

    /** 合金炉：5×5×4，黄铜机壳 + 两侧通透玻璃窗 + 2 输入 / 1 输出 / 1 动能能量仓。 */
    public static final MultiblockMachineDefinition ALLOY_FURNACE = REGISTRATE
            .multiblock("alloy_furnace", AlloyFurnaceMachine::new)
            .langValue("Alloy Furnace")
            .recipeType(GreateRecipeTypes.ALLOY_FURNACE_RECIPES)
            .appearanceBlock(AllBlocks.BRASS_CASING)
            .pattern(d -> {
                var wall = blocks(AllBlocks.BRASS_CASING.get())
                        .or(machines(GTMachines.ITEM_IMPORT_BUS[0])
                                .setMinGlobalLimited(2).setMaxGlobalLimited(2))
                        .or(machines(GTMachines.ITEM_EXPORT_BUS[0])
                                .setMinGlobalLimited(1).setMaxGlobalLimited(1))
                        // 状态检测器只能占 A 位置（外壳），最多 2 个
                        .or(blocks(MultiblockStatusDetectors.STATUS_DETECTOR.get()).setMaxGlobalLimited(2));
                return FactoryBlockPattern.start()
                        // 5×5×4：aisle 是深度，每个 aisle 内 4 个字符串是高度。
                        // 中间搅拌层并排 3 台机械搅拌器（M 在左右各加一台）；第二层 z=3 是 E（动能仓，进轴面必须朝上），第三层 z=3 的 G 在它上方；
                        // 第三层 z=0 的 G 在后墙，与外部的横向齿轮啮合作为动力入口。
                        .aisle("AAAAA", "AAAAA", "AAGAA", "AAAAA")
                        .aisle("ABBBA", "X...X", "X.G.X", "ABBBA")
                        .aisle("ABBBA", "X...X", "XMMMX", "ABBBA")
                        .aisle("ABBBA", "X.E.X", "X.G.X", "ABBBA")
                        .aisle("AAAAA", "AACAA", "AAAAA", "AAAAA")
                        .where('A', wall)
                        .where('B', blocks(AllBlocks.BRASS_CASING.get()))
                        .where('X', blocks(BuiltInRegistries.BLOCK.get(Create.asResource("framed_glass"))))
                        .where('C', controller(blocks(d.get())))
                        // 不能在这里限制 FACING=UP：GT 的结构预览会调用 resetFacing
                        // 把所有带 FACING 的方块转向相邻方块，限制朝上会让预览判定失败并崩溃。
                        // 实际发电仍要求进轴面朝上，玩家用扳手调整即可。
                        .where('E', blocks(KineticEnergyHatches.LLS.get(), KineticEnergyHatches.LS.get()))
                        .where('G', custom(state -> state.getBlockState().getBlock() instanceof CogWheelBlock cog
                                        && !cog.isLargeCog(),
                                () -> new BlockInfo[]{BlockInfo.fromBlock(AllBlocks.COGWHEEL.get())}))
                        .where('M', custom(state -> state.getBlockState().getBlock() instanceof MechanicalMixerBlock,
                                () -> new BlockInfo[]{BlockInfo.fromBlock(AllBlocks.MECHANICAL_MIXER.get())}))
                        .where('.', air())
                        .build();
            })
            .workableCasingModel(Create.asResource("block/brass_casing"),
                    Create.asResource("block/brass_casing"))
            // 成型部件统一显示为控制器机壳；GT 标准总线/仓的端口 overlay 由 GT 自己的 MachineModel 负责
            .appearanceBlock(() -> AllBlocks.BRASS_CASING.get())
            .partAppearance((controller, part, side) -> AllBlocks.BRASS_CASING.getDefaultState())
            // GT Alloy Blast Smelter 的正面 overlay，包含 idle/active/paused 和 emissive 动画
            .model(GTMachineModels.createSidedWorkableCasingMachineModel(
                    Create.asResource("block/brass_casing"),
                    GTCEu.id("block/multiblock/gcym/blast_alloy_smelter/overlay")))
            .register();
}
