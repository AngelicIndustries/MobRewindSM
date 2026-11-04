package industries.angelic.mobbackportone.bridge.forge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** Fired every tick for every living entity, on both sides, like 1.7.10's LivingUpdateEvent. */
@Mirrors("net/minecraftforge/event/entity/living/LivingEvent$LivingTickEvent")
public class LivingTickEvent extends LivingEvent {

    public LivingTickEvent(EntityLivingBase entity) {
        super(entity);
    }

    @Override
    public boolean isCancelable() {
        return true;
    }
}
