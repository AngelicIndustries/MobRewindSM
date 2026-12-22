package industries.angelic.mobrewindsm;

import com.geckolib.renderer.GeoEntityRenderer;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewindsm.client.RuntimeModel;
import industries.angelic.mobrewindsm.common.Slither;
import industries.angelic.mobrewindsm.common.SlitherMatriarch;

public final class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(
            Slither.class,
            new GeoEntityRenderer<Slither>(new RuntimeModel<>("slither"), .3F));
        RenderingRegistry.registerEntityRenderingHandler(
            SlitherMatriarch.class,
            new GeoEntityRenderer<SlitherMatriarch>(new RuntimeModel<>("slither_matriarch"), 1F));
    }
}
