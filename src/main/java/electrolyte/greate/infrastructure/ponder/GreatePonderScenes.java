package electrolyte.greate.infrastructure.ponder;

import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import com.simibubi.create.infrastructure.ponder.scenes.*;
import com.simibubi.create.infrastructure.ponder.scenes.fluid.PumpScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.FrogAndConveyorScenes;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import electrolyte.greate.infrastructure.ponder.scenes.TieredFanScenes;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static electrolyte.greate.registry.Belts.BELT_CONNECTORS;
import static electrolyte.greate.registry.ChainConveyors.CHAIN_CONVEYORS;
import static electrolyte.greate.registry.Cogwheels.COGWHEELS;
import static electrolyte.greate.registry.Cogwheels.LARGE_COGWHEELS;
import static electrolyte.greate.registry.CrushingWheels.CRUSHING_WHEELS;
import static electrolyte.greate.registry.EncasedFans.FANS;
import static electrolyte.greate.registry.Gearboxes.GEARBOXES;
import static electrolyte.greate.registry.Gearboxes.VERTICAL_GEARBOXES;
import static electrolyte.greate.registry.MechanicalMixers.MECHANICAL_MIXERS;
import static electrolyte.greate.registry.MechanicalPresses.MECHANICAL_PRESSES;
import static electrolyte.greate.registry.Millstones.MILLSTONES;
import static electrolyte.greate.registry.Pumps.MECHANICAL_PUMPS;
import static electrolyte.greate.registry.Saws.SAWS;
import static electrolyte.greate.registry.Shafts.SHAFTS;

public class GreatePonderScenes {

    /** 包里跳过铑钯、纳夸达、鐽，不把它们注册进 Ponder，避免标签页被未使用档位撑宽。 */
    private static final Set<String> SKIPPED_TIERS = Set.of(
            "rhodium_plated_palladium",
            "naquadah_alloy",
            "darmstadtium"
    );

    private static boolean isUsed(ItemProviderEntry<?> entry) {
        String path = entry.getId().getPath();
        return SKIPPED_TIERS.stream().noneMatch(path::contains);
    }

    private static <T extends ItemProviderEntry<?>> List<T> used(Collection<T> entries) {
        return entries.stream().filter(GreatePonderScenes::isUsed).toList();
    }

    private static <T extends ItemProviderEntry<?>> List<T> used(T[] entries) {
        return Arrays.stream(entries).filter(GreatePonderScenes::isUsed).toList();
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);
        HELPER.forComponents(used(SHAFTS.values())).addStoryBoard(Create.asResource("shaft/relay"), KineticsScenes::shaftAsRelay, AllCreatePonderTags.KINETIC_RELAYS);
        HELPER.forComponents(used(SHAFTS.values())).addStoryBoard(Create.asResource("shaft/encasing"), KineticsScenes::shaftsCanBeEncased);
        HELPER.forComponents(used(CHAIN_CONVEYORS.values())).addStoryBoard(Create.asResource("high_logistics/chain_conveyor"), FrogAndConveyorScenes::conveyor);
        HELPER.forComponents(used(COGWHEELS.values()))
                .addStoryBoard(Create.asResource("cog/small"), KineticsScenes::cogAsRelay, AllCreatePonderTags.KINETIC_RELAYS)
                .addStoryBoard(Create.asResource("cog/speedup"), KineticsScenes::cogsSpeedUp)
                .addStoryBoard(Create.asResource("cog/encasing"), KineticsScenes::cogwheelsCanBeEncased);
        HELPER.forComponents(used(LARGE_COGWHEELS.values()))
                .addStoryBoard(Create.asResource("cog/speedup"), KineticsScenes::cogsSpeedUp)
                .addStoryBoard(Create.asResource("cog/large"), KineticsScenes::largeCogAsRelay, AllCreatePonderTags.KINETIC_RELAYS)
                .addStoryBoard(Create.asResource("cog/encasing"), KineticsScenes::cogwheelsCanBeEncased);
        HELPER.forComponents(used(BELT_CONNECTORS.values()))
                .addStoryBoard(Create.asResource("belt/connect"), BeltScenes::beltConnector, AllCreatePonderTags.KINETIC_RELAYS)
                .addStoryBoard(Create.asResource("belt/directions"), BeltScenes::directions)
                .addStoryBoard(Create.asResource("belt/transport"), BeltScenes::transport, AllCreatePonderTags.LOGISTICS)
                .addStoryBoard(Create.asResource("belt/encasing"), BeltScenes::beltsCanBeEncased);
        HELPER.forComponents(used(GEARBOXES.values())).addStoryBoard(Create.asResource("gearbox"), KineticsScenes::gearbox, AllCreatePonderTags.KINETIC_RELAYS);
        HELPER.forComponents(used(VERTICAL_GEARBOXES.values())).addStoryBoard(Create.asResource("gearbox"), KineticsScenes::gearbox, AllCreatePonderTags.KINETIC_RELAYS);
        HELPER.forComponents(used(FANS))
                .addStoryBoard(Create.asResource("fan/direction"), FanScenes::direction, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard(Create.asResource("fan/processing"), TieredFanScenes::processing); //TODO: fix
        HELPER.forComponents(used(MILLSTONES)).addStoryBoard(Create.asResource("millstone"), ProcessingScenes::millstone);
        HELPER.forComponents(used(CRUSHING_WHEELS)).addStoryBoard(Create.asResource("crushing_wheel"), ProcessingScenes::crushingWheels);
        HELPER.forComponents(used(MECHANICAL_MIXERS)).addStoryBoard(Create.asResource("mechanical_mixer/mixing"), ProcessingScenes::mixing);
        HELPER.forComponents(used(MECHANICAL_PRESSES)).addStoryBoard(Create.asResource("mechanical_press/compacting"), ProcessingScenes::compacting);
        HELPER.forComponents(used(SAWS))
                .addStoryBoard(Create.asResource("mechanical_saw/processing"), MechanicalSawScenes::processing, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard(Create.asResource("mechanical_saw/breaker"), MechanicalSawScenes::treeCutting)
                .addStoryBoard(Create.asResource("mechanical_saw/contraption"), MechanicalSawScenes::contraption, AllCreatePonderTags.CONTRAPTION_ACTOR);
        HELPER.forComponents(used(MECHANICAL_PUMPS))
                .addStoryBoard(Create.asResource("mechanical_pump/flow"), PumpScenes::flow, AllCreatePonderTags.FLUIDS, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard(Create.asResource("mechanical_pump/speed"), PumpScenes::speed);
    }
}
