package industries.angelic.mobbackportone.bridge.mc.core.particles;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/core/particles/ParticleOptions")
public interface ParticleOptions {

    /** The 1.7.10 particle name, or null when 1.7.10 has nothing close. */
    String vanillaName();
}
