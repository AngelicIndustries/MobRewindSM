package industries.angelic.mobrewindsm.common.wild;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.LightEntities;

public abstract class EnderShot extends LightEntities.Projectile {

    protected EnderShot(World world) {
        super(world);
        init();
    }

    protected EnderShot(Voidrake mob, Vec3 dir, float speed, float scatter) {
        super(mob.worldObj, mob);
        init();
        setPosition(mob.posX, mob.posY + mob.getEyeHeight() - .1, mob.posZ);
        setThrowableHeading(dir.xCoord, dir.yCoord, dir.zCoord, speed, scatter);
    }

    private void init() {
        setSize(.4F, .4F);
        isImmuneToFire = true;
    }

    @Override
    protected float getGravityVelocity() {
        return .05F;
    }

    @Override
    public void onUpdate() {
        if (!Config.voidrakes || ticksExisted >= (this instanceof Blast ? 100 : 40)) {
            setDead();
            return;
        }
        super.onUpdate();
        if (worldObj.isRemote) FloreParticles.voidTrail(this, this instanceof Blast);
    }

    public static final class Breath extends EnderShot {

        private final Set<Integer> pierced = new HashSet<>();

        public Breath(World world) {
            super(world);
        }

        Breath(Voidrake mob, Vec3 dir) {
            super(mob, dir, .7F, 10);
        }

        @Override
        protected void onImpact(MovingObjectPosition hit) {
            if (worldObj.isRemote) return;
            Entity target = hit.entityHit;
            if (target == null) {
                setDead();
                return;
            }
            if (target instanceof Voidrake || !pierced.add(target.getEntityId())) return;
            if (Hits.damage(target, Voidfire.DAMAGE, 8)) {
                double speed = Math.sqrt(motionX * motionX + motionZ * motionZ);
                if (speed > 0) target.addVelocity(.6 * motionX / speed, .1, .6 * motionZ / speed);
                if (target instanceof EntityLivingBase victim)
                    victim.addPotionEffect(new PotionEffect(Config.voidfirePotionId, 100));
            }
            if (pierced.size() > 20) setDead();
        }
    }

    public static final class Blast extends EnderShot {

        public Blast(World world) {
            super(world);
        }

        Blast(Voidrake mob, Vec3 dir) {
            super(mob, dir, 1.4F, 0);
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
            if (worldObj.isRemote || isDead) return;
            for (Object obj : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area(1))) {
                if (obj instanceof Voidrake || obj instanceof EntityPlayer p && p.capabilities.isCreativeMode) continue;
                explode(false);
                return;
            }
        }

        @Override
        protected void onImpact(MovingObjectPosition hit) {
            if (!worldObj.isRemote && hit.entityHit == null) {
                setPosition(hit.blockX, hit.blockY, hit.blockZ);
                explode(true);
            }
        }

        private AxisAlignedBB area(double r) {
            return AxisAlignedBB.getBoundingBox(posX - r, posY - r, posZ - r, posX + r, posY + r, posZ + r);
        }

        private void explode(boolean block) {
            if (isDead) return;
            for (Object obj : worldObj.getEntitiesWithinAABBExcludingEntity(this, area(block ? 2 : 1.5))) {
                Entity other = (Entity) obj;
                if (!block && other instanceof Voidrake) continue;
                other.attackEntityFrom(
                    Voidfire.DAMAGE,
                    block ? 16 : other instanceof EntityPlayer p && p.isBlocking() ? 10 : 25);
            }
            worldObj.setEntityState(this, (byte) (block ? 54 : 53));
            worldObj.newExplosion(
                null,
                posX,
                posY,
                posZ,
                block ? 2 : 1,
                false,
                worldObj.getGameRules()
                    .getGameRuleBooleanValue("mobGriefing"));
            setDead();
        }

        @Override
        public void handleHealthUpdate(byte state) {
            if (state == 53 || state == 54) FloreParticles.detonate(this, state == 54);
            else super.handleHealthUpdate(state);
        }
    }
}
