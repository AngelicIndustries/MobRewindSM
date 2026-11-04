package industries.angelic.mobbackportone.bridge.mc.core.particles;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/core/particles/SimpleParticleType")
public class SimpleParticleType implements ParticleOptions {

    private final String vanillaName;

    public SimpleParticleType(String vanillaName) {
        this.vanillaName = vanillaName;
    }

    @Override
    public String vanillaName() {
        return vanillaName;
    }
}
