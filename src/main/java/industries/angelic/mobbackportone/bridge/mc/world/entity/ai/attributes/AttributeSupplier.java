package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** Base attribute values for an entity type. */
@Mirrors("net/minecraft/world/entity/ai/attributes/AttributeSupplier")
public class AttributeSupplier {

    public final Map<Attribute, Double> values;

    AttributeSupplier(Map<Attribute, Double> values) {
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    /** Registers what the entity lacks and sets the base values. */
    public void applyTo(EntityLivingBase entity) {
        BaseAttributeMap map = entity.getAttributeMap();
        for (Map.Entry<Attribute, Double> entry : values.entrySet()) {
            Attribute attribute = entry.getKey();
            if (!attribute.registerable) continue;
            IAttributeInstance instance = map.getAttributeInstance(attribute.vanilla);
            if (instance == null) instance = map.registerAttribute(attribute.vanilla);
            instance.setBaseValue(entry.getValue());
        }
    }

    @Mirrors("net/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder")
    public static class Builder {

        private final Map<Attribute, Double> values = new LinkedHashMap<>();

        /** add(Attribute) */
        public Builder m_22266_(Attribute attribute) {
            values.put(attribute, attribute.m_22082_());
            return this;
        }

        /** add(Attribute, double) */
        public Builder m_22268_(Attribute attribute, double value) {
            values.put(attribute, value);
            return this;
        }

        /** build() */
        public AttributeSupplier m_22265_() {
            return new AttributeSupplier(values);
        }
    }
}
