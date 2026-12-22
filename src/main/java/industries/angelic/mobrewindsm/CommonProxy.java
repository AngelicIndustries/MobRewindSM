package industries.angelic.mobrewindsm;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.entity.PotionSlots;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.common.LeechingTouch;
import industries.angelic.mobrewindsm.common.Slither;
import industries.angelic.mobrewindsm.common.SlitherBrain;
import industries.angelic.mobrewindsm.common.SlitherItems;
import industries.angelic.mobrewindsm.common.SlitherMatriarch;
import industries.angelic.mobrewindsm.common.dragger.Dragger;
import industries.angelic.mobrewindsm.common.dragger.DraggerBrain;
import industries.angelic.mobrewindsm.common.dragger.SilkBlock;
import industries.angelic.mobrewindsm.common.flore.Flores;
import industries.angelic.mobrewindsm.common.gore.GoreLairs;
import industries.angelic.mobrewindsm.common.gore.GoreMining;
import industries.angelic.mobrewindsm.common.gore.Invulnerite;
import industries.angelic.mobrewindsm.common.gore.TunnelGore;
import industries.angelic.mobrewindsm.common.gore.WrongDeepslate;
import industries.angelic.mobrewindsm.common.grave.Breach;
import industries.angelic.mobrewindsm.common.grave.Breacher;
import industries.angelic.mobrewindsm.common.grave.BreacherSkull;
import industries.angelic.mobrewindsm.common.grave.GraveRitual;
import industries.angelic.mobrewindsm.common.snap.Snap;
import industries.angelic.mobrewindsm.common.snap.SnapBrain;
import industries.angelic.mobrewindsm.common.snap.SnapEgg;
import industries.angelic.mobrewindsm.common.snap.SnapTrap;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;
import industries.angelic.mobrewindsm.common.trawler.Trawler;
import industries.angelic.mobrewindsm.common.trawler.TrawlerBrain;
import industries.angelic.mobrewindsm.common.trawler.TrawlerItems;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;
import industries.angelic.mobrewindsm.common.trawler.Workshop;

public class CommonProxy implements IGuiHandler {

