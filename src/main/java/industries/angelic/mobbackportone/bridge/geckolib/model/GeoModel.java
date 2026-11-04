package industries.angelic.mobbackportone.bridge.geckolib.model;

import com.geckolib.animatable.GeoAnimatable;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** GeckoLib 4's model class; the resource methods are the same as Salamander's. */
@Mirrors("software/bernie/geckolib/model/GeoModel")
public abstract class GeoModel<T extends GeoAnimatable> extends com.geckolib.model.GeoModel<T> {
}
