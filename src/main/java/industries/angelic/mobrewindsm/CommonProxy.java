package industries.angelic.mobrewindsm;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.entity.PotionSlots;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.common.Achievements;
import industries.angelic.mobrewindsm.common.LeechingTouch;
import industries.angelic.mobrewindsm.common.ResistantArmor;
import industries.angelic.mobrewindsm.common.Slither;
import industries.angelic.mobrewindsm.common.SlitherBrain;
import industries.angelic.mobrewindsm.common.SlitherItems;
import industries.angelic.mobrewindsm.common.SlitherMatriarch;
import industries.angelic.mobrewindsm.common.dragger.Dragger;
import industries.angelic.mobrewindsm.common.dragger.DraggerBrain;
import industries.angelic.mobrewindsm.common.dragger.SilkBlock;
import industries.angelic.mobrewindsm.common.endorah.Endorah;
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
import industries.angelic.mobrewindsm.common.living.LivingArmor;
import industries.angelic.mobrewindsm.common.snap.Snap;
import industries.angelic.mobrewindsm.common.snap.SnapBrain;
import industries.angelic.mobrewindsm.common.snap.SnapEgg;
import industries.angelic.mobrewindsm.common.snap.SnapTrap;
import industries.angelic.mobrewindsm.common.steel.DeepAlloy;
import industries.angelic.mobrewindsm.common.steel.Steel;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;
import industries.angelic.mobrewindsm.common.trawler.Trawler;
import industries.angelic.mobrewindsm.common.trawler.TrawlerBrain;
import industries.angelic.mobrewindsm.common.trawler.TrawlerItems;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;
import industries.angelic.mobrewindsm.common.trawler.Workshop;
import industries.angelic.mobrewindsm.common.wild.BlaringHorn;
import industries.angelic.mobrewindsm.common.wild.Burrowers;
import industries.angelic.mobrewindsm.common.wild.Cold;
import industries.angelic.mobrewindsm.common.wild.Forests;
import industries.angelic.mobrewindsm.common.wild.Inferno;
import industries.angelic.mobrewindsm.common.wild.Istukan;
import industries.angelic.mobrewindsm.common.wild.NetherGear;
import industries.angelic.mobrewindsm.common.wild.Oceans;
import industries.angelic.mobrewindsm.common.wild.OuterEnd;
import industries.angelic.mobrewindsm.common.wild.Quakes;
import industries.angelic.mobrewindsm.common.wild.Raider;
import industries.angelic.mobrewindsm.common.wild.Relics;
import industries.angelic.mobrewindsm.common.wild.StoneCircle;
import industries.angelic.mobrewindsm.common.wild.Swamps;
import industries.angelic.mobrewindsm.common.wild.ToolCoatings;
import industries.angelic.mobrewindsm.common.wild.Tranquility;
import industries.angelic.mobrewindsm.common.wild.WildMobs;
import industries.angelic.mobrewindsm.common.wild.WretchedGear;

public class CommonProxy implements IGuiHandler {

