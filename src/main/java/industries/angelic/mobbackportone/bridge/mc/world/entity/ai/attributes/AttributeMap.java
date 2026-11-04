package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes;

import net.minecraft.entity.ai.attributes.BaseAttributeMap;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/ai/attributes/AttributeMap")
public class AttributeMap {

    private final BaseAttributeMap vanilla;

    public AttributeMap(BaseAttributeMap vanilla) {
        this.vanilla = vanilla;
    }

    /** hasAttribute(Attribute) */
    public boolean m_22171_(Attribute attribute) {
        return attribute.registerable && vanilla.getAttributeInstance(attribute.vanilla) != null;
    }

    /** getInstance(Attribute), null when the entity doesn't have it */
    public AttributeInstance m_22146_(Attribute attribute) {
        return AttributeInstance.of(attribute.registerable ? vanilla.getAttributeInstance(attribute.vanilla) : null);
    }

    /** getValue(Attribute) */
    public double m_22181_(Attribute attribute) {
        AttributeInstance instance = m_22146_(attribute);
        return instance == null ? attribute.m_22082_() : instance.m_22135_();
    }
}
