package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

public final class RenderDripstone extends Render {

    private static final ResourceLocation SKIN = new ResourceLocation(
        "mobrewindsm:textures/entities/falling_dripstone_projectile.png");
    private LayerData mesh;

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return SKIN;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partial) {
        if (mesh == null) mesh = new LayerData(new ModelBase() {}, "Modelfalling_dripstone_projectile");
        bindEntityTexture(entity);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(x, y, z);
            GL11.glRotatef(
                entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partial - 90,
                0,
                1,
                0);
            GL11.glRotatef(
                90 + entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partial,
                0,
                0,
                1);
            mesh.root.render(1 / 16F);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
