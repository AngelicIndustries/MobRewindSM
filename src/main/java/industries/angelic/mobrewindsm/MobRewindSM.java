package industries.angelic.mobrewindsm;

import java.util.Collections;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.MissingModsException;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.versioning.VersionParser;
import industries.angelic.mobrewindsm.client.ModernSounds;
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.dragger.Dragger;
import industries.angelic.mobrewindsm.common.flore.Flores;
import industries.angelic.mobrewindsm.common.gore.InvulneriteUpgrade;
import industries.angelic.mobrewindsm.common.grave.Breacher;
import industries.angelic.mobrewindsm.common.grave.GraveRitual;
import industries.angelic.mobrewindsm.common.steel.DeepAlloy;
import industries.angelic.mobrewindsm.common.steel.Steel;
import industries.angelic.mobrewindsm.common.wild.Blare;
import industries.angelic.mobrewindsm.common.wild.BlaringHorn;
import industries.angelic.mobrewindsm.common.wild.Bowlder;
import industries.angelic.mobrewindsm.common.wild.Burrower;
import industries.angelic.mobrewindsm.common.wild.Cold;
import industries.angelic.mobrewindsm.common.wild.Forests;
import industries.angelic.mobrewindsm.common.wild.HeartSocket;
import industries.angelic.mobrewindsm.common.wild.IceMob;
import industries.angelic.mobrewindsm.common.wild.Inferno;
import industries.angelic.mobrewindsm.common.wild.NetherGear;
import industries.angelic.mobrewindsm.common.wild.Oceans;
import industries.angelic.mobrewindsm.common.wild.OuterEnd;
import industries.angelic.mobrewindsm.common.wild.Quake;
import industries.angelic.mobrewindsm.common.wild.Quakes;
import industries.angelic.mobrewindsm.common.wild.Relics;
import industries.angelic.mobrewindsm.common.wild.Serene;
import industries.angelic.mobrewindsm.common.wild.Swamps;
import industries.angelic.mobrewindsm.common.wild.Tranquility;
import industries.angelic.mobrewindsm.common.wild.Viruleon;
import industries.angelic.mobrewindsm.common.wild.Wretch;
import industries.angelic.mobrewindsm.common.wild.WretchedGear;
import industries.angelic.mobrewindsm.common.wild.Wrought;

