package industries.angelic.mobbackportone;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import industries.angelic.mobbackportone.bridge.runtime.ModernRuntime;
import industries.angelic.mobbackportone.commands.DebugCommand;
import industries.angelic.mobbackportone.core.SourceBootstrap;
import industries.angelic.mobbackportone.source.SkarrierMobsSource;
import industries.angelic.mobbackportone.source.SourceArtifact;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(Config.class);
        } catch (ConfigException exception) {
            throw new IllegalStateException(
                "Unable to register " + MobBackportOne.MODNAME + " configuration",
                exception);
        }
        reportSource();
        if (SourceBootstrap.getStatus() == SourceBootstrap.Status.READY) ModernRuntime.bootCommon();
    }

    private static void reportSource() {
        switch (SourceBootstrap.getStatus()) {
            case READY:
                try {
                    Class.forName(SkarrierMobsSource.MARKER_CLASS, false, CommonProxy.class.getClassLoader());
                    MobBackportOne.LOG.info("Converted Skarrier Mobs {} is loaded", SourceArtifact.VERSION);
                } catch (ClassNotFoundException e) {
                    MobBackportOne.LOG.error("The converted Skarrier Mobs jar is missing its classes", e);
                }
                break;
            case NOT_DOWNLOADED:
            case WRONG_HASH:
                MobBackportOne.LOG.warn(
                    "Skarrier Mobs {} is downloading from CurseForge. Restart the game once it's done to get its content",
                    SourceArtifact.VERSION);
                break;
            case FAILED:
                MobBackportOne.LOG
                    .error("Skarrier Mobs couldn't be prepared, so its content is off. See the error above");
                break;
        }
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {}

    public void serverStarting(FMLServerStartingEvent event) {
        if (MobBackportOne.isDebugMode()) event.registerServerCommand(new DebugCommand());
    }
}
