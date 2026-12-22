package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.trawler.Trawler;

public final class RenderTrawler extends RenderLiving {

    private static final ResourceLocation SKIN = new ResourceLocation(
        MobRewindSM.MODID,
        "textures/entities/trawler.png");

    public RenderTrawler() {
        super(new Model(), 3);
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
                mesh = new LayerData(this, "Modeltrawler");
                clips = new LayerClips(mesh, "trawlerAnimation");
            }
            Trawler mob = (Trawler) entity;
            float partial = age - mob.ticksExisted;
            float elapsed = mob.phaseTicks() + partial;
            for (LayerData.Bone part : mesh.bones.values()) part.reset();
            clips.apply("idle", age, 1);
            if (mob.phase() != Trawler.Phase.CHARGE) clips.apply("walk", stride * 3, Math.min(1, amount * 4));
            if (mob.phase() == Trawler.Phase.WINDUP) clips.apply("windup", elapsed, 1);
            if (mob.phase() == Trawler.Phase.CHARGE) clips.apply("charge", stride * 2, Math.min(1, amount * 3));
            if (mob.isSwingInProgress) clips.apply("attack", mob.swingProgressInt + partial, 1);
            if (mob.phase() == Trawler.Phase.SWALLOWED) clips.apply("explode", elapsed, 1);
            mesh.root.render(unit);
        }
    }
}
