package electrolyte.greate.content.kinetics.sequencer.client;

import electrolyte.greate.content.kinetics.sequencer.TieredSequencedGearshiftBlockEntity;
import net.minecraft.client.Minecraft;

public final class TieredSequencerClient {
    private TieredSequencerClient() {
    }

    public static void open(TieredSequencedGearshiftBlockEntity be) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> minecraft.setScreen(new TieredSequencerScreen(be)));
    }
}
