package industries.angelic.mobrewindsm.common.grave;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.GraveParticles;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.ModernSound;

/** Skull flight has two guidance windows for the large variant. Spikes settle straight down. */
public class GraveHazard extends LightEntities.Living {

    public static final class Big extends GraveHazard {

        public Big(World world) {
            super(world);
        }
    }

    public static final class Spike extends GraveHazard {

        public Spike(World world) {
            super(world);
        }
    }

    private int age;
    private final boolean big = this instanceof Big, spike = this instanceof Spike;

    public GraveHazard(World world) {
        super(world);
        setSize(spike ? .3F : .5F, spike ? .3F : .5F);
        isImmuneToFire = true;
    }

    static void launch(GraveConstruct boss, boolean first) {
        boolean big = boss instanceof GraveConstruct.Ranged;
        GraveHazard skull = big ? new Big(boss.worldObj) : new GraveHazard(boss.worldObj);
        Vec3 aim = boss.aim(.8);
        double yaw = Math.atan2(-aim.xCoord, aim.zCoord), side = (first ? -1 : 1) * (big ? 1.8 : .9);
        skull.setLocationAndAngles(
            boss.posX + Math.cos(yaw) * side,
            boss.posY + (big ? 3.2 : 2.2),
            boss.posZ + Math.sin(yaw) * side,
            boss.rotationYaw,
            boss.rotationPitch);
        skull.setAttackTarget(boss.getAttackTarget());

        skull.motionX = aim.xCoord * .4;
        skull.motionY = aim.yCoord * .4;
        skull.motionZ = aim.zCoord * .4;
        boss.worldObj.spawnEntityInWorld(skull);
    }

    static void spike(GraveConstruct boss, double x, double z) {
        Spike spike = new Spike(boss.worldObj);
        spike.setLocationAndAngles(x, boss.posY, z, boss.rotationYaw, 0);
        boss.worldObj.spawnEntityInWorld(spike);
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source == DamageSource.outOfWorld && super.attackEntityFrom(source, amount);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected void updateEntityActionState() {}

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {}

    @Override
    public void applyEntityCollision(Entity entity) {}

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!Config.graveConstructs) {
            setDead();
            return;
        }
        if (worldObj.isRemote) {
            if (!spike) GraveParticles.trail(this);
            return;
        }
        age++;
        if (spike) {
            moveEntity(0, -5, 0);
            if (age > 160) setDead();
            else if (age > 20) hit(1, 5);
            return;
        }
        if (age <= 20 || big && age > 60 && age <= 80) {
            EntityLivingBase target = getAttackTarget();
            if (!GraveConstruct.enemy(target)) target = worldObj.getClosestVulnerablePlayerToEntity(this, 32);
            if (target != null) faceEntity(target, 180, 180);
        }
        rotationYawHead = rotationYaw;
        Vec3 aim = getLookVec();
        motionX = aim.xCoord * .5;
        motionY = aim.yCoord;
        motionZ = aim.zCoord * .5;
        moveEntity(motionX, motionY, motionZ);
        if (isCollided || age >= (big ? 120 : 100) || hit(big ? .65 : .6, 0)) {
            hit(big ? 2.5 : 2, big ? 10 : 6);
            playSound(ModernSound.WITHER_SHOOT.id, big ? .9F : .8F, big ? .4F : .65F);
            worldObj.setEntityState(this, (byte) 41);
            setDead();
        }
    }

    private boolean hit(double radius, float damage) {
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(posX, posY, posZ, posX, posY, posZ)
            .expand(radius, radius, radius);
        for (Object entry : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
            EntityLivingBase victim = (EntityLivingBase) entry;
            if (!GraveConstruct.enemy(victim)) continue;
            if (damage == 0) return true;
            victim.attackEntityFrom(
                spike ? DamageSource.causeMobDamage(this) : DamageSource.causeThrownDamage(this, this),
                damage);
        }
        return false;
    }

    @Override
    public void handleHealthUpdate(byte status) {
        if (status == 41) GraveParticles.pulse(this, 10);
        else super.handleHealthUpdate(status);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Age", age);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        age = tag.getInteger("Age");
    }
}
