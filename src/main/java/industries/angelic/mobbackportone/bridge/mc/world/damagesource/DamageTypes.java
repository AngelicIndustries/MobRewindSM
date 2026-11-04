package industries.angelic.mobbackportone.bridge.mc.world.damagesource;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.resources.ResourceKey;

/** 1.20 damage types, matched to 1.7.10 damage sources by {@link DamageSourceBridge}. */
@Mirrors("net/minecraft/world/damagesource/DamageTypes")
public final class DamageTypes {

    public static final ResourceKey<Object> f_268425_ = key("thrown");
    public static final ResourceKey<Object> f_268433_ = key("generic");
    public static final ResourceKey<Object> f_268434_ = key("hot_floor");
    public static final ResourceKey<Object> f_268444_ = key("freeze");
    public static final ResourceKey<Object> f_268448_ = key("player_explosion");
    public static final ResourceKey<Object> f_268450_ = key("lightning_bolt");
    public static final ResourceKey<Object> f_268464_ = key("player_attack");
    public static final ResourceKey<Object> f_268468_ = key("on_fire");
    public static final ResourceKey<Object> f_268482_ = key("dragon_breath");
    public static final ResourceKey<Object> f_268493_ = key("wither");
    public static final ResourceKey<Object> f_268511_ = key("mob_attack_no_aggro");
    public static final ResourceKey<Object> f_268513_ = key("falling_stalactite");
    public static final ResourceKey<Object> f_268515_ = key("magic");
    public static final ResourceKey<Object> f_268526_ = key("falling_anvil");
    public static final ResourceKey<Object> f_268534_ = key("mob_projectile");
    public static final ResourceKey<Object> f_268546_ = key("lava");
    public static final ResourceKey<Object> f_268565_ = key("explosion");
    public static final ResourceKey<Object> f_268566_ = key("mob_attack");
    public static final ResourceKey<Object> f_268585_ = key("cactus");
    public static final ResourceKey<Object> f_268631_ = key("in_fire");
    public static final ResourceKey<Object> f_268641_ = key("wither_skull");
    public static final ResourceKey<Object> f_268671_ = key("fall");
    public static final ResourceKey<Object> f_268679_ = key("sonic_boom");
    public static final ResourceKey<Object> f_268714_ = key("trident");
    public static final ResourceKey<Object> f_268722_ = key("drown");
    public static final ResourceKey<Object> f_268739_ = key("arrow");

    private DamageTypes() {}

    private static ResourceKey<Object> key(String name) {
        return ResourceKey.of("damage_type", name);
    }
}
