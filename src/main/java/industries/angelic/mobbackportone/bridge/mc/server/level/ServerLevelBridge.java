package industries.angelic.mobbackportone.bridge.mc.server.level;

import net.minecraft.world.WorldServer;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;
import industries.angelic.mobbackportone.bridge.mc.core.particles.ParticleOptions;

@BridgeFor(
    value = "net/minecraft/server/level/ServerLevel",
    target = "net/minecraft/world/WorldServer",
    parent = "net/minecraft/world/level/Level")
public final class ServerLevelBridge {

    private ServerLevelBridge() {}

    /** sendParticles(ParticleOptions, double, double, double, int, double, double, double, double) */
    public static int m_8767_(WorldServer world, ParticleOptions particle, double x, double y, double z, int count,
        double dx, double dy, double dz, double speed) {
        if (particle.vanillaName() == null) return 0;
        world.func_147487_a(particle.vanillaName(), x, y, z, count, dx, dy, dz, speed);
        return count;
    }
}
