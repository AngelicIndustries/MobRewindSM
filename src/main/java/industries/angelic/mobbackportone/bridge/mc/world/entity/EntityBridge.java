package industries.angelic.mobbackportone.bridge.mc.world.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;
import industries.angelic.mobbackportone.bridge.mc.network.syncher.SynchedEntityData;
import industries.angelic.mobbackportone.bridge.mc.sounds.SoundEvent;
import industries.angelic.mobbackportone.bridge.mc.world.entity.monster.ModernMonster;

@BridgeFor(value = "net/minecraft/world/entity/Entity", target = "net/minecraft/entity/Entity")
public final class EntityBridge {

    private EntityBridge() {}

    /** getX() */
    public static double m_20185_(Entity entity) {
        return entity.posX;
    }

    /** getY() */
    public static double m_20186_(Entity entity) {
        return entity.posY;
    }

    /** getZ() */
    public static double m_20189_(Entity entity) {
        return entity.posZ;
    }

    /** xOld: the position at the start of the tick */
    public static double f_19790_$get(Entity entity) {
        return entity.lastTickPosX;
    }

    /** yOld */
    public static double f_19791_$get(Entity entity) {
        return entity.lastTickPosY;
    }

    /** zOld */
    public static double f_19792_$get(Entity entity) {
        return entity.lastTickPosZ;
    }

    /** level() */
    public static World m_9236_(Entity entity) {
        return entity.worldObj;
    }

    /** playSound(SoundEvent, float, float) */
    public static void m_5496_(Entity entity, SoundEvent sound, float volume, float pitch) {
        if (sound != null && sound.vanillaName != null) entity.playSound(sound.vanillaName, volume, pitch);
    }

    /** refreshDimensions() */
    public static void m_6210_(Entity entity) {
        if (entity instanceof ModernMonster) ((ModernMonster) entity).refreshDimensionsNow();
    }

    /** isInWater() */
    public static boolean m_20069_(Entity entity) {
        return entity.isInWater();
    }

    /** isInWaterOrBubble() */
    public static boolean m_20072_(Entity entity) {
        return entity.isInWater();
    }

    /** remove(RemovalReason) */
    public static void m_142687_(Entity entity, RemovalReason reason) {
        entity.setDead();
    }

    /** discard() */
    public static void m_146870_(Entity entity) {
        entity.setDead();
    }

    /** hurt(DamageSource, float) */
    public static boolean m_6469_(Entity entity, DamageSource source, float amount) {
        return entity.attackEntityFrom(source, amount);
    }

    /** setMaxUpStep(float) */
    public static void m_274367_(Entity entity, float height) {
        entity.stepHeight = height;
    }

    /** entityData */
    public static SynchedEntityData f_19804_$get(Entity entity) {
        if (entity instanceof ModernMonster) return ((ModernMonster) entity).synchedData();
        return new SynchedEntityData(entity.getDataWatcher());
    }
}
