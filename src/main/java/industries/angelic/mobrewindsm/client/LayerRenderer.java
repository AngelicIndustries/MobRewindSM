package industries.angelic.mobrewindsm.client;

import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.grave.Breacher;
import industries.angelic.mobrewindsm.common.grave.GraveConstruct;

/** Java model layers are decoded from the installed Skarrier jar on first render. */
public final class LayerRenderer extends RenderLiving {

    private final ResourceLocation base;

    public LayerRenderer(String name, float size) {
        super(new Model(name), size);
        base = skin(overlay(name) ? name + "_base" : name);
    }

    private static boolean overlay(String name) {
        return name.equals("grave_skull") || name.equals("grave_spike");
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partial) {
        if (entity instanceof GraveConstruct boss && !boss.isInvisible()) BossStatus.setBossStatus(boss, false);
        super.doRender(entity, x, y, z, yaw, partial);
    }

    private static ResourceLocation skin(String name) {
        return new ResourceLocation(MobRewindSM.MODID, "textures/entities/" + name + ".png");
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return base;
    }

    private static final class Model extends ModelBase {

        private final String name;
        private LayerData mesh;
        private LayerClips clips;
        private final ResourceLocation alpha, glow, shield;

        Model(String name) {
            this.name = name;
            alpha = skin(name + "_alpha");
            glow = skin(
                name.equals("breacher") ? name + "_alpha_fullbright" : overlay(name) ? name : name + "_fullbright");
            shield = skin(name + "_shields");
        }

        @Override
        public void render(Entity entity, float stride, float amount, float age, float yaw, float pitch, float unit) {
            if (mesh == null) {
                mesh = new LayerData(this, "Model" + name);
                if (!name.startsWith("grave_skull")) clips = new LayerClips(mesh, name + "Animation");
            }
            for (LayerData.Bone bone : mesh.bones.values()) bone.reset();
            if (clips != null) clips.apply("idle", age, 1);
            if (entity instanceof GraveConstruct boss) {
                clips.apply("walk", stride, Math.min(1, amount * 3));
                if (boss.action() != GraveConstruct.Action.IDLE) clips.apply(
                    boss.action()
                        .name()
                        .toLowerCase(Locale.ROOT),
                    Math.max(0, boss.actionTime() + age - entity.ticksExisted),
                    1);
                if (boss.powered() && !(boss instanceof GraveConstruct.Ranged)) clips.apply("shields", age, 1);
            }
            if (entity instanceof Breacher mob) {
                if (mob.isSwingInProgress) clips.apply("attack", mob.swingProgressInt + age - mob.ticksExisted, 1);
                clips.apply("walk", stride, Math.min(1, amount));
            }
            mesh.root.render(unit);
            if (!entity.isInvisible() && !(entity instanceof Breacher)) {
                layer(glow, unit, !name.equals("grave_spike"));
                if (entity instanceof GraveConstruct boss && boss.powered() && !(boss instanceof GraveConstruct.Ranged))
                    layer(shield, unit, true);
            }
            if (entity instanceof Breacher mob && mob.alpha() && !entity.isInvisible()) {
                layer(alpha, unit, false);
                layer(glow, unit, true);
            }
        }

        private void layer(ResourceLocation texture, float unit, boolean bright) {
            float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
            GL11.glPushAttrib(
                GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                    | GL11.GL_CURRENT_BIT
                    | GL11.GL_TEXTURE_BIT
                    | GL11.GL_DEPTH_BUFFER_BIT);
            try {
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(texture);
                if (bright) {
                    GL11.glEnable(GL11.GL_BLEND);
                    GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
                    GL11.glDisable(GL11.GL_ALPHA_TEST);
                    GL11.glDepthMask(false);
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
                }
                GL11.glColor4f(1, 1, 1, 1);
                mesh.root.render(unit);
            } finally {
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
                GL11.glPopAttrib();
            }
        }
    }
}
