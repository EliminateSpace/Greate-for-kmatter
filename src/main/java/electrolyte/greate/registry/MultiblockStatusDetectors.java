package electrolyte.greate.registry;

import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.gtceu.machines.statusdetector.MultiblockStatusDetectorBlock;
import net.minecraft.world.level.material.MapColor;

public class MultiblockStatusDetectors {

    public static final BlockEntry<MultiblockStatusDetectorBlock> STATUS_DETECTOR = GreateRegistries.REGISTRATE
            .block("multiblock_status_detector", MultiblockStatusDetectorBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.METAL))
            .transform(TagGen.axeOrPickaxe())
            .blockstate(NonNullBiConsumer.noop())
            .item()
            .model(NonNullBiConsumer.noop()).build()
            .register();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
    }
}
