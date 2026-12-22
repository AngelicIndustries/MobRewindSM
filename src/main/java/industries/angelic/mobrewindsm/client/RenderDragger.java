package industries.angelic.mobrewindsm.client;

import net.minecraft.util.ResourceLocation;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;

import industries.angelic.mobrewindsm.common.dragger.Dragger;

public final class RenderDragger extends GeoEntityRenderer<Dragger> {

    private static final ResourceLocation ALPHA = new ResourceLocation(
        "mobrewindsm:textures/entities/dragger_alpha.png");
    private static final ResourceLocation EYES = new ResourceLocation(
        "mobrewindsm:textures/entities/dragger_fullbright.png");

    public RenderDragger() {
        super(new RuntimeModel<Dragger>("dragger") {

            @Override
            public ResourceLocation getTextureResource(Dragger mob) {
                return mob.alpha() ? ALPHA : super.getTextureResource(mob);
            }

            @Override
            public void setCustomAnimations(Dragger mob, long id, ModelPose pose, float partial) {
                lookAt(mob, pose, "head1", partial);
            }
        }, .7F);
        addRenderLayer(new AutoGlowingGeoLayer<Dragger>(this) {

            @Override
            protected ResourceLocation getTextureResource(Dragger mob) {
                return EYES;
            }
        });
    }
}
