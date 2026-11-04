package industries.angelic.mobbackportone.converter;

import org.objectweb.asm.commons.Remapper;

/**
 * Moves Skarrier Mobs' classes into our package and its {@code skarrier_mobs} namespace to {@code mobbackportone}, so
 * nothing in game points back at the original mod.
 */
public final class Namespaces extends Remapper {

    public static final String SOURCE_PACKAGE = "net/mcreator/skarriermobs";
    public static final String TARGET_PACKAGE = "industries/angelic/mobbackportone/generated";
    public static final String SOURCE_NAMESPACE = "skarrier_mobs";
    public static final String TARGET_NAMESPACE = "mobbackportone";

    @Override
    public String map(String internalName) {
        if (internalName.startsWith(SOURCE_PACKAGE + "/")) {
            return TARGET_PACKAGE + internalName.substring(SOURCE_PACKAGE.length());
        }
        return internalName;
    }

    @Override
    public Object mapValue(Object value) {
        if (value instanceof String) return mapText((String) value);
        return super.mapValue(value);
    }

    /** Rewrites class names and the namespace inside any string or text file. */
    public static String mapText(String text) {
        if (!text.contains("skarrier")) return text;
        return text.replace(SOURCE_PACKAGE, TARGET_PACKAGE)
            .replace(SOURCE_PACKAGE.replace('/', '.'), TARGET_PACKAGE.replace('/', '.'))
            .replace(SOURCE_NAMESPACE, TARGET_NAMESPACE);
    }
}
