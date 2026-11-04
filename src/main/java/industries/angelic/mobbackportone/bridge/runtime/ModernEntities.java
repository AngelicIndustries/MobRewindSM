package industries.angelic.mobbackportone.bridge.runtime;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.EntityLivingBase;

import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityType;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.AttributeSupplier;

/** Per-type data the converted mod hands over through events, such as base attributes. */
public final class ModernEntities {

    private static final Map<EntityType<?>, AttributeSupplier> ATTRIBUTES = new HashMap<>();

    private ModernEntities() {}

    public static void putAttributes(EntityType<?> type, AttributeSupplier supplier) {
        ATTRIBUTES.put(type, supplier);
    }

    public static void applyAttributes(EntityLivingBase entity) {
        AttributeSupplier supplier = ATTRIBUTES.get(EntityTypes.forClass(entity.getClass()));
        if (supplier != null) supplier.applyTo(entity);
    }
}
