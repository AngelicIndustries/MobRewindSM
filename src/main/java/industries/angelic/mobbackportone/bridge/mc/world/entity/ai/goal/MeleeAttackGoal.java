package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import java.util.EnumSet;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.PathEntity;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.entity.MobBridge;

/** 1.20's melee goal on 1.7.10 pathfinding, with the hooks converted subclasses override. */
@Mirrors("net/minecraft/world/entity/ai/goal/MeleeAttackGoal")
public class MeleeAttackGoal extends Goal {

    protected final EntityCreature mob;
    private final double speedModifier;
    private final boolean followingTargetEvenIfNotSeen;
    private PathEntity path;
    private int ticksUntilNextPathRecalculation;
    private int ticksUntilNextAttack;

    public MeleeAttackGoal(EntityCreature mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.followingTargetEvenIfNotSeen = followingTargetEvenIfNotSeen;
        this.m_7021_(EnumSet.of(GoalFlag.MOVE, GoalFlag.LOOK));
    }

    @Override
    public boolean m_8036_() {
        EntityLivingBase target = mob.getAttackTarget();
        if (target == null || !target.isEntityAlive()) return false;
        path = mob.getNavigator()
            .getPathToEntityLiving(target);
        return path != null || this.m_6639_(target) >= distanceSq(target);
    }

    @Override
    public boolean m_8045_() {
        EntityLivingBase target = mob.getAttackTarget();
        if (target == null || !target.isEntityAlive()) return false;
        if (!followingTargetEvenIfNotSeen) return !mob.getNavigator()
            .noPath();
        return mob.isWithinHomeDistance((int) target.posX, (int) target.posY, (int) target.posZ);
    }

    @Override
    public void m_8056_() {
        mob.getNavigator()
            .setPath(path, speedModifier);
        MobBridge.m_21561_(mob, true);
        ticksUntilNextPathRecalculation = 0;
        ticksUntilNextAttack = 0;
    }

    @Override
    public void m_8041_() {
        MobBridge.m_21561_(mob, false);
        mob.getNavigator()
            .clearPathEntity();
    }

    @Override
    public boolean m_183429_() {
        return true;
    }

    @Override
    public void m_8037_() {
        EntityLivingBase target = mob.getAttackTarget();
        if (target == null) return;
        mob.getLookHelper()
            .setLookPositionWithEntity(target, 30.0F, 30.0F);
        double distance = distanceSq(target);
        ticksUntilNextPathRecalculation = Math.max(ticksUntilNextPathRecalculation - 1, 0);
        if ((followingTargetEvenIfNotSeen || mob.getEntitySenses()
            .canSee(target)) && ticksUntilNextPathRecalculation <= 0) {
            ticksUntilNextPathRecalculation = 4 + mob.getRNG()
                .nextInt(7);
            if (distance > 1024.0) ticksUntilNextPathRecalculation += 10;
            else if (distance > 256.0) ticksUntilNextPathRecalculation += 5;
            if (!mob.getNavigator()
                .tryMoveToEntityLiving(target, speedModifier)) {
                ticksUntilNextPathRecalculation += 15;
            }
        }
        ticksUntilNextAttack = Math.max(ticksUntilNextAttack - 1, 0);
        this.m_6739_(target, distance);
    }

    /** checkAndPerformAttack(LivingEntity, double) */
    protected void m_6739_(EntityLivingBase target, double distanceSq) {
        if (distanceSq <= this.m_6639_(target) && ticksUntilNextAttack <= 0) {
            this.m_25563_();
            mob.swingItem();
            mob.attackEntityAsMob(target);
        }
    }

    /** resetAttackCooldown() */
    protected void m_25563_() {
        ticksUntilNextAttack = 20;
    }

    /** getAttackReachSqr(LivingEntity) */
    protected double m_6639_(EntityLivingBase target) {
        return mob.width * 2.0F * mob.width * 2.0F + target.width;
    }

    private double distanceSq(EntityLivingBase target) {
        return mob.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
    }
}
