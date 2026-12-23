package industries.angelic.mobrewindsm.client;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;

import cpw.mods.fml.client.registry.RenderingRegistry;
import industries.angelic.mobrewindsm.common.endorah.Body;
import industries.angelic.mobrewindsm.common.endorah.Endorah;

public final class RenderEndorah extends GeoEntityRenderer<Endorah> {

    public static void register() {
        add(Body.class, "body", 3.4F, null);
        add(Endorah.Main.class, "main_head", 2, "neckmain3");
        add(Endorah.Melee.class, "melee_head", 1.4F, "neckleft3");
        add(Endorah.Ranged.class, "ranged_head", 1.4F, "neckright4");
        add(Endorah.FlyingMain.class, "main_head_free", 1.6F, null);
        add(Endorah.FlyingMelee.class, "melee_head_free", 1.4F, null);
        add(Endorah.FlyingRanged.class, "ranged_head_free", 1, null);
        add(Endorah.Jaws.class, "energy_jaws", 1.6F, null);
        add(Endorah.BigJaws.class, "energy_jaws_big", 0, null);
    }

    private static void add(Class<? extends Endorah> type, String name, float shadow, String neck) {
        RenderingRegistry.registerEntityRenderingHandler(type, new RenderEndorah("endorah_" + name, shadow, neck));
    }

    private RenderEndorah(String name, float shadow, String neck) {
        super(new RuntimeModel<Endorah>(name) {

            @Override
            public void setCustomAnimations(Endorah mob, long id, ModelPose pose, float partial) {
                if (neck != null) lookAt(mob, pose, neck, partial);
                if (mob instanceof Body body) WingClearance.apply(body, pose, partial);
            }
        }, shadow);
        ResourceLocation layer = new ResourceLocation(
            "mobrewindsm:textures/entities/" + name + (name.contains("jaws") ? "" : "_fullbright") + ".png");
        addRenderLayer(new AutoGlowingGeoLayer<Endorah>(this) {

            @Override
            protected ResourceLocation getTextureResource(Endorah mob) {
                return layer;
            }
        });
    }

    @Override
    public void doRender(EntityLivingBase mob, double x, double y, double z, float yaw, float partial) {
        if (mob instanceof IBossDisplayData boss && !mob.isInvisible()) BossStatus.setBossStatus(boss, false);
        Endorah part = (Endorah) mob;
        Body body = part.attachedBody();
        if (body != null) {
            // The heads have independent look controls and network interpolation. Anchor each
            // neck to the torso's rendered frame even when it turns in place.
            double angle = Math.toRadians(
                body.prevRenderYawOffset
                    + partial * MathHelper.wrapAngleTo180_float(body.renderYawOffset - body.prevRenderYawOffset));
            x += delta(body.lastTickPosX - part.lastTickPosX, body.posX - part.posX, partial)
                + Math.cos(angle) * part.neckOffset();
            y += delta(body.lastTickPosY - part.lastTickPosY, body.posY - part.posY, partial) + part.neckHeight();
            z += delta(body.lastTickPosZ - part.lastTickPosZ, body.posZ - part.posZ, partial)
                + Math.sin(angle) * part.neckOffset();
        }
        super.doRender(mob, x, y, z, yaw, partial);
    }

    private static double delta(double previous, double current, float partial) {
        return previous + partial * (current - previous);
    }

    @Override
    protected boolean func_110813_b(EntityLivingBase entity) {
        return entity instanceof Endorah mob && mob.attachedBody() == null
            && mob.hasCustomNameTag()
            && super.func_110813_b(entity);
    }
}
