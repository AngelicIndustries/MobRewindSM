package industries.angelic.mobbackportone.bridge.mc.core;

import net.minecraft.util.MathHelper;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/core/BlockPos")
public class BlockPos {

    private final int x;
    private final int y;
    private final int z;

    public BlockPos(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public BlockPos(double x, double y, double z) {
        this(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
    }

    /** getX() */
    public int m_123341_() {
        return x;
    }

    /** getY() */
    public int m_123342_() {
        return y;
    }

    /** getZ() */
    public int m_123343_() {
        return z;
    }

    /** containing(double, double, double) */
    public static BlockPos m_274561_(double x, double y, double z) {
        return new BlockPos(x, y, z);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof BlockPos && ((BlockPos) other).x == x
            && ((BlockPos) other).y == y
            && ((BlockPos) other).z == z;
    }

    @Override
    public int hashCode() {
        return (y + z * 31) * 31 + x;
    }

    @Override
    public String toString() {
        return "BlockPos{" + x + ", " + y + ", " + z + "}";
    }
}
