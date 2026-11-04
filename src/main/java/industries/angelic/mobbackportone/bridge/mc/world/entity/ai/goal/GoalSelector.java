package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** A view of one of an entity's 1.7.10 task lists. */
@Mirrors("net/minecraft/world/entity/ai/goal/GoalSelector")
public class GoalSelector {

    private final EntityLiving owner;
    private final EntityAITasks tasks;

    public GoalSelector(EntityLiving owner, EntityAITasks tasks) {
        this.owner = owner;
        this.tasks = tasks;
    }

    /** addGoal(int, Goal) */
    public void m_25352_(int priority, Goal goal) {
        tasks.addTask(priority, goal.asTask());
    }

    /** removeGoal(Goal) */
    public void m_25363_(Goal goal) {
        tasks.removeTask(goal.asTask());
    }
}
