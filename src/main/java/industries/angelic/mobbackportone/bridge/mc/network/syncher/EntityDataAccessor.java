package industries.angelic.mobbackportone.bridge.mc.network.syncher;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/network/syncher/EntityDataAccessor")
public class EntityDataAccessor<T> {

    private final int id;
    private final EntityDataSerializer<T> serializer;

    public EntityDataAccessor(int id, EntityDataSerializer<T> serializer) {
        this.id = id;
        this.serializer = serializer;
    }

    /** getId() */
    public int m_135015_() {
        return id;
    }

    /** getSerializer() */
    public EntityDataSerializer<T> m_135016_() {
        return serializer;
    }
}
