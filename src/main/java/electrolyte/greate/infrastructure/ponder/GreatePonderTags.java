package electrolyte.greate.infrastructure.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static com.simibubi.create.infrastructure.ponder.AllCreatePonderTags.*;
import static electrolyte.greate.GreateValues.TM;
import static electrolyte.greate.registry.Belts.BELT_CONNECTORS;
import static electrolyte.greate.registry.ChainConveyors.CHAIN_CONVEYORS;
import static electrolyte.greate.registry.Cogwheels.COGWHEELS;
import static electrolyte.greate.registry.Cogwheels.LARGE_COGWHEELS;
import static electrolyte.greate.registry.EncasedFans.FANS;
import static electrolyte.greate.registry.Gearboxes.GEARBOXES;
import static electrolyte.greate.registry.Pumps.MECHANICAL_PUMPS;
import static electrolyte.greate.registry.Saws.SAWS;
import static electrolyte.greate.registry.Shafts.SHAFTS;

public class GreatePonderTags {

    /** 包里跳过铑钯、纳夸达、鐽，避免“动力设备”标签被未使用档位撑宽。 */
    private static final Set<String> SKIPPED_TIERS = Set.of(
            "rhodium_plated_palladium",
            "naquadah_alloy",
            "darmstadtium"
    );

    private static boolean isUsed(ItemProviderEntry<?> entry) {
        return SKIPPED_TIERS.stream().noneMatch(entry.getId().getPath()::contains);
    }

    private static <T extends ItemProviderEntry<?>> List<T> used(Collection<T> entries) {
        return entries.stream().filter(GreatePonderTags::isUsed).toList();
    }

    private static <T extends ItemProviderEntry<?>> List<T> used(T[] entries) {
        return Arrays.stream(entries).filter(GreatePonderTags::isUsed).toList();
    }

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        for (int i = 0; i < TM.length; i++) {
            if (SKIPPED_TIERS.contains(TM[i].getName())) continue;
            helper.addToTag(KINETIC_APPLIANCES)
                    .add(FANS[i].getId())
                    .add(MECHANICAL_PUMPS[i].getId());

            helper.addToTag(CONTRAPTION_ACTOR)
                    .add(SAWS[i].getId());

            helper.addToTag(FLUIDS)
                    .add(MECHANICAL_PUMPS[i].getId());
        }

        used(SHAFTS.values()).forEach(shaft -> helper.addToTag(KINETIC_RELAYS).add(shaft.getId()));
        used(CHAIN_CONVEYORS.values()).forEach(conveyor -> helper.addToTag(KINETIC_RELAYS).add(conveyor.getId()));
        used(COGWHEELS.values()).forEach(cogwheel -> helper.addToTag(KINETIC_RELAYS).add(cogwheel.getId()));
        used(LARGE_COGWHEELS.values()).forEach(largeCogwheel -> helper.addToTag(KINETIC_RELAYS).add(largeCogwheel.getId()));
        used(GEARBOXES.values()).forEach(gearbox -> helper.addToTag(KINETIC_RELAYS).add(gearbox.getId()));

        used(BELT_CONNECTORS.values()).forEach(connector -> {
            helper.addToTag(KINETIC_RELAYS).add(connector.getId());
            helper.addToTag(LOGISTICS).add(connector.getId());
        });
    }
}
