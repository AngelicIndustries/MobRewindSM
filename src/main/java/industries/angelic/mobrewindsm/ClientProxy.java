package industries.angelic.mobrewindsm;

import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.geckolib.renderer.GeoEntityRenderer;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewindsm.client.DraggerWeb;
import industries.angelic.mobrewindsm.client.FloreModel;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.client.GraveParticles;
import industries.angelic.mobrewindsm.client.GrowlShakes;
import industries.angelic.mobrewindsm.client.LayerRenderer;
import industries.angelic.mobrewindsm.client.RenderDragger;
import industries.angelic.mobrewindsm.client.RenderTrawler;
import industries.angelic.mobrewindsm.client.RenderTunnelGore;
import industries.angelic.mobrewindsm.client.RenderZombiflore;
import industries.angelic.mobrewindsm.client.RuntimeModel;
import industries.angelic.mobrewindsm.client.SkullModel;
import industries.angelic.mobrewindsm.client.WorkshopScreen;
import industries.angelic.mobrewindsm.common.Slither;
import industries.angelic.mobrewindsm.common.SlitherMatriarch;
import industries.angelic.mobrewindsm.common.dragger.Dragger;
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

public final class ClientProxy extends CommonProxy {

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Workshop.Menu menu = getServerGuiElement(id, player, world, x, y, z);
        return menu == null ? null : new WorkshopScreen(menu);
    }

    @Optional.Method(modid = "anextratouch")
    private void registerShakes() {
        MinecraftForge.EVENT_BUS.register(new GrowlShakes());
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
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

        BreacherSkull.renderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new SkullModel());
        RenderingRegistry.registerEntityRenderingHandler(Breacher.class, new LayerRenderer("breacher", 1.1F));
        MinecraftForge.EVENT_BUS.register(new DraggerWeb());
        RenderingRegistry.registerEntityRenderingHandler(Dragger.class, new RenderDragger());
        MinecraftForge.EVENT_BUS.register(new FloreParticles());
        RenderingRegistry.registerEntityRenderingHandler(
            Carniflore.class,
            new GeoEntityRenderer<Carniflore>(new FloreModel<>("carniflore"), 1.1F));
        RenderingRegistry.registerEntityRenderingHandler(
            FloreHead.class,
            new GeoEntityRenderer<FloreHead>(new FloreModel<>("flore_head"), .5F));
        RenderingRegistry.registerEntityRenderingHandler(Zombiflore.class, new RenderZombiflore());
        RenderingRegistry.registerEntityRenderingHandler(FloreSpit.class, new RenderSnowball(Items.slime_ball));
        if (Loader.isModLoaded("anextratouch")) registerShakes();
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
