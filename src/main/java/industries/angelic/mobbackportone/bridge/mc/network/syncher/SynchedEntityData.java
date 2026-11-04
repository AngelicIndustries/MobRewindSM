package industries.angelic.mobbackportone.bridge.mc.network.syncher;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.DataWatcher;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.mixins.early.minecraft.AccessorDataWatcher;

/**
 * A view of an entity's 1.7.10 DataWatcher. Converted entities get ids from {@link #FIRST_ID} up; the bridge's own
 * bases use the ids just below it.
 */
@Mirrors("net/minecraft/network/syncher/SynchedEntityData")
public class SynchedEntityData {

    /** Above everything 1.7.10's own living entities use. */
    public static final int FIRST_ID = 20;
    private static final Map<Class<?>, Integer> LAST_ID = new HashMap<>();

    private final DataWatcher watcher;

    public SynchedEntityData(DataWatcher watcher) {
        this.watcher = watcher;
    }

    /** defineId(Class, EntityDataSerializer), called from each entity class's static initializer */
    public static synchronized <T> EntityDataAccessor<T> m_135353_(Class<?> owner, EntityDataSerializer<T> serializer) {
        Integer last = LAST_ID.get(owner);
        if (last == null) {
            last = FIRST_ID - 1;
            for (Class<?> c = owner.getSuperclass(); c != null; c = c.getSuperclass()) {
                Integer inherited = LAST_ID.get(c);
                if (inherited != null) {
                    last = inherited;
                    break;
                }
            }
        }
        int id = last + 1;
        LAST_ID.put(owner, id);
        return new EntityDataAccessor<>(id, serializer);
    }

    /** define(EntityDataAccessor, Object) */
    public <T> void m_135372_(EntityDataAccessor<T> accessor, T value) {
        watcher.addObject(
            accessor.m_135015_(),
            accessor.m_135016_()
                .toWatcher(value));
    }

    /** get(EntityDataAccessor) */
    public <T> T m_135370_(EntityDataAccessor<T> accessor) {
        return accessor.m_135016_()
            .fromWatcher(
                ((AccessorDataWatcher) watcher).mobbackportone$getWatchedObject(accessor.m_135015_())
                    .getObject());
    }

    /** set(EntityDataAccessor, Object) */
    public <T> void m_135381_(EntityDataAccessor<T> accessor, T value) {
        watcher.updateObject(
            accessor.m_135015_(),
            accessor.m_135016_()
                .toWatcher(value));
    }
}
