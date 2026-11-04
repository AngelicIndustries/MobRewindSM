package industries.angelic.mobbackportone.bridge.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a static method that replaces one of the converted mod's own static methods: calls to it are redirected here.
 * Used for our adjustments and for code that can't work as converted.
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.METHOD)
public @interface Replaces {

    /** owner.name(descriptor) with the original names, e.g. net/mcreator/skarriermobs/Foo.bar(I)V */
    String value();
}
