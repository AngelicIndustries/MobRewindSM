package industries.angelic.mobbackportone.bridge.forge.event.entity;

import java.util.HashMap;
import java.util.Map;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityType;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.AttributeSupplier;

@Mirrors("net/minecraftforge/event/entity/EntityAttributeCreationEvent")
public class EntityAttributeCreationEvent {

    public final Map<EntityType<?>, AttributeSupplier> suppliers = new HashMap<>();

    public void put(EntityType<?> type, AttributeSupplier supplier) {
        suppliers.put(type, supplier);
    }
}
