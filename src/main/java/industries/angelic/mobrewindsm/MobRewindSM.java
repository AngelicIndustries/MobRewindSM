package industries.angelic.mobrewindsm;

import java.util.Collections;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.MissingModsException;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.versioning.VersionParser;
import industries.angelic.mobrewindsm.client.ModernSounds;
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.dragger.Dragger;
import industries.angelic.mobrewindsm.common.flore.Flores;
import industries.angelic.mobrewindsm.common.gore.InvulneriteUpgrade;
import industries.angelic.mobrewindsm.common.grave.Breacher;
import industries.angelic.mobrewindsm.common.grave.GraveRitual;

@Mod(
    modid = MobRewindSM.MODID,
    version = Tags.VERSION,
    name = MobRewindSM.MODNAME,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib;required-after:salamander;required-after:behavioral;required-after:angellib@[1.0.4,);required-after:depensurer@[0.0.1,)",
    guiFactory = MobRewindSM.MODGROUP + "." + MobRewindSM.MODID + ".gui.GuiFactory",
    customProperties = { @Mod.CustomProperty(k = "license", v = "LGPLv3"),
        @Mod.CustomProperty(k = "issueTrackerUrl", v = "https://github.com/AngelicIndustries/MobRewindSM/issues") })
public class MobRewindSM {

    public static final String MODID = "mobrewindsm";
    public static final String MODNAME = "Mob Rewind: SM";
    public static final String MODGROUP = "industries.angelic";
    public static final Logger LOG = LogManager.getLogger(MODID);

    private static boolean DEBUG_MODE;

    @Mod.Instance(MODID)
    public static MobRewindSM instance;

    @SidedProxy(
        clientSide = MODGROUP + "." + MODID + ".ClientProxy",
        serverSide = MODGROUP + "." + MODID + ".CommonProxy")
    public static CommonProxy proxy;

    public MobRewindSM() {
        // FML compares snapshot hashes lexically, so check the required API directly.
        if (MobRewindSM.class.getResource("/industries/angelic/behavioral/entity/PotionSlots.class") == null
            || MobRewindSM.class.getResource("/industries/angelic/behavioral/entity/ItemMobSpawnEgg.class") == null) {
            LOG.error("Mob Rewind: SM requires Behavioral 2ea3377-snapshot or a newer compatible build.");
            throw new MissingModsException(
                Collections.singleton(VersionParser.parseVersionReference("behavioral@[2ea3377-snapshot]")));
        }
    }

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        if (event.getSide()
            .isClient()) new ModernSounds();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        DEBUG_MODE = System.getenv("MCMODDING_DEBUG_MODE") != null;
        proxy.preInit(event);
        LOG.info("Loading {} {} (debug mode: {})", MODNAME, Tags.VERSION, isDebugMode());
    }

    @Mod.EventHandler
    public void postInit(cpw.mods.fml.common.event.FMLPostInitializationEvent event) {
        GraveRitual.recipes();
        InvulneriteUpgrade.registerRecipes();
        Flores.spawns();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (!AlphaMob.habitat(biome)) continue;
            if (Config.breachers) EntityRegistry.addSpawn(Breacher.class, 10, 1, 1, EnumCreatureType.monster, biome);
            if (Config.draggers) EntityRegistry.addSpawn(Dragger.class, 14, 1, 1, EnumCreatureType.monster, biome);
        }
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
