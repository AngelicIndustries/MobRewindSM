package industries.angelic.mobrewindsm.client;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animation.state.ModelPose;

import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.flore.FloreHead;
import industries.angelic.mobrewindsm.common.flore.FloreHost;

public final class FloreModel<T extends EntityLivingBase & GeoEntity> extends RuntimeModel<T> {

    private final ResourceLocation lush;

    public FloreModel(String name) {
        super(name);
        lush = new ResourceLocation(MobRewindSM.MODID, "textures/entities/" + name + "_lush.png");
    }

    @Override
    public ResourceLocation getTextureResource(T entity) {
        if (entity instanceof FloreHead head) return head.lush() ? lush : super.getTextureResource(entity);
        return FloreHost.lush(
            entity.worldObj
                .getBiomeGenForCoords(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posZ)))
                    ? lush
                    : super.getTextureResource(entity);
    }

    @Override
    public void setCustomAnimations(T mob, long instanceId, ModelPose pose, float partial) {
        if (!(mob instanceof FloreHead)) return;
        lookAt(mob, pose, "body1", partial);
    }
}
