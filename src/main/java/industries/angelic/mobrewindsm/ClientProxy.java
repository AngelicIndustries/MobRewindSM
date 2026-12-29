package industries.angelic.mobrewindsm;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.renderer.GeoEntityRenderer;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewindsm.client.BlockLayerModel;
import industries.angelic.mobrewindsm.client.DraggerWeb;
import industries.angelic.mobrewindsm.client.DragonHeadRenderer;
import industries.angelic.mobrewindsm.client.FloreModel;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.client.FrostbiteHearts;
import industries.angelic.mobrewindsm.client.GlowOutline;
import industries.angelic.mobrewindsm.client.GoreProtection;
import industries.angelic.mobrewindsm.client.GraveParticles;
import industries.angelic.mobrewindsm.client.GrowlShakes;
import industries.angelic.mobrewindsm.client.LayerRenderer;
import industries.angelic.mobrewindsm.client.LivingModels;
import industries.angelic.mobrewindsm.client.QuakeCamera;
import industries.angelic.mobrewindsm.client.RenderBurrower;
import industries.angelic.mobrewindsm.client.RenderDragger;
import industries.angelic.mobrewindsm.client.RenderDripstone;
import industries.angelic.mobrewindsm.client.RenderEndorah;
import industries.angelic.mobrewindsm.client.RenderTrawler;
import industries.angelic.mobrewindsm.client.RenderTunnelGore;
import industries.angelic.mobrewindsm.client.RenderZombiflore;
import industries.angelic.mobrewindsm.client.RuntimeModel;
import industries.angelic.mobrewindsm.client.WorkshopScreen;
import industries.angelic.mobrewindsm.client.WretchedModels;
import industries.angelic.mobrewindsm.common.Slither;
import industries.angelic.mobrewindsm.common.SlitherMatriarch;
import industries.angelic.mobrewindsm.common.dragger.Dragger;
import industries.angelic.mobrewindsm.common.endorah.EnderProjectile;
import industries.angelic.mobrewindsm.common.flore.Carniflore;
import industries.angelic.mobrewindsm.common.flore.FloreHead;
import industries.angelic.mobrewindsm.common.flore.FloreSpit;
import industries.angelic.mobrewindsm.common.flore.Zombiflore;
import industries.angelic.mobrewindsm.common.gore.TunnelGore;
import industries.angelic.mobrewindsm.common.grave.Breacher;
import industries.angelic.mobrewindsm.common.grave.BreacherSkull;
import industries.angelic.mobrewindsm.common.grave.GraveConstruct;
import industries.angelic.mobrewindsm.common.grave.GraveHazard;
import industries.angelic.mobrewindsm.common.grave.GraveTotem;
import industries.angelic.mobrewindsm.common.snap.Snap;
import industries.angelic.mobrewindsm.common.snap.SnapTrap;
import industries.angelic.mobrewindsm.common.trawler.Trawler;
import industries.angelic.mobrewindsm.common.trawler.Workshop;
import industries.angelic.mobrewindsm.common.wild.AcidShot;
import industries.angelic.mobrewindsm.common.wild.Blare;
import industries.angelic.mobrewindsm.common.wild.Bowlder;
import industries.angelic.mobrewindsm.common.wild.Burrower;
import industries.angelic.mobrewindsm.common.wild.Carnager;
import industries.angelic.mobrewindsm.common.wild.Crimlin;
import industries.angelic.mobrewindsm.common.wild.Dangle;
import industries.angelic.mobrewindsm.common.wild.Dripstone;
import industries.angelic.mobrewindsm.common.wild.EnderShot;
import industries.angelic.mobrewindsm.common.wild.FireBreath;
import industries.angelic.mobrewindsm.common.wild.FreezingShot;
import industries.angelic.mobrewindsm.common.wild.GadCloud;
import industries.angelic.mobrewindsm.common.wild.Gadlisk;
import industries.angelic.mobrewindsm.common.wild.Glowin;
import industries.angelic.mobrewindsm.common.wild.Hellamander;
import industries.angelic.mobrewindsm.common.wild.IceMob;
import industries.angelic.mobrewindsm.common.wild.Istukan;
import industries.angelic.mobrewindsm.common.wild.Krill;
import industries.angelic.mobrewindsm.common.wild.MutatedShoot;
import industries.angelic.mobrewindsm.common.wild.Quake;
import industries.angelic.mobrewindsm.common.wild.Rager;
import industries.angelic.mobrewindsm.common.wild.Roe;
import industries.angelic.mobrewindsm.common.wild.Serene;
import industries.angelic.mobrewindsm.common.wild.Sorcerer;
import industries.angelic.mobrewindsm.common.wild.Stomp;
import industries.angelic.mobrewindsm.common.wild.StoneCircle;
import industries.angelic.mobrewindsm.common.wild.StoneGolem;
import industries.angelic.mobrewindsm.common.wild.TremorBomb;
import industries.angelic.mobrewindsm.common.wild.Viruleon;
import industries.angelic.mobrewindsm.common.wild.VoidArrow;
import industries.angelic.mobrewindsm.common.wild.Voidrake;
import industries.angelic.mobrewindsm.common.wild.Wretch;
import industries.angelic.mobrewindsm.common.wild.Wrought;

