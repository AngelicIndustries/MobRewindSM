package industries.angelic.mobbackportone.bridge.mc.util;

import java.util.Random;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** 1.20's random source, backed by a java.util.Random such as an entity's or the world's. */
@Mirrors("net/minecraft/util/RandomSource")
public interface RandomSource {

    Random random();

    static RandomSource of(Random random) {
        return () -> random;
    }

    /** create() */
    static RandomSource m_216327_() {
        return of(new Random());
    }

    /** create(long) */
    static RandomSource m_216335_(long seed) {
        return of(new Random(seed));
    }

    /** nextInt() */
    default int m_188502_() {
        return random().nextInt();
    }

    /** nextInt(int) */
    default int m_188503_(int bound) {
        return random().nextInt(bound);
    }

    /** nextIntBetweenInclusive(int, int) */
    default int m_216339_(int min, int max) {
        return min + random().nextInt(max - min + 1);
    }

    /** nextFloat() */
    default float m_188501_() {
        return random().nextFloat();
    }

    /** nextDouble() */
    default double m_188500_() {
        return random().nextDouble();
    }

    /** nextBoolean() */
    default boolean m_188499_() {
        return random().nextBoolean();
    }

    /** nextGaussian() */
    default double m_188583_() {
        return random().nextGaussian();
    }
}
