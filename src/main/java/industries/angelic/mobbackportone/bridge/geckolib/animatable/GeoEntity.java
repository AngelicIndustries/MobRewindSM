package industries.angelic.mobbackportone.bridge.geckolib.animatable;

import net.minecraft.entity.Entity;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** GeckoLib 4's entity interface on top of Salamander's. */
@Mirrors("software/bernie/geckolib/animatable/GeoEntity")
public interface GeoEntity extends com.geckolib.animatable.GeoEntity {

    default double getTick(Object entity) {
        return ((Entity) entity).ticksExisted;
    }
}
