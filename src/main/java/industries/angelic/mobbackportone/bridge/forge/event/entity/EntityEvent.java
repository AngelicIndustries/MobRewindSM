package industries.angelic.mobbackportone.bridge.forge.event.entity;

import net.minecraft.entity.Entity;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.forge.eventbus.Event;

@Mirrors("net/minecraftforge/event/entity/EntityEvent")
public class EntityEvent extends Event {

    private final Entity entity;

    public EntityEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }
}
