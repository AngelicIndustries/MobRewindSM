package industries.angelic.mobbackportone.bridge.forge.eventbus;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** Forge 1.20's event bus. The runtime posts converted events itself, so registering is a no-op. */
@Mirrors("net/minecraftforge/eventbus/api/IEventBus")
public interface IEventBus {

    void register(Object target);
}
