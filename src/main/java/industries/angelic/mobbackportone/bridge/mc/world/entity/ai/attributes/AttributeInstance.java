package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes;

import net.minecraft.entity.ai.attributes.IAttributeInstance;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/ai/attributes/AttributeInstance")
public class AttributeInstance {

    private final IAttributeInstance vanilla;

    private AttributeInstance(IAttributeInstance vanilla) {
        this.vanilla = vanilla;
    }

    public static AttributeInstance of(IAttributeInstance vanilla) {
        return vanilla == null ? null : new AttributeInstance(vanilla);
    }

    /** getBaseValue() */
    public double m_22115_() {
        return vanilla.getBaseValue();
    }

    /** setBaseValue(double) */
    public void m_22100_(double value) {
        vanilla.setBaseValue(value);
    }

    /** getValue() */
    public double m_22135_() {
        return vanilla.getAttributeValue();
    }
}
