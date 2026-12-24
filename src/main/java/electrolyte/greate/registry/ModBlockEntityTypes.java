package electrolyte.greate.registry;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorVisual;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.fluids.pump.TieredPumpBlockEntity;
import electrolyte.greate.content.fluids.pump.TieredPumpRenderer;
import electrolyte.greate.content.kinetics.base.TieredShaftRenderer;
import electrolyte.greate.content.kinetics.base.TieredSingleAxisRotatingVisual;
import electrolyte.greate.content.kinetics.base.TieredSplitShaftVisual;
import electrolyte.greate.content.kinetics.belt.TieredBeltBlockEntity;
import electrolyte.greate.content.kinetics.belt.TieredBeltRenderer;
import electrolyte.greate.content.kinetics.chainConveyor.TieredChainConveyorBlockEntity;
import electrolyte.greate.content.kinetics.chainDrive.TieredChainDriveBlockEntity;
import electrolyte.greate.content.kinetics.chainDrive.TieredChainGearshiftBlockEntity;
import electrolyte.greate.content.kinetics.chainConveyor.TieredChainConveyorRenderer;
import electrolyte.greate.content.kinetics.crusher.TieredCrushingWheelBlockEntity;
import electrolyte.greate.content.kinetics.crusher.TieredCrushingWheelControllerBlockEntity;
import electrolyte.greate.content.kinetics.fan.TieredEncasedFanBlockEntity;
import electrolyte.greate.content.kinetics.fan.TieredEncasedFanBlockRenderer;
import electrolyte.greate.content.kinetics.fan.TieredEncasedFanVisual;
import com.simibubi.create.content.kinetics.deployer.DeployerRenderer;
import com.simibubi.create.content.kinetics.deployer.DeployerVisual;
import electrolyte.greate.content.kinetics.deployer.TieredDeployerBlockEntity;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchBlockEntity;
import electrolyte.greate.content.kinetics.kinetichatch.KineticEnergyHatchVisual;
import electrolyte.greate.content.gtceu.machines.statusdetector.MultiblockStatusDetectorBlockEntity;
import electrolyte.greate.content.kinetics.sequencer.TieredSequencedGearshiftBlockEntity;
import electrolyte.greate.content.kinetics.gearbox.TieredAdvancedGearboxBlockEntity;
import electrolyte.greate.content.kinetics.gearbox.TieredAdvancedGearboxVisual;
import electrolyte.greate.content.kinetics.gearbox.TieredGearboxBlockEntity;
import electrolyte.greate.content.kinetics.gearbox.TieredGearboxVisual;
import electrolyte.greate.content.kinetics.millstone.TieredMillstoneBlockEntity;
import electrolyte.greate.content.kinetics.lathe.TieredLatheBedBlockEntity;
import electrolyte.greate.content.kinetics.lathe.TieredLatheBlockEntity;
import electrolyte.greate.content.kinetics.lathe.TieredLatheVisual;
import electrolyte.greate.content.kinetics.coiler.TieredCoilerBlockEntity;
import electrolyte.greate.content.kinetics.machine.TieredMachineShaftVisual;
import electrolyte.greate.content.kinetics.rolling.TieredRollingMillBlockEntity;
import electrolyte.greate.content.kinetics.rolling.TieredRollingMillVisual;
import electrolyte.greate.content.kinetics.millstone.TieredMillstoneRenderer;
import electrolyte.greate.content.kinetics.mixer.TieredMechanicalMixerBlockEntity;
import electrolyte.greate.content.kinetics.mixer.TieredMechanicalMixerRenderer;
import electrolyte.greate.content.kinetics.mixer.TieredMechanicalMixerVisual;
import electrolyte.greate.content.kinetics.press.TieredMechanicalPressBlockEntity;
import electrolyte.greate.content.kinetics.press.TieredMechanicalPressRenderer;
import electrolyte.greate.content.kinetics.press.TieredMechanicalPressVisual;
import electrolyte.greate.content.kinetics.saw.TieredSawBlockEntity;
import electrolyte.greate.content.kinetics.saw.TieredSawRenderer;
import electrolyte.greate.content.kinetics.saw.TieredSawVisual;
import electrolyte.greate.content.kinetics.simpleRelays.*;
import electrolyte.greate.content.kinetics.simpleRelays.encased.TieredEncasedCogRenderer;
import electrolyte.greate.content.kinetics.simpleRelays.encased.TieredEncasedCogVisual;
import electrolyte.greate.content.kinetics.steamEngine.TieredPoweredShaftBlockEntity;
import net.minecraft.world.level.block.Block;

import java.util.Collection;


public class ModBlockEntityTypes {

