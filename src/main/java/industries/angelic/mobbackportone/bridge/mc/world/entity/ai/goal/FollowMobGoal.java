package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;

import net.minecraft.entity.EntityLiving;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** Tags along with nearby mobs of other kinds. */
@Mirrors("net/minecraft/world/entity/ai/goal/FollowMobGoal")
public class FollowMobGoal extends Goal {

    private final EntityLiving mob;
    private final double speedModifier;
    private final float stopDistance;
    private final float areaSize;
    private EntityLiving followingMob;
    private int timeToRecalcPath;

    public FollowMobGoal(EntityLiving mob, double speedModifier, float stopDistance, float areaSize) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.stopDistance = stopDistance;
        this.areaSize = areaSize;
        this.m_7021_(EnumSet.of(GoalFlag.MOVE, GoalFlag.LOOK));
    }

    @Override
    public boolean m_8036_() {
        List<?> nearby = mob.worldObj
            .getEntitiesWithinAABB(EntityLiving.class, mob.boundingBox.expand(areaSize, areaSize, areaSize));
        for (Object candidate : nearby) {
            EntityLiving other = (EntityLiving) candidate;
            if (other != mob && other.getClass() != mob.getClass() && !other.isInvisible()) {
                followingMob = other;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean m_8045_() {
        return followingMob != null && !mob.getNavigator()
            .noPath() && mob.getDistanceSqToEntity(followingMob) > stopDistance * stopDistance;
    }

    @Override
    public void m_8056_() {
        timeToRecalcPath = 0;
    }

    @Override
    public void m_8041_() {
        followingMob = null;
        mob.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void m_8037_() {
        if (followingMob == null || mob.getLeashed()) return;
        mob.getLookHelper()
            .setLookPositionWithEntity(followingMob, 10.0F, mob.getVerticalFaceSpeed());
        if (--timeToRecalcPath > 0) return;
        timeToRecalcPath = 10;
        if (mob.getDistanceSqToEntity(followingMob) > stopDistance * stopDistance) {
            mob.getNavigator()
                .tryMoveToEntityLiving(followingMob, speedModifier);
        } else {
            mob.getNavigator()
                .clearPathEntity();
        }
    }
}
