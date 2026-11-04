package industries.angelic.mobbackportone.bridge.mc.world.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.AttributeSupplier;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.Attributes;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.GoalSelector;
import industries.angelic.mobbackportone.bridge.mc.world.entity.monster.ModernMonster;
import industries.angelic.mobbackportone.mixins.early.minecraft.AccessorEntityLiving;

@BridgeFor(
    value = "net/minecraft/world/entity/Mob",
    target = "net/minecraft/entity/EntityLiving",
    parent = "net/minecraft/world/entity/LivingEntity")
public final class MobBridge {

    private MobBridge() {}

    /** createMobAttributes() */
    public static AttributeSupplier.Builder m_21552_() {
        return new AttributeSupplier.Builder().m_22266_(Attributes.f_22276_)
            .m_22266_(Attributes.f_22278_)
            .m_22266_(Attributes.f_22279_)
            .m_22266_(Attributes.f_22284_)
            .m_22266_(Attributes.f_22285_)
            .m_22268_(Attributes.f_22277_, 16.0)
            .m_22266_(Attributes.f_22282_);
    }

    /** setNoAi(boolean) */
    public static void m_21557_(EntityLiving entity, boolean noAi) {
        if (entity instanceof ModernMonster) ((ModernMonster) entity).m_21557_(noAi);
    }

    /** xpReward */
    public static int f_21364_$get(EntityLiving entity) {
        return ((AccessorEntityLiving) entity).mobbackportone$getExperienceValue();
    }

    public static void f_21364_$set(EntityLiving entity, int value) {
        ((AccessorEntityLiving) entity).mobbackportone$setExperienceValue(value);
    }

    /** goalSelector */
    public static GoalSelector f_21345_$get(EntityLiving entity) {
        return new GoalSelector(entity, entity.tasks);
    }

    /** targetSelector */
    public static GoalSelector f_21346_$get(EntityLiving entity) {
        return new GoalSelector(entity, entity.targetTasks);
    }

    /** isAggressive() */
    public static boolean m_5912_(EntityLiving entity) {
        return entity instanceof ModernMonster && ((ModernMonster) entity).m_5912_();
    }

    /** setAggressive(boolean) */
    public static void m_21561_(EntityLiving entity, boolean aggressive) {
        if (entity instanceof ModernMonster) ((ModernMonster) entity).m_21561_(aggressive);
    }

    /** getTarget() */
    public static EntityLivingBase m_5448_(EntityLiving entity) {
        return entity.getAttackTarget();
    }

    /** setTarget(LivingEntity) */
    public static void m_6710_(EntityLiving entity, EntityLivingBase target) {
        entity.setAttackTarget(target);
    }

    /** setPersistenceRequired() */
    public static void m_21530_(EntityLiving entity) {
        entity.func_110163_bv();
    }
}
