package industries.angelic.mobbackportone.converter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the bridge provides, generated at build time from the annotations on the mod's bridge classes.
 *
 * <pre>
 * type   &lt;1.20 type&gt; &lt;target type&gt; &lt;bridge class or -&gt; &lt;1.20 parent or -&gt;
 * base   &lt;1.20 type&gt; &lt;base class&gt; &lt;entity|plain&gt;
 * class  &lt;name&gt; &lt;super or -&gt; &lt;comma separated interfaces or -&gt; &lt;i|c&gt;
 * m      &lt;name&gt; &lt;descriptor&gt; &lt;s|i&gt;
 * f      &lt;name&gt; &lt;descriptor&gt; &lt;s|i&gt;
 * h      &lt;1.20 type&gt; &lt;superclass or -&gt; &lt;comma separated interfaces or -&gt; &lt;c|i&gt;
 * override &lt;converted owner.name(descriptor)&gt; &lt;replacement class&gt; &lt;replacement method&gt;
 * </pre>
 *
 * {@code m} and {@code f} lines belong to the {@code class} line before them.
 */
public final class BridgeIndex {

    /** A 1.20, Forge or GeckoLib 4 type the converted code may use. */
    public static final class TypeMapping {

        public final String source;
        public final String target;
        /** Static redirects for members that need adapting, or null. */
        public final String bridge;
        /** The 1.20 supertype whose bridge handles inherited members, or null. */
        public final String parent;

        TypeMapping(String source, String target, String bridge, String parent) {
            this.source = source;
            this.target = target;
            this.bridge = bridge;
            this.parent = parent;
        }
    }

    /** A class the bridge ships or builds on, with its members for checking direct calls. */
    public static final class ClassInfo {

        public final String name;
        public final String superName;
        public final List<String> interfaces;
        public final boolean isInterface;
        /** "name descriptor" of each method and field. */
        public final Set<String> methods = new HashSet<>();
        public final Set<String> staticMethods = new HashSet<>();
        public final Set<String> fields = new HashSet<>();

        ClassInfo(String name, String superName, List<String> interfaces, boolean isInterface) {
            this.name = name;
            this.superName = superName;
            this.interfaces = interfaces;
            this.isInterface = isInterface;
        }
    }

    public final Map<String, TypeMapping> types = new HashMap<>();
    /** 1.20 superclass to the base class converted classes extend instead. */
    public final Map<String, String> bases = new HashMap<>();
    /** Bases for entities, which also get a (World) constructor. */
    public final Set<String> entityBases = new HashSet<>();
    public final Map<String, ClassInfo> classes = new HashMap<>();
    /** Supertypes of 1.20, Forge and GeckoLib 4 types, as in their own jars. */
    public final Map<String, ClassInfo> hierarchy = new HashMap<>();
    /** Converted static methods we replace, as owner.name(descriptor), with the replacement's class and name. */
    public final Map<String, String[]> overrides = new HashMap<>();

    public static BridgeIndex parse(List<String> lines) {
        BridgeIndex index = new BridgeIndex();
        ClassInfo current = null;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] p = line.split(" ");
            switch (p[0]) {
                case "type":
                    index.types.put(p[1], new TypeMapping(p[1], p[2], dash(p[3]), dash(p[4])));
                    break;
                case "base":
                    index.bases.put(p[1], p[2]);
                    if ("entity".equals(p[3])) index.entityBases.add(p[2]);
                    break;
                case "class":
                    List<String> interfaces = "-".equals(p[3]) ? Collections.<String>emptyList()
                        : new ArrayList<>(java.util.Arrays.asList(p[3].split(",")));
                    current = new ClassInfo(p[1], dash(p[2]), interfaces, "i".equals(p[4]));
                    index.classes.put(p[1], current);
                    break;
                case "m":
                    current.methods.add(p[1] + " " + p[2]);
                    if ("s".equals(p[3])) current.staticMethods.add(p[1] + " " + p[2]);
                    break;
                case "f":
                    current.fields.add(p[1] + " " + p[2]);
                    break;
                case "override":
                    index.overrides.put(p[1], new String[] { p[2], p[3] });
                    break;
                case "h":
                    index.hierarchy.put(
                        p[1],
                        new ClassInfo(
                            p[1],
                            dash(p[2]),
                            "-".equals(p[3]) ? Collections.<String>emptyList()
                                : new ArrayList<>(java.util.Arrays.asList(p[3].split(","))),
                            "i".equals(p[4])));
                    break;
                default:
                    throw new IllegalArgumentException("Unknown bridge index line: " + line);
            }
        }
        return index;
    }

    private static String dash(String value) {
        return "-".equals(value) ? null : value;
    }

    /** Whether the class or one of its known supertypes declares the method. */
    public boolean hasMethod(String owner, String nameAndDesc) {
        return findMember(owner, nameAndDesc, false, new HashSet<String>());
    }

    public boolean hasField(String owner, String nameAndDesc) {
        return findMember(owner, nameAndDesc, true, new HashSet<String>());
    }

    private boolean findMember(String owner, String nameAndDesc, boolean field, Set<String> seen) {
        if (owner == null || !seen.add(owner)) return false;
        ClassInfo info = classes.get(owner);
        if (info == null) return false;
        if ((field ? info.fields : info.methods).contains(nameAndDesc)) return true;
        if (findMember(info.superName, nameAndDesc, field, seen)) return true;
        for (String itf : info.interfaces) {
            if (findMember(itf, nameAndDesc, field, seen)) return true;
        }
        return false;
    }

    /** The 1.20 type and its supertypes, nearest first: the superclass chain, then interfaces. */
    public List<String> ancestors(String type) {
        List<String> order = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        List<String> queue = new ArrayList<>();
        queue.add(type);
        for (int i = 0; i < queue.size(); i++) {
            String current = queue.get(i);
            if (current == null || !seen.add(current)) continue;
            order.add(current);
            TypeMapping mapping = types.get(current);
            ClassInfo info = hierarchy.get(current);
            String parent = mapping != null && mapping.parent != null ? mapping.parent
                : info != null ? info.superName : null;
            queue.add(parent);
            if (info != null) queue.addAll(info.interfaces);
        }
        return order;
    }

    public boolean hasStaticMethod(String owner, String nameAndDesc) {
        ClassInfo info = classes.get(owner);
        return info != null && info.staticMethods.contains(nameAndDesc);
    }
}
