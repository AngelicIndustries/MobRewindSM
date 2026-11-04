package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.target;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal.VanillaGoal;

@Mirrors("net/minecraft/world/entity/ai/goal/target/HurtByTargetGoal")
public class HurtByTargetGoal extends VanillaGoal {

    private final EntityCreature mob;
    private boolean alertOthers;

    public HurtByTargetGoal(EntityCreature mob, Class<?>... toIgnoreDamage) {
        this.mob = mob;
    }

    /** setAlertOthers(Class...) */
    public HurtByTargetGoal m_26044_(Class<?>... toIgnoreAlert) {
        this.alertOthers = true;
        return this;
    }

    @Override
    protected EntityAIBase createDelegate() {
        return new EntityAIHurtByTarget(mob, alertOthers);
    }
}
