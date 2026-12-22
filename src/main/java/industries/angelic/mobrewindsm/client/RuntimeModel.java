package industries.angelic.mobrewindsm.client;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.loader.GeckoLibGsonLoader;
import com.geckolib.model.GeoModel;

import industries.angelic.mobrewindsm.MobRewindSM;

public class RuntimeModel<T extends com.geckolib.animatable.GeoAnimatable> extends GeoModel<T>
    implements IResourceManagerReloadListener {

    private final ResourceLocation GEO, ANIM;
    private final ResourceLocation texture;

    public RuntimeModel(String name) {
        GEO = new ResourceLocation(MobRewindSM.MODID, "geo/" + name + ".geo.json");
        ANIM = new ResourceLocation(MobRewindSM.MODID, "animations/" + name + ".animation.json");
        texture = new ResourceLocation(MobRewindSM.MODID, "textures/entities/" + name + ".png");
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(this);
    }

    private BakedGeoModel geometry;
    private BakedAnimations clips;

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        geometry = null;
        clips = null;
    }

    private Reader read(ResourceLocation key) throws IOException {
        return new InputStreamReader(
            Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(key)
                .getInputStream(),
            StandardCharsets.UTF_8);
    }

    private void load() {
        if (clips != null) return;
        GeckoLibGsonLoader loader = new GeckoLibGsonLoader();
        try (Reader geo = read(GEO); Reader anim = read(ANIM)) {
            geometry = loader.loadModel(GEO, geo);
            clips = loader.loadAnimations(anim);
        } catch (IOException failure) {
            throw new IllegalStateException("Missing assets from sm112 for " + GEO, failure);
        }
    }

    @Override
    public ResourceLocation getModelResource(T e) {
        return GEO;
    }

    @Override
    public ResourceLocation getAnimationResource(T e) {
        return ANIM;
    }

    @Override
    public ResourceLocation getTextureResource(T e) {
        return texture;
    }

    @Override
    public BakedGeoModel getBakedModel(ResourceLocation path) {
        load();
        return geometry;
    }

    @Override
    public BakedAnimations getBakedAnimations(T e) {
        load();
        return clips;
    }

    @Override
    public Animation getBakedAnimation(T e, String name) {
        return getBakedAnimations(e).getAnimation(name);
    }

    protected static void lookAt(EntityLivingBase mob, ModelPose pose, String name, float partial) {
        float yaw = mob.prevRotationYawHead
            + partial * MathHelper.wrapAngleTo180_float(mob.rotationYawHead - mob.prevRotationYawHead);
        float body = mob.prevRenderYawOffset
            + partial * MathHelper.wrapAngleTo180_float(mob.renderYawOffset - mob.prevRenderYawOffset);
        float pitch = mob.prevRotationPitch + partial * (mob.rotationPitch - mob.prevRotationPitch);
        pose.get(name)
            .ifPresent(
                bone -> bone.setRotX((float) Math.toRadians(pitch))
                    .setRotY((float) Math.toRadians(MathHelper.wrapAngleTo180_float(yaw - body))));
    }
}
