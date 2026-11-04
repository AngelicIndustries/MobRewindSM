package industries.angelic.mobbackportone.bridge.forge.registries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.forge.eventbus.IEventBus;
import industries.angelic.mobbackportone.bridge.mc.resources.ResourceKey;

/** Collects a converted registry class's entries; the runtime decides which ones 1.7.10 gets. */
@Mirrors("net/minecraftforge/registries/DeferredRegister")
public class DeferredRegister<T> {

    private static final List<DeferredRegister<?>> ALL = new ArrayList<>();

    public final IForgeRegistry<T> registry;
    public final String namespace;
    private final List<RegistryObject<T>> entries = new ArrayList<>();

    private DeferredRegister(IForgeRegistry<T> registry, String namespace) {
        this.registry = registry;
        this.namespace = namespace;
        synchronized (ALL) {
            ALL.add(this);
        }
    }

    public static <T> DeferredRegister<T> create(IForgeRegistry<T> registry, String namespace) {
        return new DeferredRegister<>(registry, namespace);
    }

    /** Vanilla registries that Forge doesn't wrap, such as damage types; not used by the bridge yet. */
    public static <T> DeferredRegister<T> create(ResourceKey<?> registry, String namespace) {
        return new DeferredRegister<>(null, namespace);
    }

    public <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> supplier) {
        RegistryObject<I> object = new RegistryObject<>(new ResourceLocation(namespace, name), supplier);
        @SuppressWarnings("unchecked")
        RegistryObject<T> entry = (RegistryObject<T>) object;
        entries.add(entry);
        return object;
    }

    /** Converted code hands over the mod event bus here; the runtime registers entries itself. */
    public void register(IEventBus bus) {}

    public List<RegistryObject<T>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public static List<DeferredRegister<?>> all() {
        synchronized (ALL) {
            return new ArrayList<>(ALL);
        }
    }
}