public final class ClientProxy extends CommonProxy {

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Workshop.Menu menu = getServerGuiElement(id, player, world, x, y, z);
        return menu == null ? null : new WorkshopScreen(menu);
    }

    @Optional.Method(modid = "anextratouch")
    private void registerExtraTouch() {
        if (Config.cameraShakes) MinecraftForge.EVENT_BUS.register(new GrowlShakes());
        if (Config.quakes && Config.mountCamera) cpw.mods.fml.common.FMLCommonHandler.instance()
            .bus()
            .register(new QuakeCamera());
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        LivingModels.register();
        WretchedModels.register();
        RenderEndorah.register();
        DragonHeadRenderer.register();
        RenderingRegistry.registerEntityRenderingHandler(Istukan.class, new LayerRenderer("istukan", 2.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            Carnager.class,
            new GeoEntityRenderer<Carnager>(new RuntimeModel<Carnager>("carnager") {

                private final ResourceLocation[] skins = { skin(""), skin("_spawner"), skin("_totem"),
                    skin("_spawner_totem") };

                private ResourceLocation skin(String suffix) {
                    return new ResourceLocation("mobrewindsm:textures/entities/carnager" + suffix + ".png");
                }

                @Override
                public ResourceLocation getTextureResource(Carnager mob) {
                    return skins[mob.equipmentFlags()];
                }

                @Override
                public void setCustomAnimations(Carnager mob, long id, ModelPose pose, float partial) {
                    lookAt(mob, pose, "head1", partial);
                }
            }, 2.5F));
        RenderingRegistry.registerEntityRenderingHandler(Sorcerer.class, new LayerRenderer("sorcerer", .5F));
        RenderingRegistry
            .registerEntityRenderingHandler(Rager.class, new GeoEntityRenderer<Rager>(new RuntimeModel<Rager>("rager") {

                private final ResourceLocation angry = new ResourceLocation(
                    "mobrewindsm:textures/entities/rager_enraged.png");

                @Override
                public ResourceLocation getTextureResource(Rager mob) {
                    return mob.enraged() ? angry : super.getTextureResource(mob);
                }

                @Override
                public void setCustomAnimations(Rager mob, long id, ModelPose pose, float partial) {
                    lookAt(mob, pose, "head1", partial);
                }
            }, .3F));
        if (Config.quakes) cpw.mods.fml.common.FMLCommonHandler.instance()
            .bus()
            .register(new Stomp.Input());
        RenderingRegistry.registerEntityRenderingHandler(Quake.class, new LayerRenderer("quake", 2.1F));
        RenderingRegistry
            .registerEntityRenderingHandler(TremorBomb.Lit.class, new LayerRenderer("tremor_bomb_entity", 1));
        RenderingRegistry.registerEntityRenderingHandler(Viruleon.class, new LayerRenderer("viruleon", 1.6F));
        RenderingRegistry.registerEntityRenderingHandler(Voidrake.class, new LayerRenderer("voidrake", 2));
        RenderingRegistry.registerEntityRenderingHandler(VoidArrow.class, new RenderArrow() {

            private final ResourceLocation skin = new ResourceLocation(
                "mobrewindsm",
                "textures/entities/void_arrow_projectile.png");

            @Override
            protected ResourceLocation getEntityTexture(EntityArrow entity) {
                return skin;
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(Roe.class, new LayerRenderer("roe", .3F));
        RenderingRegistry.registerEntityRenderingHandler(Roe.Summon.class, new LayerRenderer("roe", .3F));
        RenderingRegistry.registerEntityRenderingHandler(Hellamander.class, new LayerRenderer("hellamander", 1.4F));
        RenderingRegistry.registerEntityRenderingHandler(Crimlin.class, new LayerRenderer("crimlin", .7F));
        RenderingRegistry.registerEntityRenderingHandler(
            Blare.class,
            new GeoEntityRenderer<Blare>(new RuntimeModel<>("blare"), .5F));
        RenderingRegistry.registerEntityRenderingHandler(Dripstone.class, new RenderDripstone());
        RenderingRegistry.registerEntityRenderingHandler(Serene.class, new LayerRenderer("serene", .3F));
        RenderingRegistry.registerEntityRenderingHandler(
            Krill.class,
            new GeoEntityRenderer<Krill>(new RuntimeModel<>("krill"), .4F));
        RenderingRegistry.registerEntityRenderingHandler(
            Bowlder.class,
            new GeoEntityRenderer<Bowlder>(new RuntimeModel<>("bowlder"), 1.2F));
        RenderingRegistry.registerEntityRenderingHandler(GadCloud.class, new LayerRenderer("gad_cloud", 0F));
        RenderingRegistry.registerEntityRenderingHandler(Gadlisk.class, new LayerRenderer("gadlisk", 0F));
        RenderingRegistry.registerEntityRenderingHandler(Dangle.class, new LayerRenderer("dangle", 1F));
        RenderingRegistry.registerEntityRenderingHandler(Glowin.class, new LayerRenderer("glowin", .5F));
        if (Config.glowins) MinecraftForge.EVENT_BUS.register(new GlowOutline());
        MinecraftForge.EVENT_BUS.register(new GoreProtection());
        RenderingRegistry.registerEntityRenderingHandler(IceMob.Frost.class, new LayerRenderer("frost", .2F));
        RenderingRegistry.registerEntityRenderingHandler(IceMob.Freeze.class, new LayerRenderer("freeze", .3F));
        Render particlesOnly = new Render() {

            @Override
            public void doRender(Entity entity, double x, double y, double z, float yaw, float partial) {}

            @Override
            protected ResourceLocation getEntityTexture(Entity entity) {
                return null;
            }
        };
        RenderingRegistry.registerEntityRenderingHandler(MutatedShoot.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(Carnager.Shard.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(EnderProjectile.Blast.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(EnderProjectile.Big.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(EnderProjectile.Bullet.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(EnderProjectile.Flame.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(FreezingShot.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(FireBreath.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(EnderShot.Blast.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(EnderShot.Breath.class, particlesOnly);
        RenderingRegistry.registerEntityRenderingHandler(Burrower.Eater.class, new RenderBurrower("eater", .8F));
        RenderingRegistry.registerEntityRenderingHandler(Burrower.Gorger.class, new RenderBurrower("gorger", 1.6F));
        RenderingRegistry.registerEntityRenderingHandler(AcidShot.class, new RenderSnowball(Items.slime_ball));
        MinecraftForge.EVENT_BUS.register(new GraveParticles());
        RenderingRegistry
            .registerEntityRenderingHandler(GraveConstruct.class, new LayerRenderer("grave_construct", 1F));
        RenderingRegistry.registerEntityRenderingHandler(
            GraveConstruct.Melee.class,
            new LayerRenderer("grave_construct_phase_melee", 1.4F));
        RenderingRegistry.registerEntityRenderingHandler(
            GraveConstruct.Ranged.class,
            new LayerRenderer("grave_construct_phase_ranged", 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(GraveTotem.class, new LayerRenderer("grave_totem", 0.5F));
        RenderingRegistry
            .registerEntityRenderingHandler(GraveTotem.Melee.class, new LayerRenderer("grave_totem_melee", 0.5F));
        RenderingRegistry
            .registerEntityRenderingHandler(GraveTotem.Ranged.class, new LayerRenderer("grave_totem_ranged", 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(GraveHazard.class, new LayerRenderer("grave_skull", 0F));
        RenderingRegistry
            .registerEntityRenderingHandler(GraveHazard.Big.class, new LayerRenderer("grave_skull_big", 0F));
        RenderingRegistry.registerEntityRenderingHandler(GraveHazard.Spike.class, new LayerRenderer("grave_spike", 0F));

        RenderingRegistry.registerEntityRenderingHandler(Wrought.class, new LayerRenderer("wrought", 1.9F));
        RenderingRegistry.registerEntityRenderingHandler(Wretch.class, new LayerRenderer("wretch", 2.4F));
        BreacherSkull.renderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new BlockLayerModel("breacher_skull", BreacherSkull.renderId, true));
        for (StoneCircle.Unfinished stage : StoneCircle.STAGES) {
            stage.renderer = RenderingRegistry.getNextAvailableRenderId();
            RenderingRegistry.registerBlockHandler(new BlockLayerModel(stage.name(), stage.renderer, false));
        }
        RenderingRegistry.registerEntityRenderingHandler(StoneGolem.class, new LayerRenderer("stone_golem", .5F));
        RenderingRegistry.registerEntityRenderingHandler(Breacher.class, new LayerRenderer("breacher", 1.1F));
        MinecraftForge.EVENT_BUS.register(new DraggerWeb());
        RenderingRegistry.registerEntityRenderingHandler(Dragger.class, new RenderDragger());
        MinecraftForge.EVENT_BUS.register(new FloreParticles());
        MinecraftForge.EVENT_BUS.register(new FrostbiteHearts());
        RenderingRegistry.registerEntityRenderingHandler(
            Carniflore.class,
            new GeoEntityRenderer<Carniflore>(new FloreModel<>("carniflore"), 1.1F));
        RenderingRegistry.registerEntityRenderingHandler(
            FloreHead.class,
            new GeoEntityRenderer<FloreHead>(new FloreModel<>("flore_head"), .5F));
        RenderingRegistry.registerEntityRenderingHandler(Zombiflore.class, new RenderZombiflore());
        RenderingRegistry.registerEntityRenderingHandler(FloreSpit.class, new RenderSnowball(Items.slime_ball));
        if (Loader.isModLoaded("anextratouch")) registerExtraTouch();
        RenderingRegistry.registerEntityRenderingHandler(TunnelGore.class, new RenderTunnelGore());
        RenderingRegistry.registerEntityRenderingHandler(Trawler.class, new RenderTrawler());
        RenderingRegistry
            .registerEntityRenderingHandler(Snap.class, new GeoEntityRenderer<Snap>(new RuntimeModel<>("snap"), 0));
        RenderingRegistry.registerEntityRenderingHandler(
            SnapTrap.class,
            new GeoEntityRenderer<SnapTrap>(new RuntimeModel<>("snap"), 0));
        RenderingRegistry.registerEntityRenderingHandler(
            Slither.class,
            new GeoEntityRenderer<Slither>(new RuntimeModel<>("slither"), .3F));
        RenderingRegistry.registerEntityRenderingHandler(
            SlitherMatriarch.class,
            new GeoEntityRenderer<SlitherMatriarch>(new RuntimeModel<>("slither_matriarch"), 1F));
    }
}
