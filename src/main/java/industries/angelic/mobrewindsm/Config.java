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

    private Config() {}
}
