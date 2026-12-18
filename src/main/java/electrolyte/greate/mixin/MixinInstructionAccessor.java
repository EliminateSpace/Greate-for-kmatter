package electrolyte.greate.mixin;

import com.simibubi.create.content.kinetics.transmission.sequencer.Instruction;
import com.simibubi.create.content.kinetics.transmission.sequencer.InstructionSpeedModifiers;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Instruction.class)
public interface MixinInstructionAccessor {

    @Accessor("instruction")
    SequencerInstructions km$getInstructionType();

    @Accessor("speedModifier")
    InstructionSpeedModifiers km$getSpeedModifierValue();

    @Accessor("value")
    int km$getValue();
}
