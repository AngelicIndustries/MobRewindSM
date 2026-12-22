package industries.angelic.mobrewindsm.client;

import net.minecraft.util.ResourceLocation;

import com.geckolib.renderer.GeoEntityRenderer;

import industries.angelic.mobrewindsm.common.wild.Burrower;

public final class RenderBurrower extends GeoEntityRenderer<Burrower> {

    private static final ResourceLocation BURIED = new ResourceLocation(
        "mobrewindsm:textures/entities/eater_burrowing.png");

    public RenderBurrower(String name, float shadow) {
        super(new RuntimeModel<Burrower>(name) {

            @Override
            public ResourceLocation getTextureResource(Burrower mob) {
                return mob.buried() ? BURIED : super.getTextureResource(mob);
            }
        }, shadow);
    }
}