    public static final BlockEntityEntry<TieredBracketedKineticBlockEntity> TIERED_BRACKETED_KINETIC = GreateRegistries.REGISTRATE
            .blockEntity("tiered_bracketed_kinetic", TieredBracketedKineticBlockEntity::new)
            .renderer(() -> TieredBracketedKineticBlockEntityRenderer::new)
            .validBlocks(getBlocks(Shafts.SHAFTS.values()))
            .validBlocks(getBlocks(Cogwheels.COGWHEELS.values()))
            .validBlocks(getBlocks(Cogwheels.LARGE_COGWHEELS.values()))
            .register();
    public static final BlockEntityEntry<TieredKineticBlockEntity> TIERED_ENCASED_SHAFT = GreateRegistries.REGISTRATE
            .blockEntity("tiered_encased_shaft", TieredKineticBlockEntity::new)
            .renderer(() -> TieredShaftRenderer::new)
            .validBlocks(getBlocks(Shafts.ANDESITE_ENCASED_SHAFTS.values()))
            .validBlocks(getBlocks(Shafts.BRASS_ENCASED_SHAFTS.values()))
            .validBlocks(getBlocks(Girders.GIRDERS.values()))
            .register();

    public static final BlockEntityEntry<TieredChainConveyorBlockEntity> TIERED_CHAIN_CONVEYOR = GreateRegistries.REGISTRATE
            .blockEntity("tiered_chain_conveyor", TieredChainConveyorBlockEntity::new)
            .renderer(() -> TieredChainConveyorRenderer::new)
            .validBlocks(getBlocks(ChainConveyors.CHAIN_CONVEYORS.values()))
            .register();

    public static final BlockEntityEntry<TieredChainDriveBlockEntity> TIERED_CHAIN_DRIVE = GreateRegistries.REGISTRATE
            .blockEntity("tiered_chain_drive", TieredChainDriveBlockEntity::new)
            .renderer(() -> KineticBlockEntityRenderer::new)
            .validBlocks(getBlocks(ChainDrives.CHAIN_DRIVES.values()))
            .register();

    public static final BlockEntityEntry<TieredChainGearshiftBlockEntity> TIERED_CHAIN_GEARSHIFT = GreateRegistries.REGISTRATE
            .blockEntity("tiered_chain_gearshift", TieredChainGearshiftBlockEntity::new)
            .renderer(() -> KineticBlockEntityRenderer::new)
            .validBlocks(getBlocks(ChainDrives.CHAIN_GEARSHIFTS.values()))
            .register();

    public static final BlockEntityEntry<TieredSimpleKineticBlockEntity> TIERED_ENCASED_COGWHEEL = GreateRegistries.REGISTRATE
            .blockEntity("tiered_encased_cogwheel", TieredSimpleKineticBlockEntity::new)
            .renderer(() -> TieredEncasedCogRenderer::small)
            .validBlocks(getBlocks(Cogwheels.ANDESITE_ENCASED_COGWHEELS.values()))
            .validBlocks(getBlocks(Cogwheels.BRASS_ENCASED_COGWHEELS.values()))
            .register();

    public static final BlockEntityEntry<TieredSimpleKineticBlockEntity> TIERED_ENCASED_LARGE_COGWHEEL = GreateRegistries.REGISTRATE
            .blockEntity("tiered_encased_large_cogwheel", TieredSimpleKineticBlockEntity::new)
            .renderer(() -> TieredEncasedCogRenderer::large)
            .validBlocks(getBlocks(Cogwheels.ANDESITE_ENCASED_LARGE_COGWHEELS.values()))
            .validBlocks(getBlocks(Cogwheels.BRASS_ENCASED_LARGE_COGWHEELS.values()))
            .register();

    public static final BlockEntityEntry<TieredGearboxBlockEntity> TIERED_GEARBOX = GreateRegistries.REGISTRATE
            .blockEntity("tiered_gearbox", TieredGearboxBlockEntity::new)
            .validBlocks(getBlocks(Gearboxes.GEARBOXES.values()))
            .register();

    public static final BlockEntityEntry<TieredAdvancedGearboxBlockEntity> TIERED_SPECIAL_GEARBOX = GreateRegistries.REGISTRATE
            .blockEntity("tiered_special_gearbox", TieredAdvancedGearboxBlockEntity::new)
            .validBlocks(getBlocks(Gearboxes.PARALLEL_GEARBOXES.values()))
            .validBlocks(getBlocks(Gearboxes.SIX_WAY_GEARBOXES.values()))
            .validBlocks(getBlocks(Gearboxes.ELBOW_GEARBOXES.values()))
            .validBlocks(getBlocks(Gearboxes.INVERTED_GEARBOXES.values()))
            .register();

