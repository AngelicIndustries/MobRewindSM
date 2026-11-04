package industries.angelic.mobbackportone.bridge.forge.registries;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraftforge/registries/IForgeRegistry")
public interface IForgeRegistry<V> {

    V getValue(ResourceLocation key);

    ResourceLocation getKey(V value);

    boolean containsKey(ResourceLocation key);
}
