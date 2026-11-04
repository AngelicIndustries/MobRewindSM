package industries.angelic.mobbackportone.bridge.geckolib.renderer;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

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

    /**
     * Applies the converted renderer's render type. Salamander's own translucent path is for invisible entities and
     * turns off depth writes, so it's only used for those.
     */
    @Override
    protected void renderGeoModel(T animatable, float red, float green, float blue, float alpha, boolean translucent) {
        RenderType type = this.getRenderType(animatable, getEntityTexture(animatable), null, 0.0F);
        if (type == null || translucent) {
            super.renderGeoModel(animatable, red, green, blue, alpha, translucent);
            return;
        }

        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int blendSource = GL11.glGetInteger(GL11.GL_BLEND_SRC);
        int blendDestination = GL11.glGetInteger(GL11.GL_BLEND_DST);
        int alphaFunction = GL11.glGetInteger(GL11.GL_ALPHA_TEST_FUNC);
        float alphaReference = GL11.glGetFloat(GL11.GL_ALPHA_TEST_REF);
        float lightX = OpenGlHelper.lastBrightnessX;
        float lightY = OpenGlHelper.lastBrightnessY;
        try {
            if (!type.cull) GL11.glDisable(GL11.GL_CULL_FACE);
            if (type.translucent) {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glAlphaFunc(GL11.GL_GREATER, 1 / 255.0F);
                if (type.emissive) {
                    GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
                    GL11.glDepthMask(false);
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
                } else {
                    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                }
            }
            super.renderGeoModel(animatable, red, green, blue, alpha, false);
        } finally {
            setEnabled(GL11.GL_BLEND, blend);
            setEnabled(GL11.GL_CULL_FACE, cull);
            GL11.glDepthMask(depthMask);
            GL11.glBlendFunc(blendSource, blendDestination);
            GL11.glAlphaFunc(alphaFunction, alphaReference);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
        }
    }

    private static void setEnabled(int capability, boolean enabled) {
        if (enabled) GL11.glEnable(capability);
        else GL11.glDisable(capability);
    }
}
