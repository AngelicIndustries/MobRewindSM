package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIWander;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** 1.7.10's wander task already picks a spot about once every 120 ticks, 1.20's default interval. */
@Mirrors("net/minecraft/world/entity/ai/goal/RandomStrollGoal")
public class RandomStrollGoal extends VanillaGoal {

    protected final EntityCreature mob;
    private final double speed;

    public RandomStrollGoal(EntityCreature mob, double speed) {
        this(mob, speed, 120);
    }

    public RandomStrollGoal(EntityCreature mob, double speed, int interval) {
        this.mob = mob;
        this.speed = speed;
    }

    @Override
    protected EntityAIBase createDelegate() {
        return new EntityAIWander(mob, speed);
    }
}
