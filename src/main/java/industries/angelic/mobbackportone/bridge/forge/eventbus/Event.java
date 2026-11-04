package industries.angelic.mobbackportone.bridge.forge.eventbus;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** Forge 1.20's event base, for the mirrors the runtime hands converted subscribers. */
@Mirrors("net/minecraftforge/eventbus/api/Event")
public class Event {

    private boolean canceled;

    public boolean isCancelable() {
        return false;
    }

    public boolean isCanceled() {
        return canceled;
    }

    public void setCanceled(boolean canceled) {
        if (isCancelable()) this.canceled = canceled;
    }
}
