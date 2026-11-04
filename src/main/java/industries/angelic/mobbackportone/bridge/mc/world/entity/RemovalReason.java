package industries.angelic.mobbackportone.bridge.mc.world.entity;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/Entity$RemovalReason")
public enum RemovalReason {
    KILLED,
    DISCARDED,
    UNLOADED_TO_CHUNK,
    UNLOADED_WITH_PLAYER,
    CHANGED_DIMENSION
}
