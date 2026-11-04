package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import java.util.EnumSet;

import net.minecraft.entity.ai.EntityAIBase;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** A 1.20 AI goal, run by 1.7.10's task list through {@link #asTask()}. */
@Mirrors("net/minecraft/world/entity/ai/goal/Goal")
public abstract class Goal {

    private final EnumSet<GoalFlag> flags = EnumSet.noneOf(GoalFlag.class);
    private Task task;

    /** canUse() */
    public abstract boolean m_8036_();

    /** canContinueToUse() */
    public boolean m_8045_() {
        return this.m_8036_();
    }

    /** isInterruptable() */
    public boolean m_6767_() {
        return true;
    }

    /** start() */
    public void m_8056_() {}

    /** stop() */
    public void m_8041_() {}

    /** requiresUpdateEveryTick() */
    public boolean m_183429_() {
        return false;
    }

    /** tick() */
    public void m_8037_() {}

    /** setFlags(EnumSet) */
    public void m_7021_(EnumSet<GoalFlag> flags) {
        this.flags.clear();
        this.flags.addAll(flags);
        if (task != null) task.setMutexBits(mutexBits());
    }

    /** getFlags() */
    public EnumSet<GoalFlag> m_7684_() {
        return flags;
    }

    protected int mutexBits() {
        int bits = 0;
        for (GoalFlag flag : flags) bits |= flag.mutexBit;
        return bits;
    }

    public EntityAIBase asTask() {
        if (task == null) task = new Task();
        return task;
    }

    private final class Task extends EntityAIBase {

        Task() {
            setMutexBits(mutexBits());
        }

        @Override
        public boolean shouldExecute() {
            return m_8036_();
        }

        @Override
        public boolean continueExecuting() {
            return m_8045_();
        }

        @Override
        public boolean isInterruptible() {
            return m_6767_();
        }

        @Override
        public void startExecuting() {
            m_8056_();
        }

        @Override
        public void resetTask() {
            m_8041_();
        }

        @Override
        public void updateTask() {
            m_8037_();
        }
    }
}
