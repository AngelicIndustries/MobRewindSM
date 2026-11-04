package industries.angelic.mobbackportone.bridge.mc.network.syncher;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** How a synced value is stored in 1.7.10's DataWatcher, which only knows a few types. */
@Mirrors("net/minecraft/network/syncher/EntityDataSerializer")
public interface EntityDataSerializer<T> {

    Object toWatcher(T value);

    T fromWatcher(Object stored);
}