    public static final BlockEntityEntry<TieredSequencedGearshiftBlockEntity> TIERED_SEQUENCED_GEARSHIFT = GreateRegistries.REGISTRATE
            .blockEntity("tiered_sequenced_gearshift", TieredSequencedGearshiftBlockEntity::new)
            .validBlocks(getBlocks(SequencedGearshifts.SEQUENCERS.values()))
            .register();

    public static final BlockEntityEntry<TieredDeployerBlockEntity> TIERED_DEPLOYER = GreateRegistries.REGISTRATE
            .blockEntity("tiered_deployer", TieredDeployerBlockEntity::new)
            .renderer(() -> DeployerRenderer::new)
            .validBlocks(getBlocks(Deployers.DEPLOYERS.values()))
            .register();

    public static final BlockEntityEntry<TieredPoweredShaftBlockEntity> TIERED_POWERED_SHAFT = GreateRegistries.REGISTRATE
            .blockEntity("tiered_powered_shaft", TieredPoweredShaftBlockEntity::new)
            .renderer(() -> KineticBlockEntityRenderer::new)
            .validBlocks(getBlocks(Shafts.POWERED_SHAFTS.values()))
            .register();

    public static final BlockEntityEntry<KineticEnergyHatchBlockEntity> KINETIC_ENERGY_HATCH = GreateRegistries.REGISTRATE
            .blockEntity("kinetic_energy_hatch", KineticEnergyHatchBlockEntity::new)
            .validBlocks(KineticEnergyHatches.LLS, KineticEnergyHatches.LS)
            .register();

    public static final BlockEntityEntry<MultiblockStatusDetectorBlockEntity> STATUS_DETECTOR = GreateRegistries.REGISTRATE
            .blockEntity("multiblock_status_detector", MultiblockStatusDetectorBlockEntity::new)
            .validBlocks(MultiblockStatusDetectors.STATUS_DETECTOR)
            .register();

    public static final BlockEntityEntry<TieredMillstoneBlockEntity> TIERED_MILLSTONE = GreateRegistries.REGISTRATE
            .blockEntity("tiered_millstone", TieredMillstoneBlockEntity::new)
            .validBlocks(Millstones.MILLSTONES)
            .renderer(() -> TieredMillstoneRenderer::new)
            .register();

    public static final BlockEntityEntry<TieredLatheBlockEntity> TIERED_LATHE = GreateRegistries.REGISTRATE
            .blockEntity("tiered_lathe", TieredLatheBlockEntity::new)
            .validBlocks(Lathes.LATHES)
            .register();

    public static final BlockEntityEntry<TieredLatheBedBlockEntity> TIERED_LATHE_BED = GreateRegistries.REGISTRATE
            .blockEntity("tiered_lathe_bed", TieredLatheBedBlockEntity::new)
            .validBlocks(Lathes.LATHE_BED)
            .register();

    public static final BlockEntityEntry<TieredRollingMillBlockEntity> TIERED_ROLLING_MILL = GreateRegistries.REGISTRATE
            .blockEntity("tiered_rolling_mill", TieredRollingMillBlockEntity::new)
            .validBlocks(RollingMills.ROLLING_MILLS)
            .register();

    public static final BlockEntityEntry<TieredCoilerBlockEntity> TIERED_COILER = GreateRegistries.REGISTRATE
            .blockEntity("tiered_coiler", TieredCoilerBlockEntity::new)
            .validBlocks(Coilers.COILERS)
            .register();

    public static final BlockEntityEntry<TieredCrushingWheelBlockEntity> TIERED_CRUSHING_WHEEL = GreateRegistries.REGISTRATE
            .blockEntity("tiered_crushing_wheel", TieredCrushingWheelBlockEntity::new)
            .validBlocks(CrushingWheels.CRUSHING_WHEELS)
            .renderer(() -> KineticBlockEntityRenderer::new)
            .register();

    public static final BlockEntityEntry<TieredCrushingWheelControllerBlockEntity> TIERED_CRUSHING_WHEEL_CONTROLLER = GreateRegistries.REGISTRATE
            .blockEntity("tiered_crushing_wheel_controller", TieredCrushingWheelControllerBlockEntity::new)
            .validBlocks(CrushingWheels.CRUSHING_WHEEL_CONTROLLERS)
            .register();

    public static final BlockEntityEntry<TieredBeltBlockEntity> TIERED_BELT = GreateRegistries.REGISTRATE
            .blockEntity("tiered_belt", TieredBeltBlockEntity::new)
            .renderer(() -> TieredBeltRenderer::new)
            .validBlocks(getBlocks(Belts.BELTS.values()))
            .register();

