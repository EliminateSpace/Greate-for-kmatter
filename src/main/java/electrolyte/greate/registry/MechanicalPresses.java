package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.kinetics.press.TieredMechanicalPressBlock;
import electrolyte.greate.foundation.data.GreateBuilderTransformers;
import electrolyte.greate.infrastructure.config.GStress;
import net.minecraft.world.level.material.MapColor;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static electrolyte.greate.registry.GreateMaterials.AndesiteAlloy;
import static electrolyte.greate.GreateValues.TM;

public class MechanicalPresses {

    public static BlockEntry<TieredMechanicalPressBlock>[] MECHANICAL_PRESSES = new BlockEntry[10];
    public static BlockEntry<TieredMechanicalPressBlock>
            ANDESITE_MECHANICAL_PRESS,
            STEEL_MECHANICAL_PRESS,
            ALUMINIUM_MECHANICAL_PRESS,
            STAINLESS_STEEL_MECHANICAL_PRESS,
            TITANIUM_MECHANICAL_PRESS,
            TUNGSTENSTEEL_MECHANICAL_PRESS,
            PALLADIUM_MECHANICAL_PRESS,
            NAQUADAH_MECHANICAL_PRESS,
            DARMSTADTIUM_MECHANICAL_PRESS,
            NEUTRONIUM_MECHANICAL_PRESS;

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);

        MECHANICAL_PRESSES[ULV] = ANDESITE_MECHANICAL_PRESS = mechanicalPress(ULV, 1.0, AndesiteAlloy);
        MECHANICAL_PRESSES[LV] = STEEL_MECHANICAL_PRESS = mechanicalPress(LV, 2.0, TM[LV]);
        MECHANICAL_PRESSES[MV] = ALUMINIUM_MECHANICAL_PRESS = mechanicalPress(MV, 3.0, TM[MV]);
        MECHANICAL_PRESSES[HV] = STAINLESS_STEEL_MECHANICAL_PRESS = mechanicalPress(HV, 4.0, TM[HV]);
        MECHANICAL_PRESSES[EV] = TITANIUM_MECHANICAL_PRESS = mechanicalPress(EV, 5.0, TM[EV]);
        MECHANICAL_PRESSES[IV] = TUNGSTENSTEEL_MECHANICAL_PRESS = mechanicalPress(IV, 6.0, TM[IV]);
        MECHANICAL_PRESSES[LuV] = PALLADIUM_MECHANICAL_PRESS = mechanicalPress(LuV, 7.0, TM[LuV]);
        MECHANICAL_PRESSES[ZPM] = NAQUADAH_MECHANICAL_PRESS = mechanicalPress(ZPM, 8.0, TM[ZPM]);
        MECHANICAL_PRESSES[UV] = DARMSTADTIUM_MECHANICAL_PRESS = mechanicalPress(UV, 9.0, TM[UV]);
        MECHANICAL_PRESSES[UHV] = NEUTRONIUM_MECHANICAL_PRESS = mechanicalPress(UHV, 10.0, TM[UHV]);
    }

    public static BlockEntry<TieredMechanicalPressBlock> mechanicalPress(int tier, double stressImpact, Material mat) {
        return GreateRegistries.REGISTRATE.block(mat.getName() + "_mechanical_press", p -> new TieredMechanicalPressBlock(p, mat))
                .initialProperties(SharedProperties::stone)
                .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
                .transform(TagGen.axeOrPickaxe())
                .transform(GStress.setImpact(stressImpact))
                .transform(GreateBuilderTransformers.tieredMechanicalPress())
                .onRegister(c -> c.setTier(tier))
                .register();
    }
}
