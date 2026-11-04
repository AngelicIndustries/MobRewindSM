package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.targeting;

import java.util.function.Predicate;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.item.ItemStack;
import net.minecraft.world.EnumDifficulty;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.entity.LivingEntityBridge;

/** 1.20's rules for whether a mob may notice or target an entity, ported as they are. */
@Mirrors("net/minecraft/world/entity/ai/targeting/TargetingConditions")
public class TargetingConditions {

    /** DEFAULT */
    public static final TargetingConditions f_26872_ = m_148352_();

    private final boolean isCombat;
    /** range */
    private double f_26873_ = -1.0;
    private boolean checkLineOfSight = true;
    private boolean testInvisible = true;
    /** selector */
    private Predicate<EntityLivingBase> f_26879_;

    private TargetingConditions(boolean isCombat) {
        this.isCombat = isCombat;
    }

    /** forCombat() */
    public static TargetingConditions m_148352_() {
        return new TargetingConditions(true);
    }

    /** forNonCombat() */
    public static TargetingConditions m_148353_() {
        return new TargetingConditions(false);
    }

    /** copy() */
    public TargetingConditions m_148354_() {
        TargetingConditions copy = new TargetingConditions(isCombat);
        copy.f_26873_ = f_26873_;
        copy.checkLineOfSight = checkLineOfSight;
        copy.testInvisible = testInvisible;
        copy.f_26879_ = f_26879_;
        return copy;
    }

    /** range(double) */
    public TargetingConditions m_26883_(double range) {
        this.f_26873_ = range;
        return this;
    }

    /** ignoreLineOfSight() */
    public TargetingConditions m_148355_() {
        this.checkLineOfSight = false;
        return this;
    }

    /** ignoreInvisibilityTesting() */
    public TargetingConditions m_26893_() {
        this.testInvisible = false;
        return this;
    }

    /** selector(Predicate) */
    public TargetingConditions m_26888_(Predicate<EntityLivingBase> selector) {
        this.f_26879_ = selector;
        return this;
    }

    /** test(LivingEntity, LivingEntity) */
    public boolean m_26885_(EntityLivingBase attacker, EntityLivingBase target) {
        if (attacker == target) return false;
        if (!canBeSeenByAnyone(target)) return false;
        if (f_26879_ != null && !f_26879_.test(target)) return false;
        if (attacker == null) {
            return !isCombat
                || canBeSeenAsEnemy(target) && target.worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
        }
        if (isCombat && (!LivingEntityBridge.m_6779_(attacker, target) || target instanceof EntityGhast
            || attacker.isOnSameTeam(target))) {
            return false;
        }
        if (f_26873_ > 0.0) {
            double visibility = testInvisible ? visibilityPercent(target) : 1.0;
            double range = Math.max(f_26873_ * visibility, 2.0);
            if (attacker.getDistanceSq(target.posX, target.posY, target.posZ) > range * range) return false;
        }
        return !checkLineOfSight || !(attacker instanceof EntityLiving)
            || ((EntityLiving) attacker).getEntitySenses()
                .canSee(target);
    }

    /** LivingEntity.canBeSeenByAnyone(): alive and not a spectator, which 1.7.10 doesn't have */
    public static boolean canBeSeenByAnyone(EntityLivingBase entity) {
        return entity.isEntityAlive();
    }

    /** LivingEntity.canBeSeenAsEnemy(), with Player's creative and invulnerable abilities */
    public static boolean canBeSeenAsEnemy(EntityLivingBase entity) {
        if (entity instanceof net.minecraft.entity.player.EntityPlayer
            && ((net.minecraft.entity.player.EntityPlayer) entity).capabilities.disableDamage) {
            return false;
        }
        return !entity.isEntityInvulnerable() && canBeSeenByAnyone(entity);
    }

    /**
     * LivingEntity.getVisibilityPercent(Entity): sneaking and invisibility hide a target. The mob head check never
     * applies, since only converted mobs use these conditions.
     */
    private static double visibilityPercent(EntityLivingBase target) {
        double visibility = 1.0;
        if (target.isSneaking()) visibility *= 0.8;
        if (target.isInvisible()) {
            int worn = 0;
            for (int slot = 1; slot <= 4; slot++) {
                ItemStack armor = target.getEquipmentInSlot(slot);
                if (armor != null) worn++;
            }
            visibility *= 0.7 * Math.max(0.1F, worn / 4.0F);
        }
        return visibility;
    }
}
