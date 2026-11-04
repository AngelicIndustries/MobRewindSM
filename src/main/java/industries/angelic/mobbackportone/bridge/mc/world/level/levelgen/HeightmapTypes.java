package industries.angelic.mobbackportone.bridge.mc.world.level.levelgen;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/level/levelgen/Heightmap$Types")
public enum HeightmapTypes {
    WORLD_SURFACE_WG,
    WORLD_SURFACE,
    OCEAN_FLOOR_WG,
    OCEAN_FLOOR,
    MOTION_BLOCKING,
    MOTION_BLOCKING_NO_LEAVES
}
