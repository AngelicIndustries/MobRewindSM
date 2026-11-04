package industries.angelic.mobbackportone.bridge.mc.world.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;
import industries.angelic.mobbackportone.bridge.mc.world.effect.MobEffectInstance;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.Attribute;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.AttributeInstance;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.AttributeMap;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.targeting.TargetingConditions;
import industries.angelic.mobbackportone.bridge.mc.world.entity.monster.ModernMonster;

@BridgeFor(
    value = "net/minecraft/world/entity/LivingEntity",
    target = "net/minecraft/entity/EntityLivingBase",
    parent = "net/minecraft/world/entity/Entity")
public final class LivingEntityBridge {

    private LivingEntityBridge() {}

    /** getAttackAnim(float) */
    public static float m_21324_(EntityLivingBase entity, float partialTicks) {
        return entity.getSwingProgress(partialTicks);
    }

    /** deathTime */
    public static int f_20919_$get(EntityLivingBase entity) {
        return entity.deathTime;
    }

    public static void f_20919_$set(EntityLivingBase entity, int value) {
        entity.deathTime = value;
    }

    /** dropExperience() */
    public static void m_21226_(EntityLivingBase entity) {
        if (entity instanceof ModernMonster) ((ModernMonster) entity).dropExperienceNow();
    }

    /** getAttributes() */
    public static AttributeMap m_21204_(EntityLivingBase entity) {
        return new AttributeMap(entity.getAttributeMap());
    }

    /** getAttribute(Attribute) */
    public static AttributeInstance m_21051_(EntityLivingBase entity, Attribute attribute) {
        return attribute.registerable ? AttributeInstance.of(entity.getEntityAttribute(attribute.vanilla)) : null;
    }

    /** getHealth() */
    public static float m_21223_(EntityLivingBase entity) {
        return entity.getHealth();
    }

    /** getMaxHealth() */
    public static float m_21233_(EntityLivingBase entity) {
        return entity.getMaxHealth();
    }

    /** setHealth(float) */
    public static void m_21153_(EntityLivingBase entity, float health) {
        entity.setHealth(health);
    }

    /** addEffect(MobEffectInstance) */
    public static boolean m_7292_(EntityLivingBase entity, MobEffectInstance instance) {
        PotionEffect effect = instance.toVanilla();
        if (effect == null) return false;
        entity.addPotionEffect(effect);
        return true;
    }

    /** canAttack(LivingEntity), which converted mobs may override */
    public static boolean m_6779_(EntityLivingBase entity, EntityLivingBase target) {
        return entity instanceof ModernMonster ? ((ModernMonster) entity).m_6779_(target) : canAttack(entity, target);
    }

    /** 1.20's LivingEntity.canAttack(LivingEntity): no players on peaceful, and nothing that can't be an enemy */
    public static boolean canAttack(EntityLivingBase entity, EntityLivingBase target) {
        if (target instanceof net.minecraft.entity.player.EntityPlayer
            && entity.worldObj.difficultySetting == net.minecraft.world.EnumDifficulty.PEACEFUL) {
            return false;
        }
        return TargetingConditions.canBeSeenAsEnemy(target);
    }
}
