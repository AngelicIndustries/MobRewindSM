package industries.angelic.mobbackportone.bridge.geckolib.core.animation;

import java.util.Map;
import java.util.WeakHashMap;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(
    value = "software/bernie/geckolib/core/animation/AnimationController",
    target = "com/geckolib/animation/AnimationController")
public final class AnimationControllerBridge {

    /** Controllers whose last setAnimation asked for a missing animation. */
    private static final Map<AnimationController<?>, Boolean> FAILED = new WeakHashMap<>();

    private AnimationControllerBridge() {}

    /** GeckoLib 4 passed the animatable too; Salamander's controllers get it when they tick. */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static AnimationController new$(GeoAnimatable animatable, String name, int transitionTicks,
        AnimationController.AnimationStateHandler handler) {
        return new AnimationController(name, transitionTicks, handler);
    }

    /**
     * GeckoLib 4 kept the current animation when asked for one the model doesn't have, and reported STOPPED until its
     * next update. Converted code relies on both, so a missing animation leaves the controller as it is.
     */
    public static void setAnimation(AnimationController<?> controller, RawAnimation animation) {
        if (controller.canPlay(animation)) {
            controller.setAnimation(animation);
        } else {
            FAILED.put(controller, Boolean.TRUE);
        }
    }

    public static ControllerState getAnimationState(AnimationController<?> controller) {
        if (FAILED.remove(controller) != null) return ControllerState.STOPPED;
        if (controller.getCurrentRawAnimation() == null || controller.hasAnimationFinished()) {
            return ControllerState.STOPPED;
        }
        if (controller.isTransitioning()) return ControllerState.TRANSITIONING;
        if (controller.getPlayState() == PlayState.PAUSE) return ControllerState.PAUSED;
        return ControllerState.RUNNING;
    }

    public static void forceAnimationReset(AnimationController<?> controller) {
        controller.reset();
    }
}
