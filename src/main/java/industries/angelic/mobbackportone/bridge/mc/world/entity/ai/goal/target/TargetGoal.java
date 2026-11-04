package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.target;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.MathHelper;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.entity.LivingEntityBridge;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.Goal;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.targeting.TargetingConditions;

/**
 * 1.20's base for goals that choose the mob's target, ported rather than mapped onto 1.7.10's EntityAITarget, which
 * follows different rules: it also checks reach when looking for a target and keeps a failed check for 10 to 14 looks.
 */
@Mirrors("net/minecraft/world/entity/ai/goal/target/TargetGoal")
public abstract class TargetGoal extends Goal {

    /** mob */
    protected final EntityLiving f_26135_;
    /** mustSee */
    protected final boolean f_26136_;
    private final boolean mustReach;
    private int reachCache;
    private int reachCacheTime;
    private int unseenTicks;
    /** targetMob */
    protected EntityLivingBase f_26137_;
    /** unseenMemoryTicks */
    protected int f_26138_ = 60;

    public TargetGoal(EntityLiving mob, boolean mustSee) {
        this(mob, mustSee, false);
    }

    public TargetGoal(EntityLiving mob, boolean mustSee, boolean mustReach) {
        this.f_26135_ = mob;
        this.f_26136_ = mustSee;
        this.mustReach = mustReach;
    }

    /** canContinueToUse() */
    @Override
    public boolean m_8045_() {
        EntityLivingBase target = f_26135_.getAttackTarget();
        if (target == null) target = f_26137_;
        if (target == null) return false;
        if (!LivingEntityBridge.m_6779_(f_26135_, target)) return false;
        Team team = f_26135_.getTeam();
        if (team != null && target.getTeam() == team) return false;
        double distance = m_7623_();
        if (f_26135_.getDistanceSqToEntity(target) > distance * distance) return false;
        if (f_26136_) {
            if (f_26135_.getEntitySenses()
                .canSee(target)) unseenTicks = 0;
            else if (++unseenTicks > m_186073_(f_26138_)) return false;
        }
        f_26135_.setAttackTarget(target);
        return true;
    }

    /** getFollowDistance() */
    protected double m_7623_() {
        return f_26135_.getEntityAttribute(SharedMonsterAttributes.followRange)
            .getAttributeValue();
    }

    /** start() */
    @Override
    public void m_8056_() {
        reachCache = 0;
        reachCacheTime = 0;
        unseenTicks = 0;
    }

    /** stop() */
    @Override
    public void m_8041_() {
        f_26135_.setAttackTarget(null);
        f_26137_ = null;
    }

    /** canAttack(LivingEntity, TargetingConditions) */
    protected boolean m_26150_(EntityLivingBase target, TargetingConditions conditions) {
        if (target == null || !conditions.m_26885_(f_26135_, target)) return false;
        // 1.7.10 only gives pathfinding mobs a home to stay near
        if (f_26135_ instanceof EntityCreature && !((EntityCreature) f_26135_).isWithinHomeDistance(
            MathHelper.floor_double(target.posX),
            MathHelper.floor_double(target.posY),
            MathHelper.floor_double(target.posZ))) {
            return false;
        }
        if (mustReach) {
            if (--reachCacheTime <= 0) reachCache = 0;
            if (reachCache == 0) reachCache = canReach(target) ? 1 : 2;
            if (reachCache == 2) return false;
        }
        return true;
    }

    private boolean canReach(EntityLivingBase target) {
        reachCacheTime = m_186073_(
            10 + f_26135_.getRNG()
                .nextInt(5));
        PathEntity path = f_26135_.getNavigator()
            .getPathToEntityLiving(target);
        if (path == null) return false;
        PathPoint end = path.getFinalPathPoint();
        if (end == null) return false;
        int dx = end.xCoord - MathHelper.floor_double(target.posX);
        int dz = end.zCoord - MathHelper.floor_double(target.posZ);
        return dx * dx + dz * dz <= 2.25;
    }

    /** setUnseenMemoryTicks(int) */
    public TargetGoal m_26146_(int ticks) {
        this.f_26138_ = ticks;
        return this;
    }
}