    @Override
    public Workshop.Menu getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return Config.workshop && id == 0 && world.getTileEntity(x, y, z) instanceof Workshop.Inventory tile
            ? new Workshop.Menu(player, tile)
            : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    public void preInit(FMLPreInitializationEvent event) {
        PotionSlots.forRegistry("config/mobrewindsm/mobrewindsm.cfg", 128)
            .add("general.contagionPotionId", Config.contagionPotionId, 1, 127)
            .add("general.venomPotionId", Config.venomPotionId, 1, 127)
            .add("general.dolphinsGracePotionId", Config.dolphinsGracePotionId, 1, 127)
            .add("general.tranquilityPotionId", Config.tranquilityPotionId, 1, 127)
            .add("general.dazePotionId", Config.dazePotionId, 1, 127)
            .add("general.fireHexPotionId", Config.fireHexPotionId, 1, 127)
            .add("general.televitalityPotionId", Config.televitalityPotionId, 1, 127)
            .add("general.instabilityPotionId", Config.instabilityPotionId, 1, 127)
            .add("general.voidfirePotionId", Config.voidfirePotionId, 1, 127)
            .add("general.stoneAffinityPotionId", Config.stoneAffinityPotionId, 1, 127)
            .add("general.blessingOfTheBuilderPotionId", Config.blessingOfTheBuilderPotionId, 1, 127)
            .add("general.blessingOfTheGiverPotionId", Config.blessingOfTheGiverPotionId, 1, 127)
            .add("general.gildedTouchPotionId", Config.gildedTouchPotionId, 1, 127)
            .add("general.divineBarrierPotionId", Config.divineBarrierPotionId, 1, 127)
            .add("general.curseOfTheHarmPotionId", Config.curseOfTheHarmPotionId, 1, 127)
            .add("general.curseOfTheDrowningPotionId", Config.curseOfTheDrowningPotionId, 1, 127)
            .add("general.curseOfUndeathPotionId", Config.curseOfUndeathPotionId, 1, 127)
            .add("general.curseOfTheLightningPotionId", Config.curseOfTheLightningPotionId, 1, 127)
            .add("general.mindburnPotionId", Config.mindburnPotionId, 1, 127)
            .add("general.levitationPotionId", Config.levitationPotionId, 1, 127)
            .add("general.slowFallingPotionId", Config.slowFallingPotionId, 1, 127)
            .add("general.infernalCrownPotionId", Config.infernalCrownPotionId, 1, 127)
            .add("general.resisteelSlowPotionId", Config.resisteelSlowPotionId, 1, 127)
            .add("general.resisteelDamagePotionId", Config.resisteelDamagePotionId, 1, 127)
            .add("general.morgensternSlowPotionId", Config.morgensternSlowPotionId, 1, 127)
            .add("general.wardensMightPotionId", Config.wardensMightPotionId, 1, 127)
            .add("general.leechingTouchPotionId", Config.leechingTouchPotionId, 1, 127)
            .add("general.defenceBoostPotionId", Config.defenceBoostPotionId, 1, 127)
            .add("general.crumblingImmunityPotionId", Config.crumblingImmunityPotionId, 1, 127)
            .add("general.pauldronPotionId", Config.pauldronPotionId, 1, 127)
            .add("general.armorCrumblingPotionId", Config.armorCrumblingPotionId, 1, 127)
            .add("general.hemorrhagePotionId", Config.hemorrhagePotionId, 1, 127)
            .add("general.acidPotionId", Config.acidPotionId, 1, 127)
            .add("general.frostbitePotionId", Config.frostbitePotionId, 1, 127)
            .add("general.frostbiteLossPotionId", Config.frostbiteLossPotionId, 1, 127)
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
        TrawlerItems.register();
        SilkBlock.register();
        GraveRitual.register();
        LivingArmor.register();
        WildMobs.register();
        Burrowers.register();
        Cold.register();
        NetherGear.register();
        if (DeferredContent.RELICS || DeferredContent.TOTEMS) Relics.register();
        Steel.register();
        DeepAlloy.register();
        Forests.register();
        Swamps.register();
        Quakes.register();
        Raider.register();
        Istukan.register();
        StoneCircle.register();
        Oceans.register();
        Tranquility.register();
        BlaringHorn.register();
        Inferno.register();
        OuterEnd.register();
        if (Config.achievements) Achievements.register();
        Endorah.register();
        ToolCoatings.register();
        WretchedGear.register();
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
            () -> Config.spawnEggs && Config.breachers);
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
            () -> Config.spawnEggs && Config.draggers);
        GameRegistry.registerItem(draggerEgg, "dragger_spawn_egg");
        draggerEgg.registerDispenserBehavior();
        BlockCooldown.register();
        MinecraftForge.EVENT_BUS.register(new BlockCooldown());
        MinecraftForge.EVENT_BUS.register(new TrawlerWorld.Events());
        MinecraftForge.EVENT_BUS.register(new ShellEffects());
        MinecraftForge.EVENT_BUS.register(new ResistantArmor.Equipment());
        if (Config.workshop) NetworkRegistry.INSTANCE.registerGuiHandler(MobRewindSM.instance, this);
        EntityRegistry.registerModEntity(Trawler.class, "trawler", 4, MobRewindSM.instance, 64, 3, true);
        Replacements.own("mobrewindsm.trawler", Trawler.class, TrawlerBrain.BEHAVIOR);
        WrongDeepslate.register();
        Flores.register();
        Invulnerite.register();
        if (Config.tunnelGores && Config.tunnelGoreLairs && Config.wrongDeepslate) GoreLairs.register();
        EntityRegistry.registerModEntity(TunnelGore.class, "tunnel_gore", 5, MobRewindSM.instance, 256, 3, true);
        Replacements.own("mobrewindsm.tunnel_gore", TunnelGore.class, TunnelGore.BRAIN);
        ItemMobSpawnEgg goreEgg = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "tunnel_gore",
            -15330025,
            -12501181,
            TunnelGore::new,
            () -> Config.spawnEggs && Config.tunnelGores);
        GameRegistry.registerItem(goreEgg, "tunnel_gore_spawn_egg");
        goreEgg.registerDispenserBehavior();
        if (Config.tunnelGores) MinecraftForge.EVENT_BUS.register(new GoreMining());

        if (!Config.slithers) return;
        MinecraftForge.EVENT_BUS.register(this);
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
