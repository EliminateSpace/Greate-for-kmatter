package electrolyte.greate.content.kinetics.sequencer.client;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.kinetics.transmission.sequencer.ConfigureSequencedGearshiftPacket;
import com.simibubi.create.content.kinetics.transmission.sequencer.Instruction;
import com.simibubi.create.content.kinetics.transmission.sequencer.InstructionSpeedModifiers;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import electrolyte.greate.content.kinetics.sequencer.TieredSequencedGearshiftBlockEntity;
import electrolyte.greate.mixin.MixinInstructionAccessor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Tooltip;

import java.util.Locale;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class TieredSequencerScreen extends Screen {

    private static final int VISIBLE_ROWS = 5;
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 220;
    private static final int ROW_HEIGHT = 24;

    private final TieredSequencedGearshiftBlockEntity be;
    private final List<Instruction> instructions;
    private int scroll;
    private int panelLeft;
    private int panelTop;

    public TieredSequencerScreen(TieredSequencedGearshiftBlockEntity be) {
        super(Component.translatable("create.gui.sequenced_gearshift.title"));
        this.be = be;
        this.instructions = new ArrayList<>(be.getInstructions());
    }

    @Override
    protected void init() {
        super.init();
        panelLeft = (width - PANEL_WIDTH) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;
        rebuildRows();
    }

    private void rebuildRows() {
        clearWidgets();
        int max = be.getMaxInstructions();
        int rowY = panelTop + 30;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int index = scroll + row;
            if (index >= max) break;
            if (index >= instructions.size()) {
                addRenderableWidget(Button.builder(Component.literal("+"), b -> addInstruction())
                        .bounds(panelLeft + 16, rowY + row * ROW_HEIGHT, 20, 18).build());
                continue;
            }
            Instruction instruction = instructions.get(index);
            SequencerInstructions type = typeOf(instruction);
            InstructionSpeedModifiers speed = speedOf(instruction);
            int value = valueOf(instruction);
            int y = rowY + row * ROW_HEIGHT;

            addRenderableWidget(Button.builder(typeName(type), b -> {
                SequencerInstructions[] values = SequencerInstructions.values();
                SequencerInstructions next = values[(type.ordinal() + 1) % values.length];
                setInstruction(index, next, speed, value);
            }).tooltip(Tooltip.create(typeDescription(type))).bounds(panelLeft + 16, y, 96, 18).build());

            addRenderableWidget(Button.builder(speedName(speed), b -> {
                InstructionSpeedModifiers[] values = InstructionSpeedModifiers.values();
                InstructionSpeedModifiers next = values[(speed.ordinal() + 1) % values.length];
                setInstruction(index, type, next, value);
            }).tooltip(Tooltip.create(speedDescription(speed))).bounds(panelLeft + 116, y, 76, 18).build());

            addRenderableWidget(Button.builder(Component.literal("-"), b -> setInstruction(index, type, speed, Math.max(0, value - step())))
                    .bounds(panelLeft + 196, y, 20, 18).build());
            addRenderableWidget(Button.builder(Component.literal("+"), b -> setInstruction(index, type, speed, value + step()))
                    .bounds(panelLeft + 268, y, 20, 18).build());

            addRenderableWidget(Button.builder(Component.literal("x"), b -> {
                if (instructions.size() > 1) {
                    instructions.remove(index);
                    clampScroll();
                    rebuildRows();
                }
            }).bounds(panelLeft + 292, y, 20, 18).build());
        }

        int bottom = panelTop + PANEL_HEIGHT - 26;
        addRenderableWidget(Button.builder(Component.literal("↑"), b -> {
            if (scroll > 0) {
                scroll--;
                rebuildRows();
            }
        }).bounds(panelLeft + 16, bottom, 24, 18).build());
        addRenderableWidget(Button.builder(Component.literal("↓"), b -> {
            if (scroll + VISIBLE_ROWS < Math.min(be.getMaxInstructions(), instructions.size())) {
                scroll++;
                rebuildRows();
            }
        }).bounds(panelLeft + 44, bottom, 24, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.greate.sequencer.add_step"), b -> addInstruction())
                .bounds(panelLeft + 76, bottom, 70, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.greate.sequencer.done"), b -> {
            send();
            onClose();
        }).bounds(panelLeft + 220, bottom, 60, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.greate.sequencer.cancel"), b -> onClose())
                .bounds(panelLeft + 286, bottom, 60, 18).build());
    }

    private int step() {
        return hasShiftDown() ? 10 : 1;
    }

    private void addInstruction() {
        if (instructions.size() < be.getMaxInstructions()) {
            instructions.add(new Instruction(SequencerInstructions.DELAY, InstructionSpeedModifiers.FORWARD, 20));
            clampScroll();
            rebuildRows();
        }
    }

    private void setInstruction(int index, SequencerInstructions type, InstructionSpeedModifiers speed, int value) {
        instructions.set(index, new Instruction(type, speed, value));
        rebuildRows();
    }

    private void clampScroll() {
        int maxScroll = Math.max(0, Math.min(be.getMaxInstructions(), instructions.size()) - VISIBLE_ROWS);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
    }

    private void send() {
        AllPackets.getChannel().sendToServer(new ConfigureSequencedGearshiftPacket(
                be.getBlockPos(), Instruction.serializeAll(new Vector<>(instructions))));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int maxScroll = Math.max(0, Math.min(be.getMaxInstructions(), instructions.size()) - VISIBLE_ROWS);
        int next = Math.max(0, Math.min(maxScroll, scroll + (delta < 0 ? 1 : -1)));
        if (next != scroll) {
            scroll = next;
            rebuildRows();
        }
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft != null) {
            renderBackground(graphics);
        }
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xE0202020);
        graphics.drawString(font, title, panelLeft + 16, panelTop + 10, 0xFFFFFF);
        String info = Component.translatable("gui.greate.sequencer.info",
                scroll + 1, Math.min(scroll + VISIBLE_ROWS, instructions.size()),
                instructions.size(), be.getMaxInstructions()).getString();
        graphics.drawString(font, info, panelLeft + 210, panelTop + 10, 0xA0A0A0);

        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int index = scroll + row;
            if (index >= instructions.size()) break;
            Instruction instruction = instructions.get(index);
            int y = panelTop + 30 + row * ROW_HEIGHT;
            graphics.drawString(font, (index + 1) + ".", panelLeft + 2, y + 5, 0xA0A0A0);
            graphics.drawString(font, Component.translatable("gui.greate.sequencer.value").getString() + " " + valueOf(instruction), panelLeft + 222, y + 5, 0xFFFFFF);
        }

        
        graphics.drawString(font, Component.translatable("gui.greate.sequencer.hint").getString(), panelLeft + 16, panelTop + PANEL_HEIGHT - 40, 0x808080);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private static Component typeName(SequencerInstructions type) {
        return Component.translatable("create.gui.sequenced_gearshift.instruction." + type.name().toLowerCase(Locale.ROOT));
    }

    private static Component typeDescription(SequencerInstructions type) {
        return Component.translatable("create.gui.sequenced_gearshift.instruction." + type.name().toLowerCase(Locale.ROOT) + ".descriptive");
    }

    private static Component speedName(InstructionSpeedModifiers speed) {
        return Component.translatable("create.gui.sequenced_gearshift.speed." + speed.name().toLowerCase(Locale.ROOT));
    }

    private static Component speedDescription(InstructionSpeedModifiers speed) {
        return Component.translatable("create.gui.sequenced_gearshift.speed." + speed.name().toLowerCase(Locale.ROOT));
    }

    private static SequencerInstructions typeOf(Instruction instruction) {
        return ((MixinInstructionAccessor) instruction).km$getInstructionType();
    }

    private static InstructionSpeedModifiers speedOf(Instruction instruction) {
        return ((MixinInstructionAccessor) instruction).km$getSpeedModifierValue();
    }

    private static int valueOf(Instruction instruction) {
        return ((MixinInstructionAccessor) instruction).km$getValue();
    }
}
