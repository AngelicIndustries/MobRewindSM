package industries.angelic.mobbackportone.bridge.geckolib.renderer;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.geckolib.model.GeoModel;
import industries.angelic.mobbackportone.bridge.mc.client.renderer.MultiBufferSource;
import industries.angelic.mobbackportone.bridge.mc.client.renderer.RenderType;
import industries.angelic.mobbackportone.bridge.mc.client.renderer.entity.EntityRendererContext;
import industries.angelic.mobbackportone.bridge.mojang.blaze3d.vertex.PoseStack;
import industries.angelic.mobbackportone.bridge.mojang.blaze3d.vertex.VertexConsumer;

/**
 * GeckoLib 4's entity renderer on Salamander's. Converted renderers override {@code preRender} and
 * {@code getRenderType}; those run from Salamander's scale and render steps.
 */
@Mirrors("software/bernie/geckolib/renderer/GeoEntityRenderer")
public class GeoEntityRenderer<T extends EntityLivingBase & GeoAnimatable>
    extends com.geckolib.renderer.GeoEntityRenderer<T> {

    /** shadowRadius */
    public float f_114477_;
    private final PoseStack poseStack = new PoseStack();

    public GeoEntityRenderer(EntityRendererContext context, GeoModel<T> model) {
        super(model);
        this.f_114477_ = this.shadowSize;
    }

    @SuppressWarnings("unchecked")
    @Override
    public GeoModel<T> getGeoModel() {
        return (GeoModel<T>) super.getGeoModel();
    }

    /** GeckoLib 4 hook, run before the model is scaled. */
    public void preRender(PoseStack poseStack, Entity animatable, BakedGeoModel model, MultiBufferSource bufferSource,
        VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red,
        float green, float blue, float alpha) {}

    /** GeckoLib 4 hook; a translucent type makes Salamander render with blending. */
    public RenderType getRenderType(GeoAnimatable animatable, ResourceLocation texture, MultiBufferSource bufferSource,
        float partialTick) {
        return null;
    }

    /** getTextureLocation(Entity) */
    public ResourceLocation m_5478_(Entity entity) {
        return getEntityTexture(entity);
    }

    @Override
    protected void scaleModelForRender(T animatable, float partialTicks, float widthScale, float heightScale) {
        this.shadowSize = this.f_114477_;
        this.preRender(
            poseStack,
            animatable,
            null,
            null,
            null,
            false,
            partialTicks,
            0xF000F0,
            0,
            1.0F,
            1.0F,
            1.0F,
            1.0F);
        super.scaleModelForRender(animatable, partialTicks, this.scaleWidth, this.scaleHeight);
    }

    @Override
    protected void renderGeoModel(T animatable, float red, float green, float blue, float alpha, boolean translucent) {
        RenderType type = this.getRenderType(animatable, getEntityTexture(animatable), null, 0.0F);
        super.renderGeoModel(animatable, red, green, blue, alpha, translucent || (type != null && type.translucent));
    }
}
