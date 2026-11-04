package industries.angelic.mobbackportone.bridge.mc.core;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** Converted code only holds biomes so far. */
@Mirrors("net/minecraft/core/Holder")
public interface Holder<T> {

    T value();

    /** is(ResourceLocation) */
    boolean m_203373_(ResourceLocation id);
}
