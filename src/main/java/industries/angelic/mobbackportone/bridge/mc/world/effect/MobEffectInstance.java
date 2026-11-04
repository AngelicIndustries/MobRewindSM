package industries.angelic.mobbackportone.bridge.mc.world.effect;

import net.minecraft.potion.PotionEffect;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/effect/MobEffectInstance")
public class MobEffectInstance {

    private final MobEffect effect;
    private final int duration;
    private final int amplifier;
    private final boolean ambient;

    public MobEffectInstance(MobEffect effect) {
        this(effect, 0, 0);
    }

    public MobEffectInstance(MobEffect effect, int duration, int amplifier) {
        this(effect, duration, amplifier, false, true);
    }

    public MobEffectInstance(MobEffect effect, int duration, int amplifier, boolean ambient, boolean visible) {
        this.effect = effect;
        this.duration = duration;
        this.amplifier = amplifier;
        this.ambient = ambient;
    }

    /** getEffect() */
    public MobEffect m_19544_() {
        return effect;
    }

    /** getDuration() */
    public int m_19557_() {
        return duration;
    }

    /** getAmplifier() */
    public int m_19564_() {
        return amplifier;
    }

    /** The 1.7.10 potion effect, or null when 1.7.10 has no such effect. */
    public PotionEffect toVanilla() {
        return effect.vanilla == null ? null : new PotionEffect(effect.vanilla.id, duration, amplifier, ambient);
    }
}
