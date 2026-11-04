package industries.angelic.mobbackportone.bridge.forge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraftforge/event/entity/living/LivingHurtEvent")
public class LivingHurtEvent extends LivingEvent {

    private final DamageSource source;
    private float amount;

    public LivingHurtEvent(EntityLivingBase entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.amount = amount;
    }

    @Override
    public boolean isCancelable() {
        return true;
    }

    public DamageSource getSource() {
        return source;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }
}