    public static final BlockEntityEntry<TieredMechanicalPressBlockEntity> TIERED_MECHANICAL_PRESS = GreateRegistries.REGISTRATE
            .blockEntity("tiered_mechanical_press", TieredMechanicalPressBlockEntity::new)
            .validBlocks(MechanicalPresses.MECHANICAL_PRESSES)
            .renderer(() -> TieredMechanicalPressRenderer::new)
            .register();

    public static final BlockEntityEntry<TieredMechanicalMixerBlockEntity> TIERED_MECHANICAL_MIXER = GreateRegistries.REGISTRATE
            .blockEntity("tiered_mechanical_mixer", TieredMechanicalMixerBlockEntity::new)
            .validBlocks(MechanicalMixers.MECHANICAL_MIXERS)
            .renderer(() -> TieredMechanicalMixerRenderer::new)
            .register();

    public static final BlockEntityEntry<TieredPumpBlockEntity> TIERED_PUMP = GreateRegistries.REGISTRATE
            .blockEntity("tiered_mechanical_pump", TieredPumpBlockEntity::new)
            .validBlocks(Pumps.MECHANICAL_PUMPS)
            .renderer(() -> TieredPumpRenderer::new)
            .register();

    public static final BlockEntityEntry<TieredSawBlockEntity> TIERED_SAW = GreateRegistries.REGISTRATE
            .blockEntity("tiered_saw", TieredSawBlockEntity::new)
            .validBlocks(Saws.SAWS)
            .renderer(() -> TieredSawRenderer::new)
            .register();

    public static final BlockEntityEntry<TieredEncasedFanBlockEntity> TIERED_FAN = GreateRegistries.REGISTRATE
            .blockEntity("tiered_encased_fan", TieredEncasedFanBlockEntity::new)
            .validBlocks(EncasedFans.FANS)
            .renderer(() -> TieredEncasedFanBlockRenderer::new)
            .register();

    @SuppressWarnings("unchecked")
    private static <T extends Block> NonNullSupplier<T>[] getBlocks(Collection<BlockEntry<T>> values) {
        return values.stream().map(b -> (NonNullSupplier<T>) b).toArray(NonNullSupplier[]::new);
    }

    public static void register() {}

    public static void registerAllVisuals() {
        SimpleBlockEntityVisualizer.builder(TIERED_BRACKETED_KINETIC.get())
                .factory(TieredBracketedKineticBlockEntityVisual::create)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_ENCASED_SHAFT.get())
                .factory(TieredSingleAxisRotatingVisual::shaft)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_CHAIN_CONVEYOR.get())
                .factory(ChainConveyorVisual::new)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_CHAIN_DRIVE.get())
                .factory(TieredSingleAxisRotatingVisual::shaft)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_CHAIN_GEARSHIFT.get())
                .factory(TieredSingleAxisRotatingVisual::shaft)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_ENCASED_COGWHEEL.get())
                .factory(TieredEncasedCogVisual::small)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_ENCASED_LARGE_COGWHEEL.get())
                .factory(TieredEncasedCogVisual::large)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_GEARBOX.get())
                .factory(TieredGearboxVisual::new)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_SPECIAL_GEARBOX.get())
                .factory(TieredAdvancedGearboxVisual::new)
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_LATHE.get())
                .factory(TieredLatheVisual::new)
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_ROLLING_MILL.get())
                .factory(TieredRollingMillVisual::new)
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_COILER.get())
                .factory(TieredMachineShaftVisual::new)
                .apply();

        SimpleBlockEntityVisualizer.builder(KINETIC_ENERGY_HATCH.get())
                .factory(KineticEnergyHatchVisual::new)
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_DEPLOYER.get())
                .factory(DeployerVisual::new)
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_SEQUENCED_GEARSHIFT.get())
                .factory(TieredSplitShaftVisual::new)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_POWERED_SHAFT.get())
                .factory(TieredSingleAxisRotatingVisual::poweredShaft)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_MILLSTONE.get())
                .factory(TieredSingleAxisRotatingVisual::millstoneCog)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_CRUSHING_WHEEL.get())
                .factory(TieredSingleAxisRotatingVisual::crushingWheel)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_MECHANICAL_PRESS.get())
                .factory(TieredMechanicalPressVisual::new)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_MECHANICAL_MIXER.get())
                .factory(TieredMechanicalMixerVisual::new)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_PUMP.get())
                .factory(TieredSingleAxisRotatingVisual::pumpCog)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_SAW.get())
                .factory(TieredSawVisual::new)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();

        SimpleBlockEntityVisualizer.builder(TIERED_FAN.get())
                .factory(TieredEncasedFanVisual::new)
                .skipVanillaRender(p -> !p.renderNormally())
                .apply();
    }
}
