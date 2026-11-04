package industries.angelic.mobbackportone.bridge.forge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.forge.event.entity.EntityEvent;

@Mirrors("net/minecraftforge/event/entity/living/LivingEvent")
public class LivingEvent extends EntityEvent {

    public LivingEvent(EntityLivingBase entity) {
        super(entity);
    }

    @Override
    public EntityLivingBase getEntity() {
        return (EntityLivingBase) super.getEntity();
    }
}
