package industries.angelic.mobrewindsm.common.living;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class LivingSpike extends EntityThrowable {

    private int pierced = -1;

    public LivingSpike(World world) {
        super(world);
        setSize(.3F, .3F);
    }

    private LivingSpike(EntityPlayer owner) {
        super(owner.worldObj, owner);
        setSize(.3F, .3F);
    }

    static void fire(EntityPlayer owner, boolean left) {
        if (!(owner.worldObj instanceof WorldServer world)) return;
        LivingSpike shot = new LivingSpike(owner);
        Vec3 look = owner.getLookVec();
        double angle = Math.toRadians(owner.rotationYaw), side = left ? -.5 : .5;
        shot.setPosition(owner.posX + Math.cos(angle) * side, owner.posY + 2.2, owner.posZ + Math.sin(angle) * side);
        shot.setThrowableHeading(look.xCoord, look.yCoord, look.zCoord, 1.4F, .5F);
        world.spawnEntityInWorld(shot);
        world.func_147487_a("explode", shot.posX, shot.posY, shot.posZ, 1, 0, 0, 0, 0);
        world.playSoundAtEntity(owner, ModernSound.SPIKE.id, .7F, left ? 1.6F : 1.4F);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) worldObj.spawnParticle("magicCrit", posX, posY + .2, posZ, 0, 0, 0);
        if (ticksExisted > 200) setDead();
    }

    @Override
    protected float getGravityVelocity() {
        return .05F;
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit == null || !(getThrower() instanceof EntityPlayer owner)) {
            setDead();
            return;
        }
        if (!(hit.entityHit instanceof EntityLivingBase victim) || LivingEffects.friendly(owner, victim)
            || victim.getEntityId() == pierced) return;
        if (Hits.damage(victim, DamageSource.causeThrownDamage(this, owner), 6)) {
            double horizontal = Math.sqrt(motionX * motionX + motionZ * motionZ);
            if (horizontal > 0) victim.addVelocity(.6 * motionX / horizontal, .1, .6 * motionZ / horizontal);
            victim.hurtResistantTime = 5;
            owner.addPotionEffect(new PotionEffect(Potion.resistance.id, 100, 0));
        }
        if (pierced != -1) setDead();
        pierced = victim.getEntityId();
    }
}
