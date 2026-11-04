package industries.angelic.mobbackportone.bridge.geckolib.core.animation;

import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.constant.DataTickets;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

/** GeckoLib 4's AnimationState is Salamander's AnimationTest. */
@BridgeFor(
    value = "software/bernie/geckolib/core/animation/AnimationState",
    target = "com/geckolib/animation/state/AnimationTest")
public final class AnimationStateBridge {

    private AnimationStateBridge() {}

    public static float getLimbSwingAmount(AnimationTest<?> test) {
        return test.getDataOrDefault(DataTickets.LIMB_SWING_AMOUNT, 0.0F);
    }

    public static float getLimbSwing(AnimationTest<?> test) {
        return test.getDataOrDefault(DataTickets.LIMB_SWING, 0.0F);
    }

    public static float getPartialTick(AnimationTest<?> test) {
        return test.getDataOrDefault(DataTickets.PARTIAL_TICK, 0.0F);
    }

    public static AnimationController<?> getController(AnimationTest<?> test) {
        return test.controller();
    }
}