    @Override
    public Workshop.Menu getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == 0 && world.getTileEntity(x, y, z) instanceof Workshop.Inventory tile
            ? new Workshop.Menu(player, tile)
            : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(Config.class);
        } catch (ConfigException e) {
            throw new IllegalStateException("Cannot load Mob Rewind: SM configuration", e);
        }
        PotionSlots.ensureCapacity(128);
        new PotionSlots("config/mobrewindsm/mobrewindsm.cfg")
            .add("general.leechingTouchPotionId", Config.leechingTouchPotionId, 1, 127)
            .add("general.defenceBoostPotionId", Config.defenceBoostPotionId, 1, 127)
            .add("general.crumblingImmunityPotionId", Config.crumblingImmunityPotionId, 1, 127)
            .add("general.pauldronPotionId", Config.pauldronPotionId, 1, 127)
            .check();
        MinecraftForge.EVENT_BUS.register(new LeechingTouch(Config.leechingTouchPotionId));
        SlitherItems.register();

        EntityRegistry.registerModEntity(Slither.class, "slither", 0, MobRewindSM.instance, 64, 3, true);
        EntityRegistry
            .registerModEntity(SlitherMatriarch.class, "slither_matriarch", 1, MobRewindSM.instance, 64, 3, true);
        Replacements.own("mobrewindsm.slither", Slither.class, SlitherBrain.create(false));
        Replacements.own("mobrewindsm.slither_matriarch", SlitherMatriarch.class, SlitherBrain.create(true));
        SnapEgg.register();
        EntityRegistry.registerModEntity(Snap.class, "snap", 2, MobRewindSM.instance, 64, 3, true);
        EntityRegistry.registerModEntity(SnapTrap.class, "snap_trap", 3, MobRewindSM.instance, 64, 3, true);
        Replacements.own("mobrewindsm.snap", Snap.class, SnapBrain.wild());
        Replacements.own("mobrewindsm.snap_trap", SnapTrap.class, SnapBrain.trap());
        if (Config.snaps) {
            EntityRegistry.addSpawn(
                Snap.class,
                20,
                3,
                5,
                EnumCreatureType.monster,
                BiomeGenBase.desert,
                BiomeGenBase.desertHills);
        }

        TrawlerItems.register();
        SilkBlock.register();
        GraveRitual.register();
        GameRegistry.registerBlock(BreacherSkull.BLOCK, "breacher_skull");
        EntityRegistry.registerModEntity(Breacher.class, "breacher", 12, MobRewindSM.instance, 64, 3, true);
        EntityRegistry
            .registerModEntity(Breach.class, "breacher_block_destroyer", 13, MobRewindSM.instance, 32, 1, true);
        Replacements.own("mobrewindsm.breacher", Breacher.class, Breacher.BEHAVIOR);
        ItemMobSpawnEgg breacherEgg = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "breacher",
            -11772606,
            -14147303,
            Breacher::new,
            () -> Config.breachers);
        GameRegistry.registerItem(breacherEgg, "breacher_spawn_egg");
        breacherEgg.registerDispenserBehavior();
        EntityRegistry.registerModEntity(Dragger.class, "dragger", 11, MobRewindSM.instance, 64, 3, true);
        Replacements.own("mobrewindsm.dragger", Dragger.class, DraggerBrain.BEHAVIOR);
        ItemMobSpawnEgg draggerEgg = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "dragger",
            -11716565,
            -14873074,
            Dragger::new,
            () -> Config.draggers);
        GameRegistry.registerItem(draggerEgg, "dragger_spawn_egg");
        draggerEgg.registerDispenserBehavior();
        BlockCooldown.register();
        MinecraftForge.EVENT_BUS.register(new BlockCooldown());
        MinecraftForge.EVENT_BUS.register(new TrawlerWorld.Events());
        MinecraftForge.EVENT_BUS.register(new ShellEffects());
        NetworkRegistry.INSTANCE.registerGuiHandler(MobRewindSM.instance, this);
        EntityRegistry.registerModEntity(Trawler.class, "trawler", 4, MobRewindSM.instance, 64, 3, true);
        Replacements.own("mobrewindsm.trawler", Trawler.class, TrawlerBrain.BEHAVIOR);
        if (Config.trawlers) {
            for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
                if (biome == BiomeGenBase.mesa || biome != null && biome.biomeID == 165)
                    EntityRegistry.addSpawn(Trawler.class, 10, 1, 1, EnumCreatureType.monster, biome);
            }
        }

        WrongDeepslate.register();
        Flores.register();
        Invulnerite.register();
        if (Config.tunnelGores) GoreLairs.register();
        EntityRegistry.registerModEntity(TunnelGore.class, "tunnel_gore", 5, MobRewindSM.instance, 256, 3, true);
        Replacements.own("mobrewindsm.tunnel_gore", TunnelGore.class, TunnelGore.BRAIN);
        ItemMobSpawnEgg goreEgg = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "tunnel_gore",
            -15330025,
            -12501181,
            TunnelGore::new,
            () -> Config.tunnelGores);
        GameRegistry.registerItem(goreEgg, "tunnel_gore_spawn_egg");
        goreEgg.registerDispenserBehavior();
        if (Config.tunnelGores) MinecraftForge.EVENT_BUS.register(new GoreMining());

        if (!Config.slithers) return;
        MinecraftForge.EVENT_BUS.register(this);
        // Both modern swamp variants mapped to these two biomes in the original project.
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null || (biome.biomeID != 6 && biome.biomeID != 134)) continue;
            EntityRegistry.addSpawn(Slither.class, 120, 1, 3, EnumCreatureType.monster, biome);
            EntityRegistry.addSpawn(SlitherMatriarch.class, 80, 1, 1, EnumCreatureType.monster, biome);
        }
        MobRewindSM.debug("Registered Slither family");
    }

    // Only natural spawns form groups. Eggs, summons and the brood itself bypass this event.
    @SubscribeEvent
    public void onNaturalSpawn(LivingSpawnEvent.SpecialSpawn event) {
        if (event.entityLiving.getClass() == Slither.class) {
            ((Slither) event.entityLiving).formGroup();
        }
    }
}
