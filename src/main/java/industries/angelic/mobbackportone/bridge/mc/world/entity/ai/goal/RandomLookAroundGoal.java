package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/ai/goal/RandomLookAroundGoal")
public class RandomLookAroundGoal extends VanillaGoal {

    private final EntityLiving mob;

    public RandomLookAroundGoal(EntityLiving mob) {
        this.mob = mob;
    }

    @Override
    protected EntityAIBase createDelegate() {
        return new EntityAILookIdle(mob);
    }
}
