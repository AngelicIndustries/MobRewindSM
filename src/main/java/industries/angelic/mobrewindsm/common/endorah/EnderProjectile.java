package industries.angelic.mobrewindsm.common.endorah;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.wild.Voidfire;

public abstract class EnderProjectile extends LightEntities.Projectile {

    static void register() {
        EntityRegistry.registerModEntity(Blast.class, "ender_blast_projectile", 73, MobRewindSM.instance, 128, 1, true);
        EntityRegistry
            .registerModEntity(Big.class, "ender_blast_big_projectile", 74, MobRewindSM.instance, 128, 1, true);
        EntityRegistry
            .registerModEntity(Bullet.class, "ender_bullet_projectile", 75, MobRewindSM.instance, 128, 1, true);
        EntityRegistry.registerModEntity(Flame.class, "ender_flame_projectile", 76, MobRewindSM.instance, 128, 1, true);
    }

    protected EnderProjectile(World world) {
        super(world);
        float size = this instanceof Bullet ? .5F : .4F;
        setSize(size, size);
        isImmuneToFire = true;
    }

    void fire(Endorah source, float speed, float spread) {
        Vec3 dir = source.aim();
        if (dir.lengthVector() < .001) return;
        setPosition(source.posX, source.posY + source.getEyeHeight() - .1, source.posZ);
        setThrowableHeading(dir.xCoord, dir.yCoord, dir.zCoord, speed, spread);
        worldObj.spawnEntityInWorld(this);
    }

    @Override
    protected float getGravityVelocity() {
        return .05F;
    }

    @Override
    public void onUpdate() {
        if (!Config.endorah || ticksExisted >= (this instanceof Flame ? 60 : this instanceof Bullet ? 80 : 100)) {
            setDead();
            return;
        }
        super.onUpdate();
        if (isDead) return;
        if (worldObj.isRemote) {
            FloreParticles.endorah(this, false);
            return;
        }
        double radius = this instanceof Flame ? 2.5 : this instanceof Bullet ? 1 : 1.5;
        for (EntityLivingBase e : nearby(radius)) {
            if (e instanceof Endorah || !e.isEntityAlive()) continue;
            if (this instanceof Flame) {
                if (!Hits.damage(e, Voidfire.DAMAGE, 16)) continue;
                e.addPotionEffect(new PotionEffect(Config.voidfirePotionId, 160, 1));
                e.removePotionEffect(Potion.fireResistance.id);
            } else {
                impact(false);
                return;
            }
        }
    }

    private java.util.List<EntityLivingBase> nearby(double radius) {
        return worldObj.getEntitiesWithinAABB(
            EntityLivingBase.class,
            net.minecraft.util.AxisAlignedBB.getBoundingBox(
                posX - radius,
                posY - radius,
                posZ - radius,
                posX + radius,
                posY + radius,
                posZ + radius));
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote || hit.entityHit instanceof Endorah || isDead) return;
        if (hit.entityHit != null && !(hit.entityHit instanceof EntityLivingBase)) return;
        if (this instanceof Flame) {
            if (hit.entityHit != null) return;
            if (grief()) for (int x = hit.blockX - 1; x <= hit.blockX + 1; x++)
                for (int y = hit.blockY - 1; y <= hit.blockY + 1; y++)
                    for (int z = hit.blockZ - 1; z <= hit.blockZ + 1; z++)
                        if (worldObj.getBlock(x, y, z) == Blocks.end_stone && rand.nextBoolean())
                            worldObj.setBlock(x, y, z, Voidfire.HOT);
            setDead();
            return;
        }
        setPosition(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord);
        impact(hit.entityHit == null);
    }

    private boolean grief() {
        return worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing");
    }

    private void impact(boolean block) {
        boolean big = this instanceof Big;
        if (this instanceof Bullet) {
            for (EntityLivingBase target : nearby(block ? 1 : 2)) {
                if (target instanceof Endorah) continue;
                if (Hits.damage(target, Voidfire.DAMAGE, target.getDistanceSqToEntity(this) <= 1 ? 6 : 4))
                    target.removePotionEffect(Potion.fireResistance.id);
            }
        } else {
            for (EntityLivingBase target : nearby(block && !big ? 3 : 4)) {
                if (target instanceof Endorah) continue;
                int damage = block ? (big ? 50 : 30) : Combat.blocking(target) ? (big ? 40 : 25) : (big ? 80 : 50);
                target.attackEntityFrom(Voidfire.DAMAGE, damage);
            }
            worldObj.createExplosion(this, posX, posY, posZ, (big ? 3 : 2) + (block ? 1 : 0), grief());
        }
        worldObj.setEntityState(this, (byte) (block ? 54 : 53));
        setDead();
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == 53 || state == 54) {
            FloreParticles.endorah(this, true);
        } else super.handleHealthUpdate(state);
    }

    public static class Blast extends EnderProjectile {

        public Blast(World world) {
            super(world);
        }
    }

    public static final class Big extends Blast {

        public Big(World world) {
            super(world);
        }
    }

    public static final class Flame extends EnderProjectile {

        public Flame(World world) {
            super(world);
        }
    }

    public static final class Bullet extends EnderProjectile {

        public Bullet(World world) {
            super(world);
        }
    }
}
