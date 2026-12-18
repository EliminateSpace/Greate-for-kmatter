package electrolyte.greate.content.kinetics.sequencer.client;

import electrolyte.greate.content.kinetics.sequencer.TieredSequencedGearshiftBlockEntity;
import net.minecraft.client.Minecraft;

public final class TieredSequencerClient {
    private TieredSequencerClient() {
    }

    public static void open(TieredSequencedGearshiftBlockEntity be) {
        Minecraft.getInstance().setScreen(new TieredSequencerScreen(be));
    }
}
