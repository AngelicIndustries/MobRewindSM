package industries.angelic.mobrewindsm.common;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;

public final class ActionAnimations {

    private ActionAnimations() {}

    /** Release the final pose of a triggered action so it cannot mask the movement controller. */
    public static <T extends GeoAnimatable> AnimationController<T> once(String controller, int transition,
        String clip) {
        return new AnimationController<T>(controller, transition, state -> {
            AnimationController<T> action = state.controller();
            if (!action.isTriggeredAnimation(clip)) return PlayState.STOP;
            if (!action.hasAnimationFinished()) return PlayState.CONTINUE;
            action.stopTriggeredAnimation();
            return PlayState.STOP;
        }).receiveTriggeredAnimations()
            .triggerableAnim(
                clip,
                RawAnimation.begin()
                    .thenPlay(clip));
    }
}
