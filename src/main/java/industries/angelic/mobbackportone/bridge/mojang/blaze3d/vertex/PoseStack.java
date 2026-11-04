package industries.angelic.mobbackportone.bridge.mojang.blaze3d.vertex;

import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** 1.20's matrix stack, applied straight to the OpenGL matrix as 1.7.10 renders. */
@Mirrors("com/mojang/blaze3d/vertex/PoseStack")
public class PoseStack {

    /** pushPose() */
    public void m_85836_() {
        GL11.glPushMatrix();
    }

    /** popPose() */
    public void m_85849_() {
        GL11.glPopMatrix();
    }

    /** translate(double, double, double) */
    public void m_85837_(double x, double y, double z) {
        GL11.glTranslated(x, y, z);
    }

    /** scale(float, float, float) */
    public void m_85841_(float x, float y, float z) {
        GL11.glScalef(x, y, z);
    }

    /** mulPose(Quaternionf) */
    public void m_252781_(Quaternionf rotation) {
        float w = Math.max(-1.0F, Math.min(1.0F, rotation.w));
        float angle = (float) (2.0 * Math.acos(w));
        float sin = (float) Math.sqrt(1.0 - w * w);
        if (sin < 1.0E-4F) return;
        GL11.glRotatef((float) Math.toDegrees(angle), rotation.x / sin, rotation.y / sin, rotation.z / sin);
    }
}
