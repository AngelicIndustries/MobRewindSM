package industries.angelic.mobrewindsm;

import com.gtnewhorizon.gtnhlib.config.Config.Comment;
import com.gtnewhorizon.gtnhlib.config.Config.DefaultBoolean;
import com.gtnewhorizon.gtnhlib.config.Config.DefaultInt;
import com.gtnewhorizon.gtnhlib.config.Config.DefaultString;
import com.gtnewhorizon.gtnhlib.config.Config.LangKeyPattern;
import com.gtnewhorizon.gtnhlib.config.Config.RangeInt;
import com.gtnewhorizon.gtnhlib.config.Config.RequiresMcRestart;

@com.gtnewhorizon.gtnhlib.config.Config(
    modid = MobRewindSM.MODID,
    category = Config.Categories.GENERAL,
    configSubDirectory = MobRewindSM.MODID)
@LangKeyPattern(pattern = "%mod.config.%cat.%field")
public final class Config {

    public static final class Categories {

        public static final String GENERAL = "general";

        private Categories() {}
    }

    @Comment("Enable Mob Rewind: SM gameplay registration. Turn off only before creating a world. Existing saves may lose SM content.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean enabled = true;

    @Comment("Add SM mobs to biome spawn lists. Does not affect structures, rituals, eggs or external spawners.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean naturalSpawns = true;

    @Comment("Add Dangles to jungles, Blares to Extreme Hills caves, Wretches deep under Roofed Forests and Crimlins on Nether netherrack. Keeps the usual progression requirements.")
    @DefaultBoolean(false)
    @RequiresMcRestart
    public static boolean vanillaHabitats = false;

    @Comment("Enable SM creative spawn eggs and their dispensers. Does not affect the dropped Snap Egg.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean spawnEggs = true;

    @Comment("Enable the SM achievement page and the one-time XP rewards.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean achievements = true;

    @Comment("Enable camera shakes through An Extra Touch.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean cameraShakes = true;

    @Comment("Enable Workshop crafting, repairs and coating effects. Existing Workshops can still be broken to recover their contents.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean workshop = true;

    @Comment("Enable the Crushing Pauldron recipe and sprint attack.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean crushingPauldron = true;

    @Comment("Enable Raw Slither and Cooked Slither when Slithers are enabled.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean slitherFood = true;

    @Comment("Enable Leeching Gland drops and uses when Slithers are enabled.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean leechingGland = true;

    @Comment("Enable friendly traps and the Snap Egg drop when Snaps are enabled.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean snapTraps = true;

    @Comment("Enable Trawler Shells for drops, coatings and the Crushing Pauldron.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean trawlerShells = true;

    @Comment("Enable Dragger Silk drops, Silk Blocks and repairs.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean draggerSilk = true;

    @Comment("Enable Wrong Deepslate blocks, processing, decorations and Tunnel Gore lairs.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean wrongDeepslate = true;

    @Comment("Generate Tunnel Gore chambers in new chunks when Tunnel Gores and Wrong Deepslate are enabled.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean tunnelGoreLairs = true;

    @Comment("Generate Stone Circles in new chunks when Stone Golems are enabled.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean stoneCircles = true;

    @Comment("Log extra debug information. The MCMODDING_DEBUG_MODE environment variable also turns this on.")
    @DefaultBoolean(false)
    public static boolean debugMode = false;

    @Comment("Enable Slithers and Slither Matriarchs, including their eggs and natural spawns.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean slithers = true;

    @Comment("Enable wild Snaps and allow friendly Snap Traps.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean snaps = true;

    @Comment("Potion ID for Leeching Touch. Use the same ID on the client and server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(117)
    @RequiresMcRestart
    public static int leechingTouchPotionId = 117;

    @Comment("Enable Trawlers, including their eggs and natural spawns.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean trawlers = true;

    @Comment("Potion ID for Defence Boost. Use the same ID on the client and server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(118)
    @RequiresMcRestart
    public static int defenceBoostPotionId = 118;

    @Comment("Potion ID for Armor Crumbling Immunity. Use the same ID on the client and server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(119)
    @RequiresMcRestart
    public static int crumblingImmunityPotionId = 119;

    @Comment("Potion ID for Pauldron Armor Boost. Use the same ID on the client and server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(120)
    @RequiresMcRestart
    public static int pauldronPotionId = 120;

    @Comment("Enable Tunnel Gores, their spawn eggs and their underground lairs.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean tunnelGores = true;

    @Comment("Maximum distance in blocks from its chamber at which a living Tunnel Gore protects the treasure. Zero disables chamber protection.")
    @DefaultInt(160)
    @RangeInt(min = 0, max = 256)
    @RequiresMcRestart
    public static int tunnelGoreProtectionRange = 160;

    @Comment("Allow regular damage and replace the Netherite puzzle with a burrowing boss that hunts players.")
    @DefaultBoolean(false)
    @RequiresMcRestart
    public static boolean tunnelGoreBoss = false;

    @Comment("Warning calls on detection in boss mode. Zero charges on sight.")
    @DefaultInt(2)
    @RangeInt(min = 0, max = 10)
    @RequiresMcRestart
    public static int tunnelGoreWarnings = 2;

    @Comment("Extra ticks after the last warning sound before a boss charges.")
    @DefaultInt(40)
    @RangeInt(min = 0, max = 1200)
    @RequiresMcRestart
    public static int tunnelGoreChargeDelay = 40;

    @Comment("Maximum health in boss mode.")
    @DefaultInt(1000)
    @RangeInt(min = 1, max = 1024)
    @RequiresMcRestart
    public static int tunnelGoreBossHealth = 1000;

    @Comment("Bite damage in boss mode, before armor.")
    @DefaultInt(30)
    @RangeInt(min = 1, max = 1000)
    @RequiresMcRestart
    public static int tunnelGoreBiteDamage = 30;

    @Comment("Minimum lair floor offset above the terrain bottom, or -1 for the terrain's original depth mapping.")
    @DefaultInt(-1)
    @RangeInt(min = -1, max = 200)
    @RequiresMcRestart
    public static int tunnelGoreMinDepthOffset = -1;

    @Comment("Maximum lair floor offset above the terrain bottom, or -1 for the terrain's original depth mapping.")
    @DefaultInt(-1)
    @RangeInt(min = -1, max = 200)
    @RequiresMcRestart
    public static int tunnelGoreMaxDepthOffset = -1;

    @Comment("Blocks released when the guardian dies. Use slot=modid:block@metadata. "
        + "Slots are diamond, emerald, gold and invulnerite. Missing blocks retain their original drops.")
    @com.gtnewhorizon.gtnhlib.config.Config.DefaultStringList({})
    @RequiresMcRestart
    public static String[] tunnelGoreOres = {};

    @Comment("Enable Invulnerite ores, materials, upgrades and equipment. Disable to replace its ores with Wrong Deepslate.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean invulnerite = true;

    @Comment("Enable Invulnerite armor when Invulnerite is enabled.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean invulneriteArmor = true;

    @Comment("Enable Carniflores and their summoned heads.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean carniflores = true;

    @Comment("Enable Zombiflores and their summoned heads.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean zombiflores = true;

    @Comment("Enable Draggers, including alphas, eggs and natural spawns.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean draggers = true;

    @Comment("Enable Breachers, including alphas, eggs and natural spawns.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean breachers = true;

    @Comment("Enable the Grave Construct ritual, boss and phase spawn eggs.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean graveConstructs = true;

    @Comment("Enable Semi-Living armor recipes, abilities and penalties. Existing pieces stay in saves.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean semiLivingArmor = true;

    @Comment("Enable Wroughts and Wrought Scale coating.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean wroughts = true;

    @Comment("Enable Wretches and their fangs.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean wretches = true;

    @Comment("Exclusive upper Y limit for Wroughts outside Biomic worlds.")
    @DefaultInt(16)
    @RangeInt(min = 0, max = 512)
    @RequiresMcRestart
    public static int wroughtCeiling = 16;

    @Comment("Potion ID for Armor Crumbling. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(121)
    @RequiresMcRestart
    public static int armorCrumblingPotionId = 121;

    @Comment("Potion ID for Hemorrhage. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(122)
    @RequiresMcRestart
    public static int hemorrhagePotionId = 122;

    @Comment("Enable the Wretched Claymore, Forlorn Barrier and fang coating.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean wretchedGear = true;

    @Comment("Enable Eaters in dark caves.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean eaters = true;

    @Comment("Enable Gorgers and Acidic Bile.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean gorgers = true;

    @Comment("Potion ID for Acid. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(123)
    @RequiresMcRestart
    public static int acidPotionId = 123;

    @Comment("Enable Frosts, including the two spawned when a Freeze dies.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean frosts = true;

    @Comment("Enable Freezes in Ice Spikes and snowy mountains.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean freezes = true;

    @Comment("Potion ID for Frostbite. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(124)
    @RequiresMcRestart
    public static int frostbitePotionId = 124;

    @Comment("Potion ID for Frostbite health reduction. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(125)
    @RequiresMcRestart
    public static int frostbiteLossPotionId = 125;

    @Comment("Enable Dangles in bamboo jungles.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean dangles = true;

    @Comment("Let Chemical X mutate young bamboo into Dangles when it matures. Requires Mutant Creatures.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean dangleMutations = true;

    @Comment("Enable Glowins in dark forests.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean glowins = true;

    @Comment("Enable Gadlisks and their toxic clouds in swamps.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean gadlisks = true;

    @Comment("Potion ID for Contagion. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(126)
    @RequiresMcRestart
    public static int contagionPotionId = 126;

    @Comment("Potion ID for Venom. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(127)
    @RequiresMcRestart
    public static int venomPotionId = 127;

    @Comment("Enable Bowlders and Bowlder Dust after a Wither kill.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean bowlders = true;

    @Comment("Enable Krill in oceans and Raw Krill for dolphins.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean krill = true;

    @Comment("Potion ID for Dolphin's Grace. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(112)
    @RequiresMcRestart
    public static int dolphinsGracePotionId = 112;

    @Comment("Enable Serenes and the Heart of Tranquility.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean serenes = true;

    @Comment("Potion ID for Tranquility. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(111)
    @RequiresMcRestart
    public static int tranquilityPotionId = 111;

    @Comment("Items Serenes convert to Hearts of Tranquility. Use modid:item. The heartOfTheSea ore dictionary entry is always accepted.")
    @com.gtnewhorizon.gtnhlib.config.Config.DefaultStringList({ "etfuturum:heart_of_the_sea",
        "minecraft:heart_of_the_sea" })
    @RequiresMcRestart
    public static String[] sereneIngredients = { "etfuturum:heart_of_the_sea", "minecraft:heart_of_the_sea" };

    @Comment("Enable Blares in Dripstone Caves and the Blaring Horn.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean blares = true;

    @Comment("Potion ID for Daze. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(110)
    @RequiresMcRestart
    public static int dazePotionId = 110;

    @Comment("Enable Crimlins and Serrated Shreds in crimson forests.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean crimlins = true;

    @Comment("Enable Hellamanders in Nether Wastes and Magmadermis coatings.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean hellamanders = true;

    @Comment("Potion ID for Fire Hex. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(109)
    @RequiresMcRestart
    public static int fireHexPotionId = 109;

    @Comment("Enable Roe, their reinforcements, food and brewing recipes.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean roes = true;

    @Comment("Potion ID for Televitality. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(107)
    @RequiresMcRestart
    public static int televitalityPotionId = 107;

    @Comment("Potion ID for Instability. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(108)
    @RequiresMcRestart
    public static int instabilityPotionId = 108;

    @Comment("Enable Voidrakes, Void Scales, Void Arrows and seething End Stone.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean voidrakes = true;

    @Comment("Potion ID for Voidfire. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(106)
    @RequiresMcRestart
    public static int voidfirePotionId = 106;

    @Comment("Enable Viruleons below deserts and badlands, and Venom Sack coatings.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean viruleons = true;

    @Comment("Enable Quakes and their equipment.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean quakes = true;

    @Comment("Support camera-relative Quake steering with An Extra Touch and Shoulder Surfing.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean mountCamera = true;

    @Comment("Enable Quake Boots when Quakes are enabled.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean quakeBoots = true;

    @Comment("Enable Tremor Bombs when Quakes are enabled.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean tremorBombs = true;

    @Comment("Enable Stone Golems, their circles and Stone Affinity.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean stoneGolems = true;

    @Comment("Potion ID for Stone Affinity. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(105)
    @RequiresMcRestart
    public static int stoneAffinityPotionId = 105;

    @Comment("Enable Ragers and their spawn egg.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean ragers = true;

    @Comment("Enable Sorcerers and their spawn egg.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean sorcerers = true;

    @Comment("Enable Carnagers and their spawn egg.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean carnagers = true;

    @Comment("Enable Istukans, their ritual, blessings and curses.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean istukans = true;

    @Comment("Potion ID for Blessing of the Builder. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(104)
    @RequiresMcRestart
    public static int blessingOfTheBuilderPotionId = 104;

    @Comment("Potion ID for Blessing of the Giver. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(103)
    @RequiresMcRestart
    public static int blessingOfTheGiverPotionId = 103;

    @Comment("Potion ID for Gilded Touch. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(102)
    @RequiresMcRestart
    public static int gildedTouchPotionId = 102;

    @Comment("Potion ID for Divine Barrier. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(101)
    @RequiresMcRestart
    public static int divineBarrierPotionId = 101;

    @Comment("Potion ID for Curse of the Harm. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(100)
    @RequiresMcRestart
    public static int curseOfTheHarmPotionId = 100;

    @Comment("Potion ID for Curse of the Drowning. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(99)
    @RequiresMcRestart
    public static int curseOfTheDrowningPotionId = 99;

    @Comment("Potion ID for Curse of Undeath. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(98)
    @RequiresMcRestart
    public static int curseOfUndeathPotionId = 98;

    @Comment("Potion ID for Curse of the Lightning. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(97)
    @RequiresMcRestart
    public static int curseOfTheLightningPotionId = 97;

    @Comment("Potion ID for Mindburn. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(96)
    @RequiresMcRestart
    public static int mindburnPotionId = 96;

    @Comment("Enable Endorah, its heads, energy jaws and summoning ritual.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean endorah = true;

    @Comment("Potion ID for Endorah Levitation. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(95)
    @RequiresMcRestart
    public static int levitationPotionId = 95;

    @Comment("Potion ID for Endorah Slow Falling. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(94)
    @RequiresMcRestart
    public static int slowFallingPotionId = 94;

    @Comment("Enable the Behemoth Blade.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean behemothBlade = true;

    @Comment("Enable the Infernal Crown.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean infernalCrown = true;

    @Comment("Potion ID for Infernal Crown. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(93)
    @RequiresMcRestart
    public static int infernalCrownPotionId = 93;

    @Comment("Enable Resisteel gear.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean resisteel = true;

    @Comment("Enable Morgenstern gear.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean morgenstern = true;

    @Comment("ID for Resisteel Slowness. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(92)
    @RequiresMcRestart
    public static int resisteelSlowPotionId = 92;

    @Comment("ID for Resisteel Damage Boost. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(91)
    @RequiresMcRestart
    public static int resisteelDamagePotionId = 91;

    @Comment("ID for Morgenstern Slowness. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(90)
    @RequiresMcRestart
    public static int morgensternSlowPotionId = 90;

    @Comment("ID for Mass. Match the server. -1 allocates a free slot on first use.")
    @DefaultInt(-1)
    @RangeInt(min = -1, max = 255)
    @RequiresMcRestart
    public static int massEnchantmentId = -1;

    @Comment("ID for Bluntness. Match the server. -1 allocates a free slot on first use.")
    @DefaultInt(-1)
    @RangeInt(min = -1, max = 255)
    @RequiresMcRestart
    public static int bluntnessEnchantmentId = -1;

    @Comment("ID for Mobility. Match the server. -1 allocates a free slot on first use.")
    @DefaultInt(-1)
    @RangeInt(min = -1, max = 255)
    @RequiresMcRestart
    public static int mobilityEnchantmentId = -1;

    @Comment("Enable Shrapnel Arrows.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean shrapnelArrows = true;

    @Comment("Enable the Serraxe.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean serraxe = true;

    @Comment("Enable decorative Wrong Deepslate recipes and creative tabs.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean deepslateShapes = true;

    @Comment("Enable Deep Alloy and Warden Vein coatings.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean deepAlloy = true;

    @Comment("Entity registry names that drop 1-3 Warden Veins.")
    @com.gtnewhorizon.gtnhlib.config.Config.DefaultStringList({ "Warden", "minecraft:warden", "etfuturum.warden" })
    @RequiresMcRestart
    public static String[] wardenSources = { "Warden", "minecraft:warden", "etfuturum.warden" };

    @Comment("Echo Shard inputs for Deep Alloy ingots and tools. Also accepts shardEcho and echoShard.")
    @com.gtnewhorizon.gtnhlib.config.Config.DefaultStringList({ "etfuturum:echo_shard", "minecraft:echo_shard" })
    @RequiresMcRestart
    public static String[] echoShards = { "etfuturum:echo_shard", "minecraft:echo_shard" };

    @Comment("Output of the Warden Vein and amethyst recipe. Use auto for an Echo Shard, off to disable, or modid:item for an explicit output of eight.")
    @DefaultString("auto")
    @RequiresMcRestart
    public static String echoShardOutput = "auto";

    @Comment("Sculk Catalyst items for Deep Alloy armor. Also accepts sculkCatalyst.")
    @com.gtnewhorizon.gtnhlib.config.Config.DefaultStringList({ "etfuturum:sculk_catalyst",
        "minecraft:sculk_catalyst" })
    @RequiresMcRestart
    public static String[] sculkCatalysts = { "etfuturum:sculk_catalyst", "minecraft:sculk_catalyst" };

    @Comment("Potion ID for Warden's Might. Match the server. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @DefaultInt(89)
    @RequiresMcRestart
    public static int wardensMightPotionId = 89;

    @Comment("Enable dynamic light from glowing mobs and projectiles through Angelica, with RGB colors from Supernova.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean dynamicLights = true;

    @Comment("Allow Glowins to outline nearby creatures.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean glowinOutlines = true;

    private Config() {}
}
