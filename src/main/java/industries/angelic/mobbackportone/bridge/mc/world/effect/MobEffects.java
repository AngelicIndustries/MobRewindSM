package industries.angelic.mobbackportone.bridge.mc.world.effect;

import net.minecraft.potion.Potion;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/effect/MobEffects")
public final class MobEffects {

    /** SLOW_FALLING */
    public static final MobEffect f_19591_ = new MobEffect(null);
    /** DOLPHINS_GRACE */
    public static final MobEffect f_19593_ = new MobEffect(null);
    /** MOVEMENT_SPEED */
    public static final MobEffect f_19596_ = new MobEffect(Potion.moveSpeed);
    /** MOVEMENT_SLOWDOWN */
    public static final MobEffect f_19597_ = new MobEffect(Potion.moveSlowdown);
    /** DIG_SPEED */
    public static final MobEffect f_19598_ = new MobEffect(Potion.digSpeed);
    /** DIG_SLOWDOWN */
    public static final MobEffect f_19599_ = new MobEffect(Potion.digSlowdown);
    /** DAMAGE_BOOST */
    public static final MobEffect f_19600_ = new MobEffect(Potion.damageBoost);
    /** CONFUSION */
    public static final MobEffect f_19604_ = new MobEffect(Potion.confusion);
    /** REGENERATION */
    public static final MobEffect f_19605_ = new MobEffect(Potion.regeneration);
    /** DAMAGE_RESISTANCE */
    public static final MobEffect f_19606_ = new MobEffect(Potion.resistance);
    /** FIRE_RESISTANCE */
    public static final MobEffect f_19607_ = new MobEffect(Potion.fireResistance);
    /** BLINDNESS */
    public static final MobEffect f_19610_ = new MobEffect(Potion.blindness);
    /** NIGHT_VISION */
    public static final MobEffect f_19611_ = new MobEffect(Potion.nightVision);
    /** HUNGER */
    public static final MobEffect f_19612_ = new MobEffect(Potion.hunger);
    /** WEAKNESS */
    public static final MobEffect f_19613_ = new MobEffect(Potion.weakness);
    /** POISON */
    public static final MobEffect f_19614_ = new MobEffect(Potion.poison);
    /** WITHER */
    public static final MobEffect f_19615_ = new MobEffect(Potion.wither);
    /** GLOWING */
    public static final MobEffect f_19619_ = new MobEffect(null);
    /** LEVITATION */
    public static final MobEffect f_19620_ = new MobEffect(null);
    /** DARKNESS, close enough to blindness */
    public static final MobEffect f_216964_ = new MobEffect(Potion.blindness);

    private MobEffects() {}
}
