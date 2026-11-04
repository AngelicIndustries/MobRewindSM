package industries.angelic.mobbackportone.bridge.mc.world.food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.effect.MobEffectInstance;

@Mirrors("net/minecraft/world/food/FoodProperties")
public final class FoodProperties {

    public final int nutrition;
    public final float saturationModifier;
    public final boolean meat;
    public final boolean alwaysEdible;
    public final boolean fast;
    public final List<Effect> effects;

    private FoodProperties(Builder builder) {
        this.nutrition = builder.nutrition;
        this.saturationModifier = builder.saturationModifier;
        this.meat = builder.meat;
        this.alwaysEdible = builder.alwaysEdible;
        this.fast = builder.fast;
        this.effects = Collections.unmodifiableList(new ArrayList<>(builder.effects));
    }

    public static final class Effect {

        public final MobEffectInstance effect;
        public final float probability;

        Effect(MobEffectInstance effect, float probability) {
            this.effect = effect;
            this.probability = probability;
        }
    }

    @Mirrors("net/minecraft/world/food/FoodProperties$Builder")
    public static final class Builder {

        private int nutrition;
        private float saturationModifier;
        private boolean meat;
        private boolean alwaysEdible;
        private boolean fast;
        private final List<Effect> effects = new ArrayList<>();

        /** nutrition(int) */
        public Builder m_38760_(int nutrition) {
            this.nutrition = nutrition;
            return this;
        }

        /** saturationMod(float) */
        public Builder m_38758_(float modifier) {
            this.saturationModifier = modifier;
            return this;
        }

        /** meat() */
        public Builder m_38757_() {
            this.meat = true;
            return this;
        }

        /** alwaysEat() */
        public Builder m_38765_() {
            this.alwaysEdible = true;
            return this;
        }

        /** fast() */
        public Builder m_38766_() {
            this.fast = true;
            return this;
        }

        /** effect(MobEffectInstance, float) */
        public Builder m_38762_(MobEffectInstance effect, float probability) {
            effects.add(new Effect(effect, probability));
            return this;
        }

        /** build() */
        public FoodProperties m_38767_() {
            return new FoodProperties(this);
        }
    }
}
