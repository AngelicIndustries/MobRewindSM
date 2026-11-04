package industries.angelic.mobbackportone.bridge.mc.world.entity;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.World;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.core.BlockPos;
import industries.angelic.mobbackportone.bridge.mc.util.RandomSource;
import industries.angelic.mobbackportone.bridge.mc.world.level.levelgen.HeightmapTypes;

/** Spawn rules per entity type, checked by the bridge's bases when 1.7.10 asks whether a mob may spawn. */
@Mirrors("net/minecraft/world/entity/SpawnPlacements")
public final class SpawnPlacements {

    private static final Map<EntityType<?>, SpawnPredicate> PREDICATES = new HashMap<>();
    private static final Map<EntityType<?>, PlacementType> PLACEMENTS = new HashMap<>();

    private SpawnPlacements() {}

    /** register(EntityType, Type, Heightmap.Types, SpawnPredicate) */
    public static void m_21754_(EntityType<?> type, PlacementType placement, HeightmapTypes heightmap,
        SpawnPredicate predicate) {
        PREDICATES.put(type, predicate);
        PLACEMENTS.put(type, placement);
    }

    public static SpawnPredicate predicate(EntityType<?> type) {
        return PREDICATES.get(type);
    }

    public static PlacementType placement(EntityType<?> type) {
        return PLACEMENTS.getOrDefault(type, PlacementType.ON_GROUND);
    }

    @Mirrors("net/minecraft/world/entity/SpawnPlacements$SpawnPredicate")
    public interface SpawnPredicate {

        /** test(EntityType, ServerLevelAccessor, MobSpawnType, BlockPos, RandomSource) */
        boolean m_217080_(EntityType<?> type, World world, MobSpawnType reason, BlockPos pos, RandomSource random);
    }

    @Mirrors("net/minecraft/world/entity/SpawnPlacements$Type")
    public enum PlacementType {
        ON_GROUND,
        IN_WATER,
        NO_RESTRICTIONS,
        IN_LAVA
    }
}
