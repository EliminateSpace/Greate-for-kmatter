package electrolyte.greate.content.kinetics.kinetichatch;

import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import electrolyte.greate.registry.Casings;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 动能能量仓成型后跟随控制器 partAppearance 的机壳外观。
 * 未成型时使用能量仓自身默认外观（LLS=黄铜，LS=钢）；成型后按控制器机壳融合。
 */
public enum HatchCasing implements StringRepresentable {
    ANDESITE("andesite"),
    BRASS("brass"),
    COPPER("copper"),
    RAILWAY("railway"),
    STEEL("steel"),
    ALUMINIUM("aluminium"),
    STAINLESS_STEEL("stainless_steel"),
    TITANIUM("titanium"),
    TUNGSTEN_STEEL("tungsten_steel"),
    NEUTRONIUM("neutronium");

    private final String id;

    HatchCasing(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public Block block() {
        return switch (this) {
            case ANDESITE -> AllBlocks.ANDESITE_CASING.get();
            case BRASS -> AllBlocks.BRASS_CASING.get();
            case COPPER -> AllBlocks.COPPER_CASING.get();
            case RAILWAY -> AllBlocks.RAILWAY_CASING.get();
            case STEEL -> Casings.CASINGS.get(GTMaterials.Steel).get();
            case ALUMINIUM -> Casings.CASINGS.get(GTMaterials.Aluminium).get();
            case STAINLESS_STEEL -> Casings.CASINGS.get(GTMaterials.StainlessSteel).get();
            case TITANIUM -> Casings.CASINGS.get(GTMaterials.Titanium).get();
            case TUNGSTEN_STEEL -> Casings.CASINGS.get(GTMaterials.TungstenSteel).get();
            case NEUTRONIUM -> Casings.CASINGS.get(GTMaterials.Neutronium).get();
        };
    }

    public CTSpriteShiftEntry shift() {
        return switch (this) {
            case ANDESITE -> AllSpriteShifts.ANDESITE_CASING;
            case BRASS -> AllSpriteShifts.BRASS_CASING;
            case COPPER -> AllSpriteShifts.COPPER_CASING;
            case RAILWAY -> AllSpriteShifts.RAILWAY_CASING;
            case STEEL -> Casings.shiftFor(GTMaterials.Steel);
            case ALUMINIUM -> Casings.shiftFor(GTMaterials.Aluminium);
            case STAINLESS_STEEL -> Casings.shiftFor(GTMaterials.StainlessSteel);
            case TITANIUM -> Casings.shiftFor(GTMaterials.Titanium);
            case TUNGSTEN_STEEL -> Casings.shiftFor(GTMaterials.TungstenSteel);
            case NEUTRONIUM -> Casings.shiftFor(GTMaterials.Neutronium);
        };
    }

    /** 轴头渲染使用的 Greate 材质目录名（Create 专属机壳退回黄铜轴头）。 */
    public String shaftTextureFolder() {
        return switch (this) {
            case ANDESITE -> "andesite_alloy";
            case BRASS, COPPER, RAILWAY -> "brass";
            case STEEL -> "steel";
            case ALUMINIUM -> "aluminium";
            case STAINLESS_STEEL -> "stainless_steel";
            case TITANIUM -> "titanium";
            case TUNGSTEN_STEEL -> "tungsten_steel";
            case NEUTRONIUM -> "neutronium";
        };
    }

    public static HatchCasing fromBlock(Block block) {
        for (HatchCasing casing : values()) {
            if (casing.block() == block) {
                return casing;
            }
        }
        return null;
    }

    public static HatchCasing fromState(BlockState state) {
        if (state.getBlock() instanceof KineticEnergyHatchBlock) {
            return state.getValue(KineticEnergyHatchBlock.APPEARANCE);
        }
        return null;
    }
}
