package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

import org.lwjgl.opengl.GL11;

import industries.angelic.mobrewindsm.common.gore.TunnelGore;

public final class RenderTunnelGore extends RenderLiving {

    private static final Model MODEL = new Model();
    private static final ResourceLocation[] TEXTURES = { skin(""), skin("_fullbright1"), skin("_fullbright2"),
        skin("_fullbright3") };

    private static ResourceLocation skin(String layer) {
        return new ResourceLocation("mobrewindsm", "textures/entities/tunnel_gore" + layer + ".png");
    }

    public RenderTunnelGore() {
        super(MODEL, 5);
    }

    public static Vec3 eyeOffset(TunnelGore mob) {
        MODEL.pose(mob, mob.ticksExisted);
        // Center of the eye strip on the front face of head1, in model pixels.
        Vec3 point = Vec3.createVectorHelper(0, -2.5, -53);
        transform(point, MODEL.mesh.bones.get("head1"));
        transform(point, MODEL.mesh.bones.get("body1"));

        // Match RendererLivingEntity's model origin, the shaft tilt and the body yaw.
        point.xCoord /= -16;
        point.yCoord = (24 - point.yCoord) / 16 + .0078125 - mob.height / 2;
        point.zCoord /= 16;
        point.rotateAroundX((float) (-mob.incline() * Math.PI / 2));
        point.yCoord += mob.height / 2;
        point.rotateAroundY((float) Math.toRadians(180 - mob.renderYawOffset));
        return point;
    }

    private static void transform(Vec3 point, LayerData.Bone bone) {
        point.xCoord *= bone.sx;
        point.yCoord *= bone.sy;
        point.zCoord *= bone.sz;
        point.rotateAroundX(-bone.rotateAngleX);
        point.rotateAroundY(bone.rotateAngleY);
        point.rotateAroundZ(-bone.rotateAngleZ);
        point.xCoord += bone.rotationPointX;
        point.yCoord += bone.rotationPointY;
        point.zCoord += bone.rotationPointZ;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURES[0];
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partial) {
        super.rotateCorpse(entity, age, yaw, partial);
        int incline = ((TunnelGore) entity).incline();
        if (incline == 0) return;
        GL11.glTranslatef(0, entity.height / 2, 0);
        GL11.glRotatef(90 * incline, 1, 0, 0);
        GL11.glTranslatef(0, -entity.height / 2, 0);
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float stride, float amount, float age, float yaw, float pitch,
        float unit) {
        super.renderModel(entity, stride, amount, age, yaw, pitch, unit);
        TunnelGore mob = (TunnelGore) entity;
        if (mob.isInvisible() || (mob.warning() == 0 && mob.phase() != TunnelGore.Phase.CHARGING)) return;
        float previousX = OpenGlHelper.lastBrightnessX, previousY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDepthMask(false);
            GL11.glColor4f(1, 1, 1, 1);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
            Model model = (Model) mainModel;
            if (mob.warning() > 0) {
                bindTexture(TEXTURES[mob.warning()]);
                model.mesh.root.render(unit);
            }
            if (mob.phase() == TunnelGore.Phase.CHARGING) {
                bindTexture(TEXTURES[3]);
                model.mesh.root.render(unit);
            }
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, previousX, previousY);
            GL11.glPopAttrib();
            bindTexture(TEXTURES[0]);
        }
    }

    private static final class Model extends ModelBase {

        private LayerData mesh;
        private LayerClips clips;

        @Override
        public void render(Entity entity, float stride, float amount, float age, float yaw, float pitch, float unit) {
            pose((TunnelGore) entity, age);
            mesh.root.render(unit);
        }

        void pose(TunnelGore mob, float age) {
            if (clips == null) {
                mesh = new LayerData(this, "Modeltunnel_gore");
                clips = new LayerClips(mesh, "tunnel_goreAnimation");
            }
            float partial = age - mob.ticksExisted;
            for (LayerData.Bone bone : mesh.bones.values()) bone.reset();
            clips.apply("idle", age, 1);
            if (mob.phase() == TunnelGore.Phase.CHARGING)
                clips.apply("charging", mob.animationTicks(false) + partial, 1);
            if (mob.phase() == TunnelGore.Phase.RETRACTING)
                clips.apply("retracting", mob.animationTicks(false) + partial, 1);
            if (mob.damaged()) clips.apply("damaged", mob.animationTicks(true) + partial, 1);
        }
    }
}
