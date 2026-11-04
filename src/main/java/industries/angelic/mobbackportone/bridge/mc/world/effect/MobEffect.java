package industries.angelic.mobbackportone.bridge.mc.world.effect;

import net.minecraft.potion.Potion;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** A 1.20 effect and the 1.7.10 potion behind it, if 1.7.10 has one. */
@Mirrors("net/minecraft/world/effect/MobEffect")
public class MobEffect {

    /** Null for effects 1.7.10 lacks; applying those does nothing. */
    public final Potion vanilla;

    public MobEffect(Potion vanilla) {
        this.vanilla = vanilla;
    }
}
