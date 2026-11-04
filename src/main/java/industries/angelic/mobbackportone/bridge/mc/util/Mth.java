package industries.angelic.mobbackportone.bridge.mc.util;

import net.minecraft.util.MathHelper;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/util/Mth")
public final class Mth {

    private Mth() {}

    /** nextInt(RandomSource, int, int), both bounds inclusive */
    public static int m_216271_(RandomSource random, int min, int max) {
        return min >= max ? min : min + random.m_188503_(max - min + 1);
    }

    /** nextDouble(RandomSource, double, double) */
    public static double m_216263_(RandomSource random, double min, double max) {
        return min >= max ? min : min + random.m_188500_() * (max - min);
    }

    /** floor(double) */
    public static int m_14107_(double value) {
        return MathHelper.floor_double(value);
    }

    /** floor(float) */
    public static int m_14143_(float value) {
        return MathHelper.floor_float(value);
    }

    /** clamp(int, int, int) */
    public static int m_14045_(int value, int min, int max) {
        return value < min ? min : Math.min(value, max);
    }

    /** clamp(float, float, float) */
    public static float m_14036_(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    /** clamp(double, double, double) */
    public static double m_14008_(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }

    /** sqrt(float) */
    public static float m_14116_(float value) {
        return MathHelper.sqrt_float(value);
    }

    /** sin(float) */
    public static float m_14031_(float value) {
        return MathHelper.sin(value);
    }

    /** cos(float) */
    public static float m_14089_(float value) {
        return MathHelper.cos(value);
    }

    /** abs(int) */
    public static int m_14040_(int value) {
        return Math.abs(value);
    }

    /** abs(float) */
    public static float m_14154_(float value) {
        return Math.abs(value);
    }
}
