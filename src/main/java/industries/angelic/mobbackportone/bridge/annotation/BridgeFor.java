package industries.angelic.mobbackportone.bridge.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class of static redirects for a 1.20 type that becomes {@link #target()} in converted code. A member of the
 * 1.20 type goes to the method with its SRG name: instance members take the receiver first, field reads and writes
 * are {@code name$get} and {@code name$set}, and constructors are {@code new$}.
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface BridgeFor {

    /** The 1.20 internal name. */
    String value();

    /** The internal name it becomes, usually the 1.7.10 class. */
    String target();

    /** The 1.20 supertype whose bridge handles inherited members. */
    String parent() default "";
}
