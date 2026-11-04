package industries.angelic.mobbackportone;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import industries.angelic.mobbackportone.source.SkarrierMobsSource;
import makamys.mclib.core.MCLib;

@Mod(
    modid = MobBackportOne.MODID,
    version = Tags.VERSION,
    name = MobBackportOne.MODNAME,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib;required-after:salamander;required-after:endlessids",
    guiFactory = MobBackportOne.MODGROUP + "." + MobBackportOne.MODID + ".gui.GuiFactory",
    customProperties = { @Mod.CustomProperty(k = "license", v = "LGPLv3"),
        @Mod.CustomProperty(k = "issueTrackerUrl", v = "https://github.com/AngelicIndustries/MB1/issues"),
        @Mod.CustomProperty(k = "iconFile", v = "assets/" + MobBackportOne.MODID + "/logo.png"),
        @Mod.CustomProperty(k = "backgroundFile", v = "assets/" + MobBackportOne.MODID + "/background.png") })
public class MobBackportOne {

    public static final String MODID = "mobbackportone";
    public static final String MODNAME = "Mob Backport 1";
    public static final String MODGROUP = "industries.angelic";
    public static final Logger LOG = LogManager.getLogger(MODID);

    private static boolean DEBUG_MODE;

    @Mod.Instance(MODID)
    public static MobBackportOne instance;

    @SidedProxy(
        clientSide = MODGROUP + "." + MODID + ".ClientProxy",
        serverSide = MODGROUP + "." + MODID + ".CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        SkarrierMobsSource.registerDownload();
        MCLib.init();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        DEBUG_MODE = System.getenv("MCMODDING_DEBUG_MODE") != null;
        proxy.preInit(event);
        LOG.info("Loading {} {} (debug mode: {})", MODNAME, Tags.VERSION, isDebugMode());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }

    public static boolean isDebugMode() {
        return DEBUG_MODE || Config.debugMode;
    }

    public static void debug(String message) {
        if (isDebugMode()) {
            LOG.info("DEBUG: {}", message);
        }
    }
}
