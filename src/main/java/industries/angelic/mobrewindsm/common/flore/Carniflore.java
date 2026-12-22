package industries.angelic.mobrewindsm.common.flore;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.mobrewindsm.common.ModernSound;

public final class Carniflore extends FloreHost implements GeoEntity {

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    public Carniflore(World world) {
        super(world);
        setSize(1.2F, 1);
        stepHeight = 0;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return isEntityAlive() ? boundingBox : null;
    }

    @Override
    public void applyEntityCollision(Entity entity) {}

    @Override
    public boolean attackEntityAsMob(Entity target) {
        triggerAnim("attacking", "bite");
        return super.attackEntityAsMob(target);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.DRIPLEAF_FALL.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.DRIPLEAF_BREAK.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.DRIPLEAF_HIT.id;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle");
        controllers.add(new AnimationController<Carniflore>("movement", 3, test -> test.setAndContinue(idle)));
        controllers.add(
            new AnimationController<Carniflore>("attacking", 3, test -> PlayState.STOP).triggerableAnim(
                "bite",
                RawAnimation.begin()
                    .thenPlay("bite")));
        controllers.add(
            new AnimationController<Carniflore>("procedure", 3, test -> PlayState.STOP).triggerableAnim(
                "spawn",
                RawAnimation.begin()
                    .thenPlay("spawn")));
    }
}
