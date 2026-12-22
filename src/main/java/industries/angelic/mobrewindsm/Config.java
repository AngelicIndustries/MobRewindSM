package industries.angelic.mobrewindsm;

import com.gtnewhorizon.gtnhlib.config.Config.Comment;
import com.gtnewhorizon.gtnhlib.config.Config.DefaultBoolean;
import com.gtnewhorizon.gtnhlib.config.Config.DefaultInt;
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

    @Comment("Log extra debug information. The MCMODDING_DEBUG_MODE environment variable also turns this on.")
    @DefaultBoolean(false)
    public static boolean debugMode = false;

    @Comment("Enable Slithers and Slither Matriarchs, including their eggs and natural spawns.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean slithers = true;

    @Comment("Enable wild Snaps, friendly Snap Traps and their eggs.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean snaps = true;

    @Comment("Potion ID for Leeching Touch. Use the same ID on the client and server.")
    @DefaultInt(117)
    @RangeInt(min = 1, max = 127)
    @RequiresMcRestart
    public static int leechingTouchPotionId = 117;

    @Comment("Enable Trawlers, including their eggs and natural spawns.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean trawlers = true;

    @Comment("Potion ID for Defence Boost. Use the same ID on the client and server.")
    @DefaultInt(118)
    @RangeInt(min = 1, max = 127)
    @RequiresMcRestart
    public static int defenceBoostPotionId = 118;

    @Comment("Potion ID for Armor Crumbling Immunity. Use the same ID on the client and server.")
    @DefaultInt(119)
    @RangeInt(min = 1, max = 127)
    @RequiresMcRestart
    public static int crumblingImmunityPotionId = 119;

    @Comment("Potion ID for Pauldron Armor Boost. Use the same ID on the client and server.")
    @DefaultInt(120)
    @RangeInt(min = 1, max = 127)
    @RequiresMcRestart
    public static int pauldronPotionId = 120;

    @Comment("Enable Tunnel Gores, their spawn eggs and their underground lairs.")
    @DefaultBoolean(true)
    @RequiresMcRestart
    public static boolean tunnelGores = true;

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

    private Config() {}
}
