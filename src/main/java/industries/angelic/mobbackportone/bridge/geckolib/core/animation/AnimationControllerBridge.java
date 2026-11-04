package industries.angelic.mobbackportone.bridge.geckolib.core.animation;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.object.PlayState;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(
    value = "software/bernie/geckolib/core/animation/AnimationController",
    target = "com/geckolib/animation/AnimationController")
public final class AnimationControllerBridge {

    private AnimationControllerBridge() {}

    /** GeckoLib 4 passed the animatable too; Salamander's controllers get it when they tick. */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static AnimationController new$(GeoAnimatable animatable, String name, int transitionTicks,
        AnimationController.AnimationStateHandler handler) {
        return new AnimationController(name, transitionTicks, handler);
    }

    public static ControllerState getAnimationState(AnimationController<?> controller) {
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
