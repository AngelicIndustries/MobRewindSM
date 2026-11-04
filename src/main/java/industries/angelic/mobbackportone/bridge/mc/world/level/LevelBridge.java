package industries.angelic.mobbackportone.bridge.mc.world.level;

import net.minecraft.world.World;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(value = "net/minecraft/world/level/Level", target = "net/minecraft/world/World")
public final class LevelBridge {

    private LevelBridge() {}

    /** getGameTime() */
    public static long m_46467_(World world) {
        return world.getTotalWorldTime();
    }

    /** isClientSide() */
    public static boolean m_5776_(World world) {
        return world.isRemote;
    }

    /** isDay() */
    public static boolean m_46461_(World world) {
        return world.isDaytime();
    }
}