@Mod(
    modid = MobRewindSM.MODID,
    version = Tags.VERSION,
    name = MobRewindSM.MODNAME,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib;required-after:salamander;required-after:behavioral;required-after:angellib@[1.0.4,);required-after:depensurer@[0.0.1,)",
    guiFactory = MobRewindSM.MODGROUP + "." + MobRewindSM.MODID + ".gui.GuiFactory",
    customProperties = { @Mod.CustomProperty(k = "license", v = "LGPLv3"),
        @Mod.CustomProperty(k = "issueTrackerUrl", v = "https://github.com/AngelicIndustries/MobRewindSM/issues"),
        @Mod.CustomProperty(k = "iconFile", v = "assets/mobrewindsm/logo.png"),
        @Mod.CustomProperty(k = "backgroundFile", v = "assets/mobrewindsm/background.png") })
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
        try {
            ClassLoader loader = MobRewindSM.class.getClassLoader();
            Class.forName("industries.angelic.behavioral.entity.PotionSlots", false, loader)
                .getMethod("forRegistry", String.class, int.class);
            Class.forName("industries.angelic.behavioral.entity.ItemMobSpawnEgg", false, loader);
        } catch (ReflectiveOperationException e) {
            LOG.error("Mob Rewind: SM requires Behavioral 53108de-snapshot or a newer compatible build.");
            throw new MissingModsException(
                Collections.singleton(VersionParser.parseVersionReference("behavioral@[53108de-snapshot]")));
        }
    }

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        try {
            ConfigurationManager.registerConfig(Config.class);
        } catch (ConfigException e) {
            throw new IllegalStateException("Cannot load Mob Rewind: SM configuration", e);
        }
        if (Config.enabled && event.getSide()
            .isClient()) new ModernSounds();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        DEBUG_MODE = System.getenv("MCMODDING_DEBUG_MODE") != null;
        if (!Config.enabled) {
            LOG.info("Mob Rewind: SM gameplay is disabled in the config.");
            return;
        }
        proxy.preInit(event);
        LOG.info("Loading {} {} (debug mode: {})", MODNAME, Tags.VERSION, isDebugMode());
    }

    @Mod.EventHandler
    public void postInit(cpw.mods.fml.common.event.FMLPostInitializationEvent event) {
        if (!Config.enabled) return;
        GraveRitual.recipes();
        WretchedGear.recipes();
        if (DeferredContent.TOTEMS) Cold.recipes();
        NetherGear.recipes();
        if (DeferredContent.RELICS || DeferredContent.TOTEMS) Relics.recipes();
        Steel.recipes();
        DeepAlloy.recipes();
        InvulneriteUpgrade.registerRecipes();
        Tranquility.ingredients();
        HeartSocket.recipe();
        BlaringHorn.findDripstone();
        Quakes.bombRecipe();
        if (!Config.naturalSpawns) return;
        Flores.spawns();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome != null) {
                Habitats.spawns(biome);
                Inferno.spawns(biome);
                OuterEnd.spawns(biome);
            }
            if (!AlphaMob.habitat(biome)) continue;
            Forests.spawns(biome);
            Swamps.spawns(biome);
            if (Config.quakes && Quake.desert(biome))
                EntityRegistry.addSpawn(Quake.class, 1, 1, 2, EnumCreatureType.creature, biome);
            if (Config.viruleons && Viruleon.dry(biome))
                EntityRegistry.addSpawn(Viruleon.class, 100, 1, 1, EnumCreatureType.monster, biome);
            Oceans.spawns(biome);
            if (Config.blares && Blare.habitat(biome))
                EntityRegistry.addSpawn(Blare.class, 120, 1, 1, EnumCreatureType.monster, biome);
            if (Config.serenes
                && (biome == BiomeGenBase.birchForest || biome.biomeID == BiomeGenBase.birchForest.biomeID + 128
                    || "Silver Birch Forest".equals(biome.biomeName)
                    || "Old Growth Birch Forest".equals(biome.biomeName)))
                EntityRegistry.addSpawn(Serene.class, 20, 1, 2, EnumCreatureType.creature, biome);
            if (Config.bowlders) EntityRegistry.addSpawn(Bowlder.class, 34, 1, 1, EnumCreatureType.monster, biome);
            if (Config.breachers) EntityRegistry.addSpawn(Breacher.class, 10, 1, 1, EnumCreatureType.monster, biome);
            if (biome.biomeID == 140 || "Frosty Fingers".equals(biome.biomeName)
                || biome == BiomeGenBase.icePlains
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SNOWY)
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.COLD)) {
                if (Config.frosts)
                    EntityRegistry.addSpawn(IceMob.Frost.class, 22, 1, 2, EnumCreatureType.monster, biome);
                if (Config.freezes)
                    EntityRegistry.addSpawn(IceMob.Freeze.class, 10, 1, 1, EnumCreatureType.monster, biome);
            }
            if (Config.eaters) EntityRegistry.addSpawn(Burrower.Eater.class, 60, 1, 3, EnumCreatureType.monster, biome);
            if (Config.gorgers)
                EntityRegistry.addSpawn(Burrower.Gorger.class, 30, 1, 2, EnumCreatureType.monster, biome);
            if (Config.wroughts) EntityRegistry.addSpawn(Wrought.class, 34, 1, 1, EnumCreatureType.monster, biome);
            if (Config.wretches) EntityRegistry.addSpawn(Wretch.class, 14, 1, 1, EnumCreatureType.monster, biome);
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
