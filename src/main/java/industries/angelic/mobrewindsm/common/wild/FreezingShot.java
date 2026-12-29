package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class FreezingShot extends LightEntities.Projectile {

    public FreezingShot(World world) {
        super(world);
        setSize(.4F, .4F);
    }

    FreezingShot(IceMob.Freeze shooter, Vec3 dir) {
        super(shooter.worldObj, shooter);
        setSize(.4F, .4F);
        setPosition(shooter.posX, shooter.posY + shooter.getEyeHeight() - .1, shooter.posZ);
        setThrowableHeading(dir.xCoord, dir.yCoord, dir.zCoord, 2, 0);
    }

    @Override
    protected float getGravityVelocity() {
        return .05F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) FloreParticles.freeze(this);
        if (ticksExisted > 40) setDead();
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit instanceof EntityLivingBase e && !(e instanceof IceMob.Freeze)
            && Hits.damage(e, DamageSource.causeThrownDamage(this, getThrower()), 8)) {
            Cold.chill(e, 200, 600);
            e.playSound(ModernSound.GLASS_BREAK.id, 1, .6F);
        }
        setDead();
    }
}
