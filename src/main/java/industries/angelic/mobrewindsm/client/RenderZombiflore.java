package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.flore.Zombiflore;

public final class RenderZombiflore extends RenderLiving {

    private static final ResourceLocation SKIN = new ResourceLocation(
        MobRewindSM.MODID,
        "textures/entities/zombiflore.png");

    public RenderZombiflore() {
        super(new Model(), .5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return SKIN;
    }

    private static final class Model extends ModelBase {

        private LayerData mesh;
        private LayerClips clips;

        @Override
        public void render(Entity entity, float stride, float amount, float age, float yaw, float pitch, float unit) {
            if (clips == null) {
                mesh = new LayerData(this, "Modelzombiflore");
                clips = new LayerClips(mesh, "zombifloreAnimation");
            }
            Zombiflore mob = (Zombiflore) entity;
            for (LayerData.Bone part : mesh.bones.values()) part.reset();
            clips.apply("idle", age, 1);
            clips.apply("walk", stride * 6, Math.min(1, amount * 8));
            if (mob.isSwingInProgress) clips.apply("attack", mob.swingProgressInt + age - mob.ticksExisted, 1);
            mesh.root.render(unit);
        }
    }
}
