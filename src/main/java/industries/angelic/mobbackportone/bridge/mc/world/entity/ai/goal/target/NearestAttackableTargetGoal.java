package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.target;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.GoalFlag;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.targeting.TargetingConditions;

/**
 * 1.20's goal for targeting the nearest suitable entity, ported. It only needs to see the target: unlike 1.7.10's
 * EntityAINearestAttackableTarget it never checks reach when looking, whatever mustReach says.
 */
@Mirrors("net/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal")
public class NearestAttackableTargetGoal extends TargetGoal {

    /** targetType */
    protected final Class<?> f_26048_;
    /** randomInterval */
    protected final int f_26049_;
    /** target */
    protected EntityLivingBase f_26050_;
    /** targetConditions */
    protected TargetingConditions f_26051_;

    public NearestAttackableTargetGoal(EntityLiving mob, Class<?> targetType, boolean mustSee) {
        this(mob, targetType, 10, mustSee, false, null);
    }

    public NearestAttackableTargetGoal(EntityLiving mob, Class<?> targetType, boolean mustSee,
        Predicate<EntityLivingBase> selector) {
        this(mob, targetType, 10, mustSee, false, selector);
    }

    public NearestAttackableTargetGoal(EntityLiving mob, Class<?> targetType, boolean mustSee, boolean mustReach) {
        this(mob, targetType, 10, mustSee, mustReach, null);
    }

    public NearestAttackableTargetGoal(EntityLiving mob, Class<?> targetType, int randomInterval, boolean mustSee,
        boolean mustReach, Predicate<EntityLivingBase> selector) {
        super(mob, mustSee, mustReach);
        this.f_26048_ = targetType;
        this.f_26049_ = m_186073_(randomInterval);
        this.m_7021_(EnumSet.of(GoalFlag.TARGET));
        this.f_26051_ = TargetingConditions.m_148352_()
            .m_26883_(this.m_7623_())
            .m_26888_(selector);
    }

    /** canUse() */
    @Override
    public boolean m_8036_() {
        if (f_26049_ > 0 && f_26135_.getRNG()
            .nextInt(f_26049_) != 0) return false;
        this.m_26073_();
        return f_26050_ != null;
    }

    /** getTargetSearchArea(double) */
    protected AxisAlignedBB m_7255_(double distance) {
        return f_26135_.boundingBox.expand(distance, 4.0, distance);
    }

    /** findTarget() */
    protected void m_26073_() {
        double x = f_26135_.posX;
        double y = f_26135_.posY + f_26135_.getEyeHeight();
        double z = f_26135_.posZ;
        AxisAlignedBB area;
        if (f_26048_ == EntityPlayer.class || f_26048_ == EntityPlayerMP.class) {
            // 1.20 looks through every player; the range test below needs nothing outside this box
            double range = Math.max(m_7623_(), 2.0);
            area = f_26135_.boundingBox.expand(range, range, range);
        } else {
            area = m_7255_(m_7623_());
        }
        f_26050_ = null;
        double nearest = -1.0;
        for (Object object : (List<?>) f_26135_.worldObj.getEntitiesWithinAABB(f_26048_, area)) {
            if (!(object instanceof EntityLivingBase)) continue;
            EntityLivingBase candidate = (EntityLivingBase) object;
            if (!f_26051_.m_26885_(f_26135_, candidate)) continue;
            double distance = candidate.getDistanceSq(x, y, z);
            if (nearest == -1.0 || distance < nearest) {
                nearest = distance;
                f_26050_ = candidate;
            }
        }
    }

    /** start() */
    @Override
    public void m_8056_() {
        f_26135_.setAttackTarget(f_26050_);
        super.m_8056_();
    }

    /** setTarget(LivingEntity) */
    public void m_26070_(EntityLivingBase target) {
        this.f_26050_ = target;
    }
}
