package industries.angelic.mobbackportone.bridge.forge.registries;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

/** A registry of 1.20-side objects, filled as the runtime registers converted content. */
public class ForgeRegistry<V> implements IForgeRegistry<V> {

    public final String name;
    private final Map<String, V> byKey = new ConcurrentHashMap<>();
    private final Map<V, ResourceLocation> keys = new ConcurrentHashMap<>();

    public ForgeRegistry(String name) {
        this.name = name;
    }

    public void put(ResourceLocation key, V value) {
        byKey.put(key.toString(), value);
        keys.put(value, key);
    }

    @Override
    public V getValue(ResourceLocation key) {
        return byKey.get(key.toString());
    }

    @Override
    public ResourceLocation getKey(V value) {
        return keys.get(value);
    }

    @Override
    public boolean containsKey(ResourceLocation key) {
        return byKey.containsKey(key.toString());
    }

    @Override
    public String toString() {
        return "ForgeRegistry[" + name + "]";
    }
}
