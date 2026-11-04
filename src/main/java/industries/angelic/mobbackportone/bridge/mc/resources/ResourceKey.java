package industries.angelic.mobbackportone.bridge.mc.resources;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/resources/ResourceKey")
public final class ResourceKey<T> {

    private final ResourceLocation registry;
    private final ResourceLocation location;

    private ResourceKey(ResourceLocation registry, ResourceLocation location) {
        this.registry = registry;
        this.location = location;
    }

    /** create(ResourceKey registry, ResourceLocation) */
    public static <T> ResourceKey<T> m_135785_(ResourceKey<?> registry, ResourceLocation location) {
        return new ResourceKey<>(registry == null ? null : registry.location, location);
    }

    public static <T> ResourceKey<T> of(String registry, String location) {
        return new ResourceKey<>(new ResourceLocation(registry), new ResourceLocation(location));
    }

    /** location() */
    public ResourceLocation m_135782_() {
        return location;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ResourceKey && location.equals(((ResourceKey<?>) other).location)
            && String.valueOf(registry)
                .equals(String.valueOf(((ResourceKey<?>) other).registry));
    }

    @Override
    public int hashCode() {
        return location.hashCode();
    }

    @Override
    public String toString() {
        return "ResourceKey[" + registry + " / " + location + "]";
    }
}
