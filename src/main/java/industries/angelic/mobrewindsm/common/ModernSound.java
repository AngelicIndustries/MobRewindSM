package industries.angelic.mobrewindsm.common;

/** The same event names go into server sound packets and client Asset Director requests. */
public enum ModernSound {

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
