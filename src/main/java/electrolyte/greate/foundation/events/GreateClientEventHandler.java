package electrolyte.greate.foundation.events;

import com.gregtechceu.gtceu.client.model.IBlockEntityRendererBakedModel;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.CreateClient;
import electrolyte.greate.Greate;
import electrolyte.greate.content.kinetics.belt.item.TieredBeltConnectorHandler;
import electrolyte.greate.content.kinetics.chainConveyor.TieredChainConveyorConnectionHandler;
import electrolyte.greate.content.kinetics.fan.TieredAirCurrent;
import electrolyte.greate.content.kinetics.waterWheel.WaterWheelBreaker;
import electrolyte.greate.foundation.client.models.*;
import electrolyte.greate.foundation.data.GreateTagGen;
import electrolyte.greate.infrastructure.ponder.GreatePonderPlugin;
import electrolyte.greate.registry.GreatePartialModels;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.model.ModelSwapper;
import electrolyte.greate.registry.Casings;
import electrolyte.greate.registry.KineticEnergyHatches;
import electrolyte.greate.content.kinetics.kinetichatch.HatchCasing;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlock;
import electrolyte.greate.registry.MultiblockStatusDetectors;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = Greate.MOD_ID, value = Dist.CLIENT, bus = Bus.FORGE)
class GreateForgeClientEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent event) {
        if(!isGameActive()) return;
        if(event.phase == Phase.START) {
            TieredAirCurrent.tickClientPlayerSounds();
            return;
        }
        TieredBeltConnectorHandler.tick();
        TieredChainConveyorConnectionHandler.clientTick();
    }

    protected static boolean isGameActive() {
        return !(Minecraft.getInstance().level == null || Minecraft.getInstance().player == null);
    }

    @SubscribeEvent
    public static void onTooltipEvent(ItemTooltipEvent event) {
        if(event.getItemStack().is(GreateTagGen.MECHANICAL_SAWS)) {
            event.getToolTip().add(Component.translatable("greate.tooltip.saw.recipe_type_toggle").withStyle(ChatFormatting.GRAY));
        } else if(event.getItemStack().is(AllBlocks.WATER_WHEEL.asItem()) && WaterWheelBreaker.getMaxWaterWheelLimit() != Integer.MAX_VALUE) {
            event.getToolTip().add(Component.translatable("greate.tooltip.item.water_wheel_count", WaterWheelBreaker.getMaxWaterWheelLimit()).withStyle(ChatFormatting.GRAY));
        } else if(event.getItemStack().is(AllBlocks.LARGE_WATER_WHEEL.asItem()) && WaterWheelBreaker.getMaxLargeWaterWheelLimit() != Integer.MAX_VALUE) {
            event.getToolTip().add(Component.translatable("greate.tooltip.item.large_water_wheel_count", WaterWheelBreaker.getMaxLargeWaterWheelLimit()).withStyle(ChatFormatting.GRAY));
        }
    }
}
@EventBusSubscriber(modid = Greate.MOD_ID, value = Dist.CLIENT, bus = Bus.MOD)
class GreateModClientEvents {
    @SubscribeEvent
    public static void onModelRegister(ModelEvent.RegisterAdditional event) {
        BeltModel.MODEL_LOCATIONS.forEach(event::register);
        ShaftModel.MODEL_LOCATIONS.forEach(event::register);
        ChainConveyorModel.MODEL_LOCATIONS.forEach(event::register);
        CogwheelModel.MODEL_LOCATIONS.forEach(event::register);
        GearboxModel.MODEL_LOCATIONS.forEach(event::register);
        java.util.Set<String> hatchShaftFolders = new java.util.HashSet<>();
        for (HatchCasing casing : HatchCasing.values()) {
            String folder = casing.shaftTextureFolder();
            if (hatchShaftFolders.add(folder)) {
                event.register(Greate.id("block/" + folder + "/hatch_shaft_stub"));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        wrapCasingModels(event.getModels());
        wrapPartModels(event.getModels());
        wrapKineticHatchModels(event.getModels());
    }

    @SubscribeEvent
    public static void onBakingCompleted(ModelEvent.BakingCompleted event) {
        // 兜底：如果其它模型事件在 ModifyBakingResult 之后又覆盖了模型，这里再包一次
        wrapCasingModels(event.getModels());
        wrapPartModels(event.getModels());
        wrapKineticHatchModels(event.getModels());
    }

    private static void wrapCasingModels(java.util.Map<ResourceLocation, BakedModel> models) {
        Casings.CASINGS.forEach((material, entry) -> {
            CTSpriteShiftEntry shift = Casings.CASING_SHIFTS.get(material);
            if (shift == null) return;
            Block block = entry.get();
            EncasedCTBehaviour behaviour = new EncasedCTBehaviour(shift);
            for (ModelResourceLocation location : ModelSwapper.getAllBlockStateModelLocations(block)) {
                BakedModel original = models.get(location);
                if (original == null || original instanceof CTModel || original instanceof PartMachineBakedModel) continue;
                try {
                    if (original instanceof IBlockEntityRendererBakedModel<?>) {
                        models.put(location, new PartMachineBakedModel(original));
                    } else {
                        models.put(location, new CTModel(original, behaviour));
                    }
                } catch (UnsupportedOperationException ignored) {
                }
            }
        });
    }

    private static void addPartBlocks(java.util.Set<Block> parts, com.gregtechceu.gtceu.api.machine.MachineDefinition[] definitions) {
        if (definitions == null) return;
        for (com.gregtechceu.gtceu.api.machine.MachineDefinition definition : definitions) {
            addPartBlock(parts, definition);
        }
    }

    private static void addPartBlock(java.util.Set<Block> parts, com.gregtechceu.gtceu.api.machine.MachineDefinition definition) {
        if (definition != null) {
            Block block = definition.getBlock();
            if (block != null) parts.add(block);
        }
    }

    /** GT 标准多方块部件（各级物品/流体总线与仓等）：成型后统一切成控制器机壳并做 CTM 融合。 */
    private static java.util.Set<Block> gtPartBlocks() {
        java.util.Set<Block> parts = new java.util.LinkedHashSet<>();
        addPartBlocks(parts, GTMachines.ITEM_IMPORT_BUS);
        addPartBlocks(parts, GTMachines.ITEM_EXPORT_BUS);
        addPartBlocks(parts, GTMachines.FLUID_IMPORT_HATCH);
        addPartBlocks(parts, GTMachines.FLUID_IMPORT_HATCH_4X);
        addPartBlocks(parts, GTMachines.FLUID_IMPORT_HATCH_9X);
        addPartBlocks(parts, GTMachines.FLUID_EXPORT_HATCH);
        addPartBlocks(parts, GTMachines.FLUID_EXPORT_HATCH_4X);
        addPartBlocks(parts, GTMachines.FLUID_EXPORT_HATCH_9X);
        addPartBlocks(parts, GTMachines.ENERGY_INPUT_HATCH);
        addPartBlocks(parts, GTMachines.ENERGY_OUTPUT_HATCH);
        addPartBlocks(parts, GTMachines.ENERGY_INPUT_HATCH_4A);
        addPartBlocks(parts, GTMachines.ENERGY_OUTPUT_HATCH_4A);
        addPartBlocks(parts, GTMachines.ENERGY_INPUT_HATCH_16A);
        addPartBlocks(parts, GTMachines.ENERGY_OUTPUT_HATCH_16A);
        addPartBlocks(parts, GTMachines.SUBSTATION_ENERGY_INPUT_HATCH);
        addPartBlocks(parts, GTMachines.SUBSTATION_ENERGY_OUTPUT_HATCH);
        addPartBlocks(parts, GTMachines.ITEM_PASSTHROUGH_HATCH);
        addPartBlocks(parts, GTMachines.FLUID_PASSTHROUGH_HATCH);
        addPartBlocks(parts, GTMachines.DUAL_IMPORT_HATCH);
        addPartBlocks(parts, GTMachines.DUAL_EXPORT_HATCH);
        addPartBlocks(parts, GTMachines.DIODE);
        addPartBlocks(parts, GTMachines.ROTOR_HOLDER);
        addPartBlocks(parts, GTMachines.LASER_INPUT_HATCH_256);
        addPartBlocks(parts, GTMachines.LASER_OUTPUT_HATCH_256);
        addPartBlocks(parts, GTMachines.LASER_INPUT_HATCH_1024);
        addPartBlocks(parts, GTMachines.LASER_OUTPUT_HATCH_1024);
        addPartBlocks(parts, GTMachines.LASER_INPUT_HATCH_4096);
        addPartBlocks(parts, GTMachines.LASER_OUTPUT_HATCH_4096);
        addPartBlocks(parts, GTMachines.MUFFLER_HATCH);
        addPartBlock(parts, GTMachines.STEAM_IMPORT_BUS);
        addPartBlock(parts, GTMachines.STEAM_EXPORT_BUS);
        addPartBlock(parts, GTMachines.STEAM_HATCH);
        addPartBlock(parts, GTMachines.COKE_OVEN_HATCH);
        addPartBlock(parts, GTMachines.PUMP_HATCH);
        addPartBlock(parts, GTMachines.MAINTENANCE_HATCH);
        addPartBlock(parts, GTMachines.CONFIGURABLE_MAINTENANCE_HATCH);
        addPartBlock(parts, GTMachines.CLEANING_MAINTENANCE_HATCH);
        addPartBlock(parts, GTMachines.AUTO_MAINTENANCE_HATCH);
        addPartBlock(parts, GTMachines.RESERVOIR_HATCH);
        return parts;
    }

    private static void wrapPartModels(java.util.Map<ResourceLocation, BakedModel> models) {
        // ULV/所有等级的 GT 物品总线、流体仓、能源仓等标准部件：动态按控制器外观做机壳 CTM
        for (Block block : gtPartBlocks()) {
            for (ModelResourceLocation location : ModelSwapper.getAllBlockStateModelLocations(block)) {
                BakedModel original = models.get(location);
                if (original == null || original instanceof CTModel || original instanceof PartMachineBakedModel) continue;
                try {
                    models.put(location, new PartMachineBakedModel(original));
                } catch (UnsupportedOperationException ignored) {
                }
            }
        }
        // 状态检测器是 Greate 自己的黄铜机壳部件，保持固定黄铜融合
        Block detector = MultiblockStatusDetectors.STATUS_DETECTOR.get();
        PartCasingCTBehaviour behaviour = new PartCasingCTBehaviour(AllSpriteShifts.BRASS_CASING, AllBlocks.BRASS_CASING.get());
        for (ModelResourceLocation location : ModelSwapper.getAllBlockStateModelLocations(detector)) {
            BakedModel original = models.get(location);
            if (original == null || original instanceof CTModel || original instanceof PartMachineBakedModel) continue;
            try {
                models.put(location, new CTModel(original, behaviour));
            } catch (UnsupportedOperationException ignored) {
            }
        }
    }

    /** 动能能量仓模型按状态选择机壳 CT 行为：未成型不融合；成型后按控制器外观机壳融合。 */
    private static void wrapKineticHatchModels(java.util.Map<ResourceLocation, BakedModel> models) {
        for (Block block : java.util.List.of(KineticEnergyHatches.LLS.get(), KineticEnergyHatches.LS.get())) {
            ResourceLocation blockId = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(block);
            if (blockId == null) continue;
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                HatchCasing casing = state.getValue(KineticEnergyHatchBlock.APPEARANCE);
                ModelResourceLocation location = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(blockId, state);
                BakedModel original = models.get(location);
                if (original == null || original instanceof CTModel) continue;
                try {
                    PartCasingCTBehaviour behaviour = new PartCasingCTBehaviour(casing.shift(), casing.block());
                    models.put(location, new CTModel(original, behaviour));
                } catch (UnsupportedOperationException ignored) {
                }
            }
        }
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        // Greate 分级机壳注册到 Create 机壳连接表，齿轮箱的完整面才能和对应机壳融合
        Casings.CASINGS.forEach((material, entry) ->
                CreateClient.CASING_CONNECTIVITY.makeCasing(entry.get(), Casings.shiftFor(material)));
        // 让普通黄铜机壳的 CTM 把这两个部件当成机壳，墙面不会在它们周围画边框
        CreateClient.CASING_CONNECTIVITY.makeCasing(MultiblockStatusDetectors.STATUS_DETECTOR.get(), AllSpriteShifts.BRASS_CASING);
        CreateClient.CASING_CONNECTIVITY.makeCasing(
                electrolyte.greate.content.gtceu.machines.GreateMultiblockMachines.ALLOY_FURNACE.getBlock(),
                AllSpriteShifts.BRASS_CASING);
        GreatePartialModels.register();
        PonderIndex.addPlugin(new GreatePonderPlugin());
        ModBlockEntityTypes.registerAllVisuals();
    }
}
