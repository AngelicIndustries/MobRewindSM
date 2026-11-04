package industries.angelic.mobbackportone.bridge.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marks a class that stands in for a 1.20 type directly, with members under the same (SRG) names. */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface Mirrors {

    /** The 1.20 internal name. */
    String value();

    /** The 1.20 supertype whose bridge handles inherited members. */
    String parent() default "";
}
