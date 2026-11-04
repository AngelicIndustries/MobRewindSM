package industries.angelic.mobbackportone.bridge.forge.registries;

import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** One entry of a converted DeferredRegister. Its value is created on first use, registered or not. */
@Mirrors("net/minecraftforge/registries/RegistryObject")
public class RegistryObject<T> implements Supplier<T> {

    private final ResourceLocation id;
    private final Supplier<? extends T> supplier;
    private T value;

    public RegistryObject(ResourceLocation id, Supplier<? extends T> supplier) {
        this.id = id;
        this.supplier = supplier;
    }

    public static <T> RegistryObject<T> of(ResourceLocation id, T value) {
        RegistryObject<T> object = new RegistryObject<>(id, () -> value);
        object.value = value;
        return object;
    }

    @Override
    public synchronized T get() {
        if (value == null) value = supplier.get();
        return value;
    }

    public ResourceLocation getId() {
        return id;
    }

    public boolean isPresent() {
        return value != null;
    }

    @Override
    public String toString() {
        return "RegistryObject[" + id + "]";
    }
}
