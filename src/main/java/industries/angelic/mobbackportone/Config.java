package industries.angelic.mobbackportone;

import com.gtnewhorizon.gtnhlib.config.Config.Comment;
import com.gtnewhorizon.gtnhlib.config.Config.DefaultBoolean;
import com.gtnewhorizon.gtnhlib.config.Config.LangKeyPattern;

@com.gtnewhorizon.gtnhlib.config.Config(
    modid = MobBackportOne.MODID,
    category = Config.Categories.GENERAL,
    configSubDirectory = MobBackportOne.MODID)
@LangKeyPattern(pattern = "%mod.config.%cat.%field")
public final class Config {

    public static final class Categories {

        public static final String GENERAL = "general";

        private Categories() {}
    }

    @Comment("Log extra debug information. The MCMODDING_DEBUG_MODE environment variable also turns this on.")
    @DefaultBoolean(false)
    public static boolean debugMode = false;

    private Config() {}
}
