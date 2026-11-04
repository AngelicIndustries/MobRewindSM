package industries.angelic.mobbackportone.bridge.mc.world.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;
import industries.angelic.mobbackportone.bridge.mc.commands.arguments.EntityAnchor;
import industries.angelic.mobbackportone.bridge.mc.network.syncher.SynchedEntityData;
import industries.angelic.mobbackportone.bridge.mc.sounds.SoundEvent;
import industries.angelic.mobbackportone.bridge.mc.util.RandomSource;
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

    /** Forge's getPersistentData() */
    public static NBTTagCompound getPersistentData(Entity entity) {
        return entity.getEntityData();
    }

    /** getVehicle() */
    public static Entity m_20202_(Entity entity) {
        return entity.ridingEntity;
    }

    /** stopRiding() */
    public static void m_8127_(Entity entity) {
        if (entity.ridingEntity != null) entity.mountEntity(null);
    }

    /** distanceToSqr(Vec3) */
    public static double m_20238_(Entity entity, Vec3 vec) {
        return entity.getDistanceSq(vec.xCoord, vec.yCoord, vec.zCoord);
    }

    /** distanceToSqr(Entity) */
    public static double m_20280_(Entity entity, Entity other) {
        return entity.getDistanceSqToEntity(other);
    }

    /** position() */
    public static Vec3 m_20182_(Entity entity) {
        return Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
    }

    /** getYRot() */
    public static float m_146908_(Entity entity) {
        return entity.rotationYaw;
    }

    /** getXRot() */
    public static float m_146909_(Entity entity) {
        return entity.rotationPitch;
    }

    /** setYRot(float) */
    public static void m_146922_(Entity entity, float yaw) {
        entity.rotationYaw = yaw;
    }

    /** setXRot(float) */
    public static void m_146926_(Entity entity, float pitch) {
        entity.rotationPitch = pitch;
    }

    /** setYHeadRot(float) */
    public static void m_5616_(Entity entity, float yaw) {
        if (entity instanceof EntityLivingBase) ((EntityLivingBase) entity).rotationYawHead = yaw;
    }

    /** setYBodyRot(float) */
    public static void m_5618_(Entity entity, float yaw) {
        if (entity instanceof EntityLivingBase) ((EntityLivingBase) entity).renderYawOffset = yaw;
    }

    /** lookAt(Anchor, Vec3) */
    public static void m_7618_(Entity entity, EntityAnchor anchor, Vec3 target) {
        double eyeY = anchor == EntityAnchor.EYES ? entity.posY + entity.getEyeHeight() : entity.posY;
        double dx = target.xCoord - entity.posX;
        double dy = target.yCoord - eyeY;
        double dz = target.zCoord - entity.posZ;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        entity.rotationPitch = MathHelper.wrapAngleTo180_float((float) -Math.toDegrees(Math.atan2(dy, horizontal)));
        entity.rotationYaw = MathHelper.wrapAngleTo180_float((float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        m_5616_(entity, entity.rotationYaw);
        entity.prevRotationPitch = entity.rotationPitch;
        entity.prevRotationYaw = entity.rotationYaw;
    }

    /** getBbWidth() */
    public static float m_20205_(Entity entity) {
        return entity.width;
    }

    /** getBbHeight() */
    public static float m_20206_(Entity entity) {
        return entity.height;
    }

    /** getRandom() */
    public static RandomSource m_217043_(Entity entity) {
        return RandomSource.of(entity.worldObj.rand);
    }
}
