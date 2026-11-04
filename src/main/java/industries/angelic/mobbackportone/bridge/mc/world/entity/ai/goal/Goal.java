package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import java.util.EnumSet;

import net.minecraft.entity.ai.EntityAIBase;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/**
 * A 1.20 AI goal, run by 1.7.10's task list through {@link #asTask()}. 1.20 re-checks and ticks running goals every
 * other tick, unless they ask for every tick, and measures their delays in those checks; the task does the same.
 * 1.7.10 still decides when to start a goal, every third tick.
 */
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

    /** reducedTickDelay(int): a delay in ticks as a number of every-other-tick checks */
    protected static int m_186073_(int ticks) {
        return -Math.floorDiv(-ticks, 2);
    }

    /** adjustedTickDelay(int) */
    protected int m_183277_(int ticks) {
        return this.m_183429_() ? ticks : m_186073_(ticks);
    }

    /** Whether the task follows 1.20's every-other-tick timing; 1.7.10's own tasks keep theirs. */
    protected boolean modernTiming() {
        return true;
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

        /** 1.7.10 asks every tick; 1.20 every other tick. */
        private int continueChecks;
        private int ticks;

        Task() {
            setMutexBits(mutexBits());
        }

        @Override
        public boolean shouldExecute() {
            return m_8036_();
        }

        @Override
        public boolean continueExecuting() {
            if (modernTiming() && (continueChecks++ & 1) == 0) return true;
            return m_8045_();
        }

        @Override
        public boolean isInterruptible() {
            return m_6767_();
        }

        @Override
        public void startExecuting() {
            // Like 1.20: ticked right after starting, first re-checked two ticks later
            continueChecks = 0;
            ticks = 0;
            m_8056_();
        }

        @Override
        public void resetTask() {
            m_8041_();
        }

        @Override
        public void updateTask() {
            if (!modernTiming() || m_183429_() || (ticks++ & 1) == 0) m_8037_();
        }
    }
}
