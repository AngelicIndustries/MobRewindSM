package industries.angelic.mobbackportone.bridge.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks the class converted classes extend in place of a 1.20 superclass. It declares the 1.20 methods they override,
 * under their SRG names, and calls them from the matching 1.7.10 methods.
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface ModernBase {

    /** The 1.20 internal name of the superclass. */
    String value();

    /** Entities also get a (World) constructor, which 1.7.10 uses to create them. */
    boolean entity() default false;
}
