package industries.angelic.mobbackportone.bridge.runtime;

import java.util.HashMap;
import java.util.Map;

import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityType;

/** The registered type of each converted entity class, for the (World) constructor 1.7.10 calls. */
public final class EntityTypes {

    private static final Map<Class<?>, EntityType<?>> BY_CLASS = new HashMap<>();

    private EntityTypes() {}

    public static void put(Class<?> entityClass, EntityType<?> type) {
        BY_CLASS.put(entityClass, type);
    }

    public static EntityType<?> forClass(Class<?> entityClass) {
        EntityType<?> type = BY_CLASS.get(entityClass);
        if (type == null) throw new IllegalStateException(entityClass.getName() + " isn't registered");
        return type;
    }
}
