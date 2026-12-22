package industries.angelic.mobrewindsm.common;

/** The same event names go into server sound packets and client Asset Director requests. */
public enum ModernSound {

    DRIPLEAF_BREAK("block.big_dripleaf.break", "dig.grass"),
    DRIPLEAF_HIT("block.big_dripleaf.hit", "step.grass"),
    DRIPLEAF_FALL("block.big_dripleaf.fall", "step.grass"),
    SMALL_BREAK("block.small_dripleaf.break", "dig.grass"),
    SMALL_HIT("block.small_dripleaf.hit", "step.grass"),
    SMALL_FALL("block.small_dripleaf.fall", "step.grass"),
    AZALEA_BREAK("block.azalea_leaves.break", "dig.grass"),
    SPIT("block.candle.extinguish", "random.fizz"),
    FANGS("entity.evoker_fangs.attack", "mob.zombie.woodbreak"),
    DROWNED_AMBIENT("entity.drowned.ambient", "mob.zombie.say"),
    DROWNED_HURT("entity.drowned.hurt", "mob.zombie.hurt"),
    DROWNED_DEATH("entity.drowned.death", "mob.zombie.death"),
    DROWNED_STEP("entity.drowned.step", "mob.zombie.step"),
    WITHER("entity.wither.ambient", "mob.wither.idle"),
    TWINKLE("entity.firework_rocket.twinkle_far", "fireworks.twinkle_far"),
    RAVAGER_AMBIENT("entity.ravager.ambient", "mob.enderdragon.growl"),
    RAVAGER_ROAR("entity.ravager.roar", "mob.enderdragon.growl"),
    RAVAGER_HURT("entity.ravager.hurt", "mob.irongolem.hit"),
    RAVAGER_DEATH("entity.ravager.death", "mob.irongolem.death"),
    SHIELD_BLOCK("item.shield.block", "mob.irongolem.hit"),
    NETHER_WART_BREAK("block.nether_wart.break", "dig.grass"),
    WART_BLOCK_BREAK("block.wart_block.break", "dig.grass"),
    EXPLODE("entity.generic.explode", "random.explode"),
    SHELL_BREAK("block.gilded_blackstone.break", "dig.stone", "player"),
    APPLY_SHELL("item.armor.equip_netherite", "random.anvil_use", "block"),
    EQUIP_PAULDRON("item.armor.equip_turtle", "step.stone", "player"),
    PLACE_TRAP("block.rooted_dirt.break", "dig.gravel", "player"),
    SILVERFISH_AMBIENT("entity.silverfish.ambient", "mob.silverfish.say"),
    SILVERFISH_HURT("entity.silverfish.hurt", "mob.silverfish.hit"),
    SILVERFISH_DEATH("entity.silverfish.death", "mob.silverfish.kill"),
    SILVERFISH_STEP("entity.silverfish.step", "mob.silverfish.step");

    public static final String VERSION = "1.20.1";
    public static final String DOMAIN = "minecraft_" + VERSION;
    public final String event, id, fallback, category;

    ModernSound(String event, String fallback) {
        this(event, fallback, "hostile");
    }

    ModernSound(String event, String fallback, String category) {
        this.event = event;
        this.id = DOMAIN + ":" + event;
        this.fallback = fallback;
        this.category = category;
    }
}
