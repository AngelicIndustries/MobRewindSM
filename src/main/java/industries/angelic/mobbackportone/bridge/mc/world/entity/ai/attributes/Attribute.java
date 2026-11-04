package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** A 1.20 attribute, backed by a 1.7.10 one where it exists and by our own ranged attribute otherwise. */
@Mirrors("net/minecraft/world/entity/ai/attributes/Attribute")
public class Attribute {

    public final IAttribute vanilla;
    /** False for attributes 1.7.10 entities never have, such as Forge's swim speed. */
    public final boolean registerable;

    public Attribute(IAttribute vanilla, boolean registerable) {
        this.vanilla = vanilla;
        this.registerable = registerable;
    }

    static Attribute custom(String name, double defaultValue, double min, double max) {
        return new Attribute(new RangedAttribute("mobbackportone." + name, defaultValue, min, max), true);
    }

    /** getDefaultValue() */
    public double m_22082_() {
        return vanilla.getDefaultValue();
    }
}
