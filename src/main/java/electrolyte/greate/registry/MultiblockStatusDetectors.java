package electrolyte.greate.registry;

import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.foundation.data.CreateRegistrate;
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
            .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(AllSpriteShifts.BRASS_CASING)))
            .onRegister(CreateRegistrate.casingConnectivity((block, c) -> c.makeCasing(block, AllSpriteShifts.BRASS_CASING)))
            .blockstate(NonNullBiConsumer.noop())
            .item()
            .model(NonNullBiConsumer.noop()).build()
            .register();

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
    }
}
