package industries.angelic.mobrewindsm.common.endorah;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;

import industries.angelic.behavioral.compat.modern.Controls;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;

final class Combat {

    enum Action {

        IDLE("idle", 0),
        BIRTH("birth", 30),
        PULSE("pulse", 110),
        CHARGE("idle", 100),
        ROAR("roar", 40),
        MAIN_BITE("bite", 80),
        BITE("bite", 70),
        RELEASE("jaw_release", 10),
        BIG_RELEASE("jaw_release", 20),
        BLAST("blast", 51),
        BIG_BLAST("blast_shoot", 70),
        FIRE("fire_breath", 120),
        VOLLEY("rapid_fire", 200),
        FLYING_FIRE("fire_breath", 80),
        FLYING_BLAST("blast_shoot", 50),
        FLYING_VOLLEY("rapid_fire", 100),
        LUNGE("bite", 70),
        RAPID("rapid_biting", 120),
        CHOMP("bite", 160);

        final String clip;
        final int length;

        Action(String clip, int length) {
            this.clip = clip;
            this.length = length;
        }
    }

    private Combat() {}

    static boolean steer(Endorah mob, Controls.MoveControl moves) {
        Vec3 dir = mob.aim();
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.xCoord, dir.zCoord));
        if (mob.action() == Action.LUNGE && mob.elapsed < 46) {
            moves.launch(0, .04, 0, yaw);
            return true;
        }
        double speed;
        if (mob.attached()) speed = 0;
        else if (mob instanceof Body) speed = mob.action() == Action.CHARGE ? .2 : .04;
        else if (mob instanceof Endorah.Jaws) speed = mob instanceof Endorah.BigJaws ? .32 : .22;
        else if (mob.action() == Action.RAPID) speed = .18;
        else if (mob.action() == Action.CHOMP) speed = .21;
        else if (mob instanceof Endorah.FlyingRanged && mob.action() != Action.IDLE) speed = 0;
        else return false;
        moves.launch(dir.xCoord * speed, dir.yCoord * speed, dir.zCoord * speed, yaw);
        return true;
    }

    static void tick(Endorah mob, WorldServer world) {
        if (mob instanceof Endorah.Jaws jaws) {
            boolean big = jaws instanceof Endorah.BigJaws;
            if (++mob.timer >= (big ? 400 : 300)) {
                mob.setDead();
                return;
            }
            if (mob.timer % 14 == 1 || mob.timer % 14 == 9) {
                bite(mob, big ? 2.5 : 2, big ? 30 : 20, big ? 10 : 6);
                mob.playSound(ModernSound.AMETHYST_FALL.id, big ? 5 : 4, big ? .4F : .5F);
            }
            return;
        }
        EntityLivingBase target = mob.getAttackTarget();
        boolean live = target != null && target.isEntityAlive() && !(target instanceof Endorah);
        if (mob.action() == Action.IDLE || mob.action() == Action.BIRTH) {
            int interval = mob instanceof Body ? 400
                : mob instanceof Endorah.Melee || mob instanceof Endorah.FlyingMelee
                    || mob instanceof Endorah.FlyingRanged ? 80 : 100;
            if (++mob.timer == interval && live) {
                Action next = choose(mob, target);
                if (next != Action.IDLE) mob.start(next);
            }
            if (mob.timer >= (mob.main() ? 180 : interval)) mob.timer = 0;
            if (mob.action() == Action.IDLE) return;
            if (mob.action() == Action.BIRTH) {
                if (++mob.elapsed >= 30) {
                    int timer = mob.timer;
                    mob.start(Action.IDLE);
                    mob.timer = timer;
                }
                return;
            }
        }
        if (!live) {
            mob.start(Action.IDLE);
            return;
        }
        int t = ++mob.elapsed;
        switch (mob.action()) {
            case PULSE -> {
                if (t == 89) Pulse.cast(mob, world);
            }
            case CHARGE -> world.func_147487_a(
                "portal",
                mob.posX,
                mob.posY + mob.height * .5,
                mob.posZ,
                3,
                mob.width * .5,
                mob.height * .5,
                mob.width * .5,
                .08);
            case BITE, MAIN_BITE -> {
                if (t == (mob.main() ? 64 : 57)) strike(mob, false);
            }
            case BIG_RELEASE, RELEASE -> {
                if (t == (mob.main() ? 14 : 5)) release(mob);
            }
            case ROAR -> {
                if (t == 16) mob.playSound(ModernSound.DRAGON_ROAR.id, 3, .5F);
            }
            case BIG_BLAST -> {
                if (t == 60) blast(mob, 1, true);
            }
            case BLAST -> {
                if (t == (mob.free() ? 44 : 45)) blast(mob, mob.free() ? .8F : 1.2F, false);
            }
            case FLYING_BLAST -> {
                if (t == 40) {
                    blast(mob, 1, false);
                    int count = 6 + world.rand.nextInt(3);
                    for (int i = 0; i < count; i++) new EnderProjectile.Bullet(world).fire(mob, 2.2F, 14);
                }
            }
            case VOLLEY, FLYING_VOLLEY -> {
                if (mob.free() ? t >= 47 && t < 97 && (t - 47) % 5 == 0 : t >= 47 && t < 156 && (t - 47) % 3 == 0) {
                    new EnderProjectile.Bullet(world).fire(mob, 2, mob.free() ? 10 : 5);
                    mob.playSound(ModernSound.DRAGON_SHOOT.id, 3, 1);
                }
            }
            case FIRE, FLYING_FIRE -> {
                int first = mob.free() ? 43 : 47;
                if (mob.free()) mob.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 2));
                if (t >= first && t < (mob.free() ? 76 : 114) && (t - first) % 3 == 0) {
                    new EnderProjectile.Flame(world).fire(mob, 1, 2);
                    mob.playSound(ModernSound.DRAGON_SHOOT.id, 3, .6F);
                }
            }
            case CHOMP -> {
                if (t % 15 == 4 || t % 15 == 14) {
                    bite(mob, 3.5, 32, 32);
                    mob.playSound(ModernSound.FANGS.id, 1, .2F);
                }
            }
            case RAPID -> {
                if (t % 11 == 2 || t % 11 == 10) {
                    bite(mob, 3, 24, 6);
                    mob.playSound(ModernSound.FANGS.id, .6F, .2F);
                }
            }
            case LUNGE -> {
                if (t == 56) {
                    Vec3 dir = mob.aim();
                    mob.addVelocity(dir.xCoord * 4, dir.yCoord * 4, dir.zCoord * 4);
                    mob.playSound(ModernSound.WEB_PULL.id, 2, .25F);
                    mob.playSound(ModernSound.FANGS.id, 2, .5F);
                }
                if (t >= 44 && t < 60) strike(mob, true);
            }
            default -> {}
        }
        if (t >= mob.action().length) mob.start(Action.IDLE);
    }

    private static boolean close(Endorah mob, EntityLivingBase target, double radius) {
        return mob.area(radius)
            .intersectsWith(target.boundingBox);
    }

    private static Action choose(Endorah mob, EntityLivingBase target) {
        if (mob instanceof Body) return close(mob, target, 18) ? Action.PULSE : Action.CHARGE;
        if (mob instanceof Endorah.Melee) return close(mob, target, 10) ? Action.BITE
            : mob.getRNG()
                .nextBoolean() ? Action.RELEASE : Action.IDLE;
        if (mob instanceof Endorah.Ranged) return close(mob, target, 8) ? Action.IDLE
            : mob.getRNG()
                .nextBoolean() ? Action.BLAST : Action.VOLLEY;
        if (mob instanceof Endorah.FlyingMelee) return close(mob, target, 10) ? Action.RAPID : Action.LUNGE;
        if (mob instanceof Endorah.FlyingRanged) return mob.getRNG()
            .nextBoolean() ? Action.FLYING_VOLLEY : Action.BLAST;
        if (mob instanceof Endorah.FlyingMain) {
            if (close(mob, target, 12)) return mob.getRNG()
                .nextFloat() < .65F ? Action.CHOMP : Action.FLYING_FIRE;
            return close(mob, target, 16) && mob.getRNG()
                .nextBoolean() ? Action.FLYING_FIRE : Action.FLYING_BLAST;
        }
        boolean melee = mob.body.alive(1), ranged = mob.body.alive(2);
        Action result = Action.IDLE;
        if (!melee) {
            if (close(mob, target, 12)) result = Action.MAIN_BITE;
            else if (mob.getRNG()
                .nextBoolean()) result = Action.BIG_RELEASE;
        }
        if (!ranged) {
            if (!close(mob, target, 16)) result = Action.BIG_BLAST;
            else if (mob.getRNG()
                .nextBoolean()) result = Action.FIRE;
        }
        if (result != Action.IDLE) return result;
        if (melee) return Action.ROAR;
        return mob.getRNG()
            .nextFloat() < .7F ? Action.BIG_RELEASE : Action.IDLE;
    }

    private static void blast(Endorah mob, float speed, boolean big) {
        EnderProjectile projectile = big ? new EnderProjectile.Big(mob.worldObj)
            : new EnderProjectile.Blast(mob.worldObj);
        projectile.fire(mob, speed, 0);
        mob.playSound(ModernSound.DRAGON_SHOOT.id, 3, big || mob.main() ? .4F : .5F);
    }

    private static void release(Endorah mob) {
        Endorah.Jaws jaws = mob.main() ? new Endorah.BigJaws(mob.worldObj) : new Endorah.Jaws(mob.worldObj);
        jaws.setLocationAndAngles(
            mob.posX,
            mob.posY + (mob.main() ? 6 : 5),
            mob.posZ,
            mob.rotationYawHead,
            mob.rotationPitch);
        jaws.setAttackTarget(mob.getAttackTarget());
        Vec3 dir = mob.aim();
        jaws.addVelocity(dir.xCoord * .2, dir.yCoord * .2, dir.zCoord * .2);
        mob.worldObj.spawnEntityInWorld(jaws);
        mob.playSound(ModernSound.AMETHYST_CLUSTER.id, 3, mob.main() ? .5F : .75F);
    }

    static boolean blocking(EntityLivingBase target) {
        return target instanceof EntityPlayer player && player.isBlocking();
    }

    private static void bite(Endorah mob, double radius, float damage, float blocked) {
        for (EntityLivingBase victim : mob.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, mob.area(radius))) {
            if (!(victim instanceof Endorah))
                victim.attackEntityFrom(DamageSource.causeMobDamage(mob), blocking(victim) ? blocked : damage);
        }
    }

    private static void strike(Endorah mob, boolean lunge) {
        Vec3 dir = mob.aim();
        Set<EntityLivingBase> victims = new HashSet<>();
        double radius = lunge ? 1.5 : 3;
        int steps = lunge ? 3 : mob.main() ? 20 : 15;
        boolean feed = false;
        for (int i = 0; i < steps; i++) {
            double distance = lunge ? .5 + i * 1.3 : 1 + i;
            double x = mob.posX + distance * dir.xCoord, y = mob.posY + distance * dir.yCoord + (lunge ? 1 : 2),
                z = mob.posZ + distance * dir.zCoord;
            AxisAlignedBB box = AxisAlignedBB
                .getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
            for (EntityLivingBase victim : mob.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
                if (victim instanceof Endorah || !victim.isEntityAlive() || !victims.add(victim)) continue;
                boolean block = blocking(victim);
                float damage = lunge ? (block ? 8 : 50) : mob.main() ? (block ? 25 : 70) : (block ? 12 : 60);
                if (!Hits.damage(victim, DamageSource.causeMobDamage(mob), damage)) continue;
                if (lunge) victim.addVelocity(.05 * dir.xCoord, .05 * dir.yCoord, .05 * dir.zCoord);
                else if (block && victim instanceof EntityPlayer p) BlockCooldown.interrupt(p, 200);
                else if (!block) feed = true;
            }
        }
        if (lunge) return;
        if (feed && mob.body != null) mob.body.regenerate(mob.main() ? 60 : 100, mob.main() ? 2 : 4);
        mob.playSound(ModernSound.DRAGON_ROAR.id, 3, mob.main() ? .5F : .75F);
        mob.playSound(ModernSound.FANGS.id, 3, mob.main() ? .4F : .5F);
    }
}
