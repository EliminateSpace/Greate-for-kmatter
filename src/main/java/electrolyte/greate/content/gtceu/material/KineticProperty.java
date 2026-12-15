package electrolyte.greate.content.gtceu.material;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.IMaterialProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.MaterialProperties;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;

public class KineticProperty implements IMaterialProperty {

    private int tier;
    private float maxSpeed;

    /**
     * 无参构造：PropertyKey.constructDefault() 走 Class.newInstance()，
     * 缺它就会返回 null，进而 ensureSet 往 propertyMap 里塞 null → verify() NPE。
     * 默认值取最低档，防崩而非用于正常流程。
     */
    public KineticProperty() {
        this(0, 16);
    }

    public KineticProperty(int tier, int maxSpeed) {
        this.tier = tier;
        this.maxSpeed = maxSpeed;
    }

    @Override
    public void verifyProperty(MaterialProperties materialProperties) {
        materialProperties.ensureSet(PropertyKey.INGOT, true);
        Material mat = materialProperties.getMaterial();
        if(!mat.hasFlag(MaterialFlags.GENERATE_PLATE)) {
            mat.addFlags(MaterialFlags.GENERATE_PLATE);
        }
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    public float getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(float maxSpeed) {
        this.maxSpeed = maxSpeed;
    }
}
