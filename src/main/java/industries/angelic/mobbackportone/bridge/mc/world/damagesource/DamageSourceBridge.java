package industries.angelic.mobbackportone.bridge.mc.world.damagesource;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;
import industries.angelic.mobbackportone.bridge.mc.resources.ResourceKey;

@BridgeFor(value = "net/minecraft/world/damagesource/DamageSource", target = "net/minecraft/util/DamageSource")
public final class DamageSourceBridge {

    /** 1.20 damage type path to the 1.7.10 damage type name. */
    private static final Map<String, String> VANILLA = new HashMap<>();

    static {
        String[][] pairs = { { "in_fire", "inFire" }, { "on_fire", "onFire" }, { "lava", "lava" },
            { "in_wall", "inWall" }, { "drown", "drown" }, { "starve", "starve" }, { "cactus", "cactus" },
            { "fall", "fall" }, { "out_of_world", "outOfWorld" }, { "generic", "generic" }, { "magic", "magic" },
            { "indirect_magic", "indirectMagic" }, { "wither", "wither" }, { "falling_anvil", "anvil" },
            { "falling_block", "fallingBlock" }, { "mob_attack", "mob" }, { "mob_attack_no_aggro", "mob" },
            { "player_attack", "player" }, { "arrow", "arrow" }, { "thrown", "thrown" }, { "explosion", "explosion" },
            { "player_explosion", "explosion.player" }, { "thorns", "thorns" }, { "fireball", "fireball" },
            { "lightning_bolt", "inFire" } };
        for (String[] pair : pairs) VANILLA.put(pair[0], pair[1]);
    }

    private DamageSourceBridge() {}

    /** is(ResourceKey) */
    public static boolean m_276093_(DamageSource source, ResourceKey<?> type) {
        String vanilla = VANILLA.get(
            type.m_135782_()
                .getResourcePath());
        return vanilla != null && vanilla.equals(source.getDamageType());
    }

    /** getEntity(): who's responsible */
    public static Entity m_7639_(DamageSource source) {
        return source.getEntity();
    }

    /** getDirectEntity(): what hit */
    public static Entity m_7640_(DamageSource source) {
        return source.getSourceOfDamage();
    }
}
