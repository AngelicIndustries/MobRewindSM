package industries.angelic.mobbackportone.bridge.runtime;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.bridge.annotation.Replaces;

/** Delayed server tasks, standing in for the converted mod's own queue, which needs its mod instance. */
public final class ServerWork {

    public static final ServerWork INSTANCE = new ServerWork();
    private static final List<Task> TASKS = new ArrayList<>();

    private ServerWork() {}

    @Replaces("net/mcreator/skarriermobs/SkarrierMobsMod.queueServerWork(ILjava/lang/Runnable;)V")
    public static void queue(int ticks, Runnable action) {
        synchronized (TASKS) {
            TASKS.add(new Task(ticks, action));
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        List<Runnable> due = new ArrayList<>();
        synchronized (TASKS) {
            for (Iterator<Task> it = TASKS.iterator(); it.hasNext();) {
                Task task = it.next();
                if (--task.ticks <= 0) {
                    due.add(task.action);
                    it.remove();
                }
            }
        }
        for (Runnable action : due) {
            try {
                action.run();
            } catch (RuntimeException e) {
                MobBackportOne.LOG.error("A delayed task from Skarrier Mobs failed", e);
            }
        }
    }

    private static final class Task {

        int ticks;
        final Runnable action;

        Task(int ticks, Runnable action) {
            this.ticks = ticks;
            this.action = action;
        }
    }
}
