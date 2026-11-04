package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import net.minecraft.entity.EntityCreature;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** Wandering, but only while in water. */
@Mirrors("net/minecraft/world/entity/ai/goal/RandomSwimmingGoal")
public class RandomSwimmingGoal extends RandomStrollGoal {

    public RandomSwimmingGoal(EntityCreature mob, double speed, int interval) {
        super(mob, speed, interval);
    }

    @Override
    public boolean m_8036_() {
        return mob.isInWater() && super.m_8036_();
    }
}
