package industries.angelic.mobrewindsm.common.grave;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.client.GraveParticles;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.LightEntities;

public final class GraveBullet extends LightEntities.Projectile {

    private int damage, knockback;
    private int pierced = -1;

    public GraveBullet(World world) {
        super(world);
    }

    private GraveBullet(EntityLivingBase shooter) {
        super(shooter.worldObj, shooter);
    }

    static void fire(EntityLivingBase shooter, EntityLivingBase target, float speed, float spread, int damage,
        int knockback) {
        GraveBullet shot = new GraveBullet(shooter);
        shot.damage = damage;
        shot.knockback = knockback;
        shot.setThrowableHeading(
            target.posX - shot.posX,
            target.posY + target.height * .5 - shot.posY,
            target.posZ - shot.posZ,
            speed,
            spread);
        shooter.worldObj.spawnEntityInWorld(shot);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) GraveParticles.trail(this);
        if (ticksExisted >= 30) setDead();
    }

    @Override
    protected float getGravityVelocity() {
        return 0;
    }

    @Override
    public boolean isInRangeToRenderDist(double dist) {
        return false;
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit == null) {
            setDead();
            return;
        }
        if (!GraveConstruct.enemy(hit.entityHit) || hit.entityHit.getEntityId() == pierced) return;
        double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
        if (Hits.damage(
            hit.entityHit,
            DamageSource.causeThrownDamage(this, getThrower()),
            (float) Math.ceil(speed * damage)) && speed > 0 && knockback > 0) {
            hit.entityHit.addVelocity(motionX * .6 * knockback / speed, .1, motionZ * .6 * knockback / speed);
        }
        if (pierced != -1) setDead();
        pierced = hit.entityHit.getEntityId();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Damage", damage);
        tag.setInteger("Knockback", knockback);
        tag.setInteger("Age", ticksExisted);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        damage = tag.getInteger("Damage");
        knockback = tag.getInteger("Knockback");
        ticksExisted = tag.getInteger("Age");
    }
}
