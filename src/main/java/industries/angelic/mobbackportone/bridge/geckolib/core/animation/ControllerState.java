package industries.angelic.mobbackportone.bridge.geckolib.core.animation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("software/bernie/geckolib/core/animation/AnimationController$State")
public enum ControllerState {
    RUNNING,
    TRANSITIONING,
    PAUSED,
    STOPPED
}
