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
    SPIDER_AMBIENT("entity.spider.ambient", "mob.spider.say"),
    SPIDER_HURT("entity.spider.hurt", "mob.spider.say"),
    SPIDER_DEATH("entity.spider.death", "mob.spider.death"),
    SPIDER_STEP("entity.spider.step", "mob.spider.step"),
    WEB_PULL("entity.player.attack.sweep", "random.bow"),
    APPLY_SILK("item.armor.equip_leather", "dig.cloth", "player"),
    HOGLIN_AMBIENT("entity.hoglin.ambient", "mob.zombiepig.zpig"),
    HOGLIN_STEP("entity.hoglin.step", "mob.cow.step"),
    HOGLIN_HURT("entity.hoglin.hurt", "mob.zombiepig.zpighurt"),
    HOGLIN_DEATH("entity.hoglin.death", "mob.zombiepig.zpigdeath"),
    WITHER_SHOOT("entity.wither.shoot", "mob.wither.shoot"),
    WITHER_HURT("entity.wither.hurt", "mob.wither.hurt"),
    GOLEM_STEP("entity.iron_golem.step", "mob.irongolem.walk"),
    BELL("block.bell.use", "random.anvil_land"),
    DEBRIS("block.ancient_debris.break", "dig.stone"),
    BLAZE_DEATH("entity.blaze.death", "mob.blaze.death"),
    BLAZE_SHOOT("entity.blaze.shoot", "mob.ghast.fireball"),
    TOTEM_AMBIENT("entity.wither_skeleton.ambient", "mob.skeleton.say"),
    TOTEM_HURT("entity.wither_skeleton.hurt", "mob.skeleton.hurt"),
    TOTEM_DEATH("entity.wither_skeleton.death", "mob.skeleton.death"),
    ANVIL("block.anvil.place", "random.anvil_land"),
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
