package industries.angelic.mobbackportone.bridge.mc.world.phys;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(value = "net/minecraft/world/phys/AABB", target = "net/minecraft/util/AxisAlignedBB")
public final class AABBBridge {

    private AABBBridge() {}

    public static AxisAlignedBB new$(double x1, double y1, double z1, double x2, double y2, double z2) {
        return AxisAlignedBB.getBoundingBox(
            Math.min(x1, x2),
            Math.min(y1, y2),
            Math.min(z1, z2),
            Math.max(x1, x2),
            Math.max(y1, y2),
            Math.max(z1, z2));
    }

    public static AxisAlignedBB new$(Vec3 a, Vec3 b) {
        return new$(a.xCoord, a.yCoord, a.zCoord, b.xCoord, b.yCoord, b.zCoord);
    }

    /** inflate(double) */
    public static AxisAlignedBB m_82400_(AxisAlignedBB box, double amount) {
        return box.expand(amount, amount, amount);
    }

    /** inflate(double, double, double) */
    public static AxisAlignedBB m_82377_(AxisAlignedBB box, double x, double y, double z) {
        return box.expand(x, y, z);
    }
}
