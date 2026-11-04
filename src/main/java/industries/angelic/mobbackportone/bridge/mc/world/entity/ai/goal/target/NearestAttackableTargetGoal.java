package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.target;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.VanillaGoal;

/** 1.7.10's targeting needs a pathfinding mob; others never pick a target. */
@Mirrors("net/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal")
public class NearestAttackableTargetGoal extends VanillaGoal {

    private final EntityLiving mob;
    private final Class<? extends Entity> targetType;
    private final boolean mustSee;
    private final boolean mustReach;

    public NearestAttackableTargetGoal(EntityLiving mob, Class<?> targetType, boolean mustSee) {
        this(mob, targetType, mustSee, false);
    }

    @SuppressWarnings("unchecked")
    public NearestAttackableTargetGoal(EntityLiving mob, Class<?> targetType, boolean mustSee, boolean mustReach) {
        this.mob = mob;
        this.targetType = (Class<? extends Entity>) targetType;
        this.mustSee = mustSee;
        this.mustReach = mustReach;
    }

    @Override
    protected EntityAIBase createDelegate() {
        if (!(mob instanceof EntityCreature)) return null;
        return new EntityAINearestAttackableTarget((EntityCreature) mob, targetType, 10, mustSee, mustReach);
    }
}
