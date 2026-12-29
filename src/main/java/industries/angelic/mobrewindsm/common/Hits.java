package industries.angelic.mobrewindsm.common;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

/** Forge can cancel LivingHurtEvent even when attackEntityFrom returns true. */
public final class Hits {

    private Hits() {}

    public static boolean damage(Entity target, DamageSource source, float amount) {
        if (!(target instanceof EntityLivingBase living)) return target.attackEntityFrom(source, amount);
        Before before = new Before(living);
        return living.attackEntityFrom(source, amount) && before.damaged(living);
    }

    /** Also usable across the before/after hooks for vanilla melee and arrows. */
    public static final class Before {

        private final int id;
        private final float health, absorption;

        public Before(EntityLivingBase target) {
            id = target.getEntityId();
            health = target.getHealth();
            absorption = target.getAbsorptionAmount();
        }

        public boolean damaged(EntityLivingBase target) {
            return id == target.getEntityId()
                && (target.getHealth() < health || target.getAbsorptionAmount() < absorption);
        }
    }
}
