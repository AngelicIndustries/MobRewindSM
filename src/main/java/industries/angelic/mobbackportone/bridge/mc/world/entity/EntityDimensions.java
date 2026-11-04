package industries.angelic.mobbackportone.bridge.mc.world.entity;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/EntityDimensions")
public class EntityDimensions {

    /** width */
    public final float f_20377_;
    /** height */
    public final float f_20378_;
    /** fixed */
    public final boolean f_20379_;

    public EntityDimensions(float width, float height, boolean fixed) {
        this.f_20377_ = width;
        this.f_20378_ = height;
        this.f_20379_ = fixed;
    }

    /** scalable(float, float) */
    public static EntityDimensions m_20395_(float width, float height) {
        return new EntityDimensions(width, height, false);
    }

    /** fixed(float, float) */
    public static EntityDimensions m_20398_(float width, float height) {
        return new EntityDimensions(width, height, true);
    }

    /** scale(float) */
    public EntityDimensions m_20388_(float factor) {
        return m_20390_(factor, factor);
    }

    /** scale(float, float) */
    public EntityDimensions m_20390_(float widthFactor, float heightFactor) {
        if (f_20379_ || (widthFactor == 1.0F && heightFactor == 1.0F)) return this;
        return m_20395_(f_20377_ * widthFactor, f_20378_ * heightFactor);
    }
}
