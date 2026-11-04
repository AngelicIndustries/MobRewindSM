package industries.angelic.mobbackportone.bridge.mc.world.entity;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(
    value = "net/minecraft/world/entity/PathfinderMob",
    target = "net/minecraft/entity/EntityCreature",
    parent = "net/minecraft/world/entity/Mob")
public final class PathfinderMobBridge {

    private PathfinderMobBridge() {}
}
