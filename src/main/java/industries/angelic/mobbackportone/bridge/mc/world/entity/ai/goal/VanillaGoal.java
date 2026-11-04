package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.goal;

import net.minecraft.entity.ai.EntityAIBase;

/** A 1.20 goal that 1.7.10 already has a task for. The task is created on first use. */
public abstract class VanillaGoal extends Goal {

    private EntityAIBase delegate;

    protected abstract EntityAIBase createDelegate();

    protected final EntityAIBase delegate() {
        if (delegate == null) delegate = createDelegate();
        return delegate;
    }

    @Override
    protected boolean modernTiming() {
        return false;
    }

    @Override
    protected int mutexBits() {
        return delegate() == null ? super.mutexBits() : delegate().getMutexBits();
    }

    @Override
    public boolean m_8036_() {
        return delegate() != null && delegate().shouldExecute();
    }

    @Override
    public boolean m_8045_() {
        return delegate() != null && delegate().continueExecuting();
    }

    @Override
    public boolean m_6767_() {
        return delegate() == null || delegate().isInterruptible();
    }

    @Override
    public void m_8056_() {
        if (delegate() != null) delegate().startExecuting();
    }

    @Override
    public void m_8041_() {
        if (delegate() != null) delegate().resetTask();
    }

    @Override
    public void m_8037_() {
        if (delegate() != null) delegate().updateTask();
    }
}
