package industries.angelic.mobbackportone.bridge.mc.world.phys;

import net.minecraft.util.Vec3;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(value = "net/minecraft/world/phys/Vec3", target = "net/minecraft/util/Vec3")
public final class Vec3Bridge {

    private Vec3Bridge() {}

    public static Vec3 new$(double x, double y, double z) {
        return Vec3.createVectorHelper(x, y, z);
    }

    /** x */
    public static double f_82479_$get(Vec3 vec) {
        return vec.xCoord;
    }

    /** y */
    public static double f_82480_$get(Vec3 vec) {
        return vec.yCoord;
    }

    /** z */
    public static double f_82481_$get(Vec3 vec) {
        return vec.zCoord;
    }

    /** x() */
    public static double m_7096_(Vec3 vec) {
        return vec.xCoord;
    }

    /** y() */
    public static double m_7098_(Vec3 vec) {
        return vec.yCoord;
    }

    /** z() */
    public static double m_7094_(Vec3 vec) {
        return vec.zCoord;
    }
}
