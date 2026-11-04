package industries.angelic.mobbackportone.converter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Points the converted classes at the bridge: 1.20, Forge and GeckoLib 4 types become the 1.7.10, Salamander or
 * bridge types the index names, members that need adapting go through static bridge methods, and converted entities
 * extend the bridge's base classes. Anything the bridge doesn't cover yet still loads: unknown types become empty
 * placeholders and unknown members throw when called. Both are listed in the coverage report.
 */
final class Bridging {

    static final String GENERATED = Namespaces.TARGET_PACKAGE + "/";
    static final String MISSING = GENERATED + "missing/";
    static final String MISSING_STUBS = MISSING + "MissingBridges";
    private static final String RUNTIME = "industries/angelic/mobbackportone/bridge/runtime/";
    private static final String FAIL_OWNER = RUNTIME + "MissingBridge";
    private static final String ENTITY_TYPES = RUNTIME + "EntityTypes";
    private static final String[] API_PREFIXES = { "net/minecraft/", "net/minecraftforge/", "software/bernie/geckolib/",
        "com/mojang/blaze3d/", "com/mojang/math/", "com/mojang/serialization/", "com/mojang/datafixers/",
        "com/mojang/brigadier/" };
    private static final Pattern SRG = Pattern.compile("[mf]_\\d+_");
    private static final Set<String> OBJECT_METHODS = new HashSet<>();
    static {
        for (String m : new String[] { "equals (Ljava/lang/Object;)Z", "hashCode ()I", "toString ()Ljava/lang/String;",
            "getClass ()Ljava/lang/Class;", "ordinal ()I", "name ()Ljava/lang/String;", "notify ()V", "notifyAll ()V",
            "wait ()V", "wait (J)V", "getDeclaringClass ()Ljava/lang/Class;" }) {
            OBJECT_METHODS.add(m);
        }
    }

    private final BridgeIndex index;
    private final Map<String, ClassNode> generated;
    /** Superclasses as compiled, before bases replace them. */
    private final Map<String, String> originalSuper = new HashMap<>();
    /** Placeholder types by 1.20 name; true when something extends it, so it has to be a class. */
    private final Map<String, Boolean> placeholders = new TreeMap<>();
    private final Map<String, Set<String>> placeholderConstructors = new HashMap<>();
    /** Throwing stubs by "descriptor message", each with its method name. */
    private final Map<String, String> stubs = new LinkedHashMap<>();
    private final Coverage coverage = new Coverage();
    /** Forge event subscribers: class, method, 1.20 event type and bus. */
    private final List<String> subscribers = new ArrayList<>();
    private final Remapper types = new Remapper() {

        @Override
        public String map(String internalName) {
            return Bridging.this.mapType(internalName);
        }
    };

    private Bridging(BridgeIndex index, Map<String, ClassNode> generated) {
        this.index = index;
        this.generated = generated;
        for (ClassNode node : generated.values()) originalSuper.put(node.name, node.superName);
    }

    /**
     * @param classes converted class files by internal name, already in our package
     * @return the bridged class files by internal name, plus placeholders and stubs
     */
    static Result bridge(Map<String, byte[]> classes, BridgeIndex index) {
        Map<String, ClassNode> nodes = new TreeMap<>();
        for (Map.Entry<String, byte[]> entry : classes.entrySet()) {
            ClassNode node = new ClassNode();
            new ClassReader(entry.getValue()).accept(node, ClassReader.EXPAND_FRAMES);
            nodes.put(node.name, node);
        }
        Bridging bridging = new Bridging(index, nodes);
        for (ClassNode node : nodes.values()) bridging.rewrite(node);

        Map<String, byte[]> out = new TreeMap<>();
        for (ClassNode node : nodes.values()) out.put(node.name, bridging.write(node));
        for (ClassNode node : bridging.extraClasses()) out.put(bridging.mapType(node.name), bridging.write(node));
        return new Result(out, bridging.coverage.report(), String.join("\n", bridging.subscribers) + "\n");
    }

    static final class Result {

        final Map<String, byte[]> classes;
        final String coverage;
        final String subscribers;

        Result(Map<String, byte[]> classes, String coverage, String subscribers) {
            this.classes = classes;
            this.coverage = coverage;
            this.subscribers = subscribers;
        }
    }

    // Types

    String mapType(String name) {
        if (name.startsWith(GENERATED)) return name;
        BridgeIndex.TypeMapping mapping = index.types.get(name);
        if (mapping != null) return mapping.target;
        if (isApi(name)) {
            if (!placeholders.containsKey(name)) {
                placeholders.put(name, false);
                coverage.placeholder(name);
            }
            return MISSING + name;
        }
        return name;
    }

    private static boolean isApi(String name) {
        for (String prefix : API_PREFIXES) {
            if (name.startsWith(prefix)) return true;
        }
        return false;
    }

    private boolean isGenerated(String name) {
        return generated.containsKey(name);
    }

    /** The first supertype of a converted class that isn't converted itself. */
    private String apiAncestor(String name) {
        while (isGenerated(name)) name = originalSuper.get(name);
        return name;
    }

    private boolean generatedDeclares(String owner, String name, String desc, boolean field) {
        for (String c = owner; c != null && isGenerated(c); c = originalSuper.get(c)) {
            ClassNode node = generated.get(c);
            if (field) {
                for (FieldNode f : node.fields) if (f.name.equals(name) && f.desc.equals(desc)) return true;
            } else {
                for (MethodNode m : node.methods) if (m.name.equals(name) && m.desc.equals(desc)) return true;
            }
        }
        return false;
    }

    /** The base class of the nearest 1.20 ancestor that has one, as for Raider through Monster. */
    private String baseFor(String type) {
        for (String ancestor : index.ancestors(type)) {
            String base = index.bases.get(ancestor);
            if (base != null) return base;
        }
        return null;
    }

    /** The mapping of the nearest 1.20 ancestor the bridge knows. */
    private BridgeIndex.TypeMapping directMapping(String type) {
        for (String ancestor : index.ancestors(type)) {
            BridgeIndex.TypeMapping mapping = index.types.get(ancestor);
            if (mapping != null) return mapping;
        }
        return null;
    }

    /** Targets we can call into directly: our own classes and Salamander, but not 1.7.10's renamed members. */
    private boolean isDirectTarget(String target) {
        return !target.startsWith("net/minecraft/") && !target.startsWith(MISSING);
    }

    private String mapDesc(String desc) {
        return types.mapMethodDesc(desc);
    }

    // Rewriting

    private void rewrite(ClassNode node) {
        collectSubscribers(node);
        String api = apiAncestor(node.name);
        String base = index.bases.get(node.superName);
        if (base != null) {
            node.superName = base;
        } else if (isApi(node.superName) && !index.types.containsKey(node.superName)) {
            placeholders.put(node.superName, true);
            coverage.placeholder(node.superName);
        }
        for (MethodNode method : new ArrayList<>(node.methods)) {
            if (method.instructions.size() > 0) rewrite(node, method);
            checkOverride(node, method, api);
        }
        if (base != null && index.entityBases.contains(base)) addWorldConstructor(node);
    }

    /** Static @SubscribeEvent methods of @Mod.EventBusSubscriber classes, for the runtime to call. */
    private void collectSubscribers(ClassNode node) {
        AnnotationNode subscriber = annotation(
            node.visibleAnnotations,
            "Lnet/minecraftforge/fml/common/Mod$EventBusSubscriber;");
        if (subscriber == null) return;
        String bus = "FORGE";
        if (subscriber.values != null) {
            for (int i = 0; i + 1 < subscriber.values.size(); i += 2) {
                if ("bus".equals(subscriber.values.get(i))) bus = ((String[]) subscriber.values.get(i + 1))[1];
            }
        }
        for (MethodNode method : node.methods) {
            if ((method.access & Opcodes.ACC_STATIC) == 0
                || annotation(method.visibleAnnotations, "Lnet/minecraftforge/eventbus/api/SubscribeEvent;") == null) {
                continue;
            }
            Type[] arguments = Type.getArgumentTypes(method.desc);
            if (arguments.length != 1 || arguments[0].getSort() != Type.OBJECT) continue;
            subscribers.add(node.name + " " + method.name + " " + arguments[0].getInternalName() + " " + bus);
        }
    }

    private static AnnotationNode annotation(List<AnnotationNode> annotations, String desc) {
        if (annotations == null) return null;
        for (AnnotationNode annotation : annotations) {
            if (annotation.desc.equals(desc)) return annotation;
        }
        return null;
    }

    private void rewrite(ClassNode node, MethodNode method) {
        InsnList insns = method.instructions;
        for (AbstractInsnNode insn = insns.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof MethodInsnNode) {
                insn = rewriteMethod(node, method, (MethodInsnNode) insn);
            } else if (insn instanceof FieldInsnNode) {
                insn = rewriteField(node, method, (FieldInsnNode) insn);
            } else if (insn instanceof InvokeDynamicInsnNode) {
                rewriteHandles(node, (InvokeDynamicInsnNode) insn);
            }
        }
    }

    private AbstractInsnNode rewriteMethod(ClassNode node, MethodNode method, MethodInsnNode insn) {
        if (insn.owner.startsWith("[")) return insn;
        String[] replacement = index.overrides.get(insn.owner + "." + insn.name + insn.desc);
        if (replacement != null && insn.getOpcode() == Opcodes.INVOKESTATIC) {
            if (!index.hasStaticMethod(replacement[0], replacement[1] + " " + mapDesc(insn.desc))) {
                coverage.note(replacement[0] + "." + replacement[1] + " doesn't match " + insn.owner + "." + insn.name);
            }
            redirect(insn, replacement[0], replacement[1], insn.desc);
            return insn;
        }
        boolean apiOwner = isApi(insn.owner);
        if (!apiOwner && !isGenerated(insn.owner)) return insn;
        if (OBJECT_METHODS.contains(insn.name + " " + insn.desc)) return insn;
        if (generatedDeclares(insn.owner, insn.name, insn.desc, false)) return insn;

        String api = apiAncestor(insn.owner);
        if (!isApi(api)) return insn;
        boolean fromGenerated = isGenerated(insn.owner);

        if ("<init>".equals(insn.name)) return rewriteConstructor(node, method, insn, api);

        String base = baseFor(api);
        if (insn.getOpcode() == Opcodes.INVOKESPECIAL && base != null) {
            // super.hook(...) where the base declares the hook
            if (index.hasMethod(base, insn.name + " " + mapDesc(insn.desc))) {
                insn.owner = base;
                return insn;
            }
        } else if (fromGenerated && base != null
            && insn.getOpcode() != Opcodes.INVOKESTATIC
            && index.hasMethod(base, insn.name + " " + mapDesc(insn.desc))) {
                // this.hook(...): stays virtual so converted overrides run
                return insn;
            }

        boolean isStatic = insn.getOpcode() == Opcodes.INVOKESTATIC;
        for (String type : index.ancestors(api)) {
            BridgeIndex.TypeMapping mapping = index.types.get(type);
            if (mapping == null) continue;
            String expected = isStatic ? insn.desc : withReceiver(type, insn.desc);
            if (mapping.bridge != null && index.hasStaticMethod(mapping.bridge, insn.name + " " + mapDesc(expected))) {
                redirect(insn, mapping.bridge, insn.name, expected);
                return insn;
            }
        }

        BridgeIndex.TypeMapping mapping = directMapping(api);
        if (mapping != null && isDirectTarget(mapping.target)) {
            String member = insn.name + " " + mapDesc(insn.desc);
            boolean known = index.classes.containsKey(mapping.target);
            if (!known || index.hasMethod(mapping.target, member)) {
                if (known) {
                    boolean itf = index.classes.get(mapping.target).isInterface;
                    if (!isStatic && insn.getOpcode() != Opcodes.INVOKESPECIAL) {
                        insn.setOpcode(itf ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL);
                    }
                    insn.itf = itf;
                }
                return insn;
            }
        }

        coverage.missing(api, insn.name, insn.desc, node.name);
        String stubDesc = isStatic ? insn.desc : withReceiver(api, insn.desc);
        redirect(insn, MISSING_STUBS, stub(stubDesc, api, insn.name, insn.desc), stubDesc);
        return insn;
    }

    private AbstractInsnNode rewriteConstructor(ClassNode node, MethodNode method, MethodInsnNode insn, String api) {
        if (isGenerated(insn.owner)) return insn;
        boolean superCall = "<init>".equals(method.name) && insn.owner.equals(originalSuper.get(node.name))
            && findNew(insn) == null;
        if (superCall) {
            String base = index.bases.get(insn.owner);
            BridgeIndex.TypeMapping superMapping = index.types.get(insn.owner);
            if (base != null) {
                insn.owner = base;
                if (!index.hasMethod(base, "<init> " + mapDesc(insn.desc))) {
                    coverage.missing(api, "<init>", insn.desc, node.name);
                }
            } else if (superMapping == null) {
                placeholders.put(insn.owner, true);
                placeholderConstructors.computeIfAbsent(insn.owner, k -> new TreeSet<>())
                    .add(insn.desc);
                coverage.missing(api, "<init>", insn.desc, node.name);
            } else if (index.classes.containsKey(superMapping.target)
                && !index.hasMethod(superMapping.target, "<init> " + mapDesc(insn.desc))) {
                    coverage.missing(api, "<init>", insn.desc, node.name);
                }
            return insn;
        }

        String created = Type.getObjectType(insn.owner)
            .getDescriptor();
        String factoryDesc = insn.desc.substring(0, insn.desc.indexOf(')') + 1) + created;
        BridgeIndex.TypeMapping mapping = index.types.get(insn.owner);
        if (mapping != null && mapping.bridge != null
            && index.hasStaticMethod(mapping.bridge, "new$ " + mapDesc(factoryDesc))) {
            return replaceNew(method, insn, mapping.bridge, "new$", factoryDesc);
        }
        if (mapping != null && isDirectTarget(mapping.target)) {
            boolean known = index.classes.containsKey(mapping.target);
            if (!known || index.hasMethod(mapping.target, "<init> " + mapDesc(insn.desc))) return insn;
        }
        coverage.missing(insn.owner, "<init>", insn.desc, node.name);
        return replaceNew(method, insn, MISSING_STUBS, stub(factoryDesc, insn.owner, "<init>", insn.desc), factoryDesc);
    }

    /** NEW T; DUP; args; INVOKESPECIAL T.<init> becomes args; INVOKESTATIC owner.name returning T. */
    private AbstractInsnNode replaceNew(MethodNode method, MethodInsnNode init, String owner, String name,
        String desc) {
        TypeInsnNode created = findNew(init);
        AbstractInsnNode dup = created == null ? null : nextReal(created);
        if (created == null || dup == null || dup.getOpcode() != Opcodes.DUP) {
            coverage.note("Couldn't redirect a constructor in " + method.name + ": unexpected bytecode shape");
            return init;
        }
        LabelNode label = labelBefore(created);
        if (label != null) {
            for (AbstractInsnNode n = dup.getNext(); n != null && n != init; n = n.getNext()) {
                if (n instanceof FrameNode && ((FrameNode) n).stack != null) {
                    ((FrameNode) n).stack.removeIf(value -> value == label);
                }
            }
        }
        method.instructions.remove(created);
        method.instructions.remove(dup);
        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, owner, name, desc, false);
        method.instructions.set(init, call);
        return call;
    }

    private static TypeInsnNode findNew(MethodInsnNode init) {
        int depth = 0;
        for (AbstractInsnNode n = init.getPrevious(); n != null; n = n.getPrevious()) {
            if (n.getOpcode() == Opcodes.INVOKESPECIAL && "<init>".equals(((MethodInsnNode) n).name)) {
                depth++;
            } else if (n.getOpcode() == Opcodes.NEW) {
                if (depth == 0) return ((TypeInsnNode) n).desc.equals(init.owner) ? (TypeInsnNode) n : null;
                depth--;
            }
        }
        return null;
    }

    private static AbstractInsnNode nextReal(AbstractInsnNode insn) {
        AbstractInsnNode n = insn.getNext();
        while (n != null && n.getOpcode() < 0) n = n.getNext();
        return n;
    }

    private static LabelNode labelBefore(AbstractInsnNode insn) {
        for (AbstractInsnNode n = insn.getPrevious(); n != null; n = n.getPrevious()) {
            if (n instanceof LabelNode) return (LabelNode) n;
            if (n.getOpcode() >= 0) return null;
        }
        return null;
    }

    private AbstractInsnNode rewriteField(ClassNode node, MethodNode method, FieldInsnNode insn) {
        boolean apiOwner = isApi(insn.owner);
        if (!apiOwner && !isGenerated(insn.owner)) return insn;
        if (generatedDeclares(insn.owner, insn.name, insn.desc, true)) return insn;
        String api = apiAncestor(insn.owner);
        if (!isApi(api)) return insn;

        String mappedMember = insn.name + " " + types.mapDesc(insn.desc);
        String base = baseFor(api);
        if (isGenerated(insn.owner) && base != null && index.hasField(base, mappedMember)) return insn;

        boolean isStatic = insn.getOpcode() == Opcodes.GETSTATIC || insn.getOpcode() == Opcodes.PUTSTATIC;
        boolean get = insn.getOpcode() == Opcodes.GETFIELD || insn.getOpcode() == Opcodes.GETSTATIC;
        String accessor = insn.name + (get ? "$get" : "$set");
        for (String type : index.ancestors(api)) {
            BridgeIndex.TypeMapping mapping = index.types.get(type);
            if (mapping == null) continue;
            String expected = fieldAccessorDesc(isStatic, get, type, insn.desc);
            if (mapping.bridge != null && index.hasStaticMethod(mapping.bridge, accessor + " " + mapDesc(expected))) {
                MethodInsnNode call = new MethodInsnNode(
                    Opcodes.INVOKESTATIC,
                    mapping.bridge,
                    accessor,
                    expected,
                    false);
                method.instructions.set(insn, call);
                return call;
            }
        }

        BridgeIndex.TypeMapping mapping = directMapping(api);
        if (mapping != null && isDirectTarget(mapping.target)) {
            boolean known = index.classes.containsKey(mapping.target);
            if (!known || index.hasField(mapping.target, mappedMember)) return insn;
        }

        coverage.missing(api, insn.name, insn.desc, node.name);
        String desc = fieldAccessorDesc(isStatic, get, api, insn.desc);
        MethodInsnNode call = new MethodInsnNode(
            Opcodes.INVOKESTATIC,
            MISSING_STUBS,
            stub(desc, api, insn.name, insn.desc),
            desc,
            false);
        method.instructions.set(insn, call);
        return call;
    }

    private static String fieldAccessorDesc(boolean isStatic, boolean get, String owner, String fieldDesc) {
        String receiver = isStatic ? ""
            : Type.getObjectType(owner)
                .getDescriptor();
        return get ? "(" + receiver + ")" + fieldDesc : "(" + receiver + fieldDesc + ")V";
    }

    /** Method references to bridged members, as in {@code Entity::getX}, point at the bridge too. */
    private void rewriteHandles(ClassNode node, InvokeDynamicInsnNode insn) {
        for (int i = 0; i < insn.bsmArgs.length; i++) {
            if (!(insn.bsmArgs[i] instanceof Handle)) continue;
            Handle handle = (Handle) insn.bsmArgs[i];
            if (!isApi(handle.getOwner()) && !isGenerated(handle.getOwner())) continue;
            if (generatedDeclares(handle.getOwner(), handle.getName(), handle.getDesc(), false)) continue;
            String api = apiAncestor(handle.getOwner());
            if (!isApi(api)) continue;
            insn.bsmArgs[i] = redirectHandle(node, handle, api);
        }
    }

    private Handle redirectHandle(ClassNode node, Handle handle, String api) {
        int tag = handle.getTag();
        if (tag == Opcodes.H_NEWINVOKESPECIAL) {
            String created = Type.getObjectType(handle.getOwner())
                .getDescriptor();
            String factoryDesc = handle.getDesc()
                .substring(
                    0,
                    handle.getDesc()
                        .indexOf(')') + 1)
                + created;
            BridgeIndex.TypeMapping mapping = index.types.get(handle.getOwner());
            if (mapping != null && mapping.bridge != null
                && index.hasStaticMethod(mapping.bridge, "new$ " + mapDesc(factoryDesc))) {
                return new Handle(Opcodes.H_INVOKESTATIC, mapping.bridge, "new$", factoryDesc, false);
            }
            if (mapping != null && isDirectTarget(mapping.target)) return handle;
            coverage.missing(handle.getOwner(), "<init>", handle.getDesc(), node.name);
            return new Handle(
                Opcodes.H_INVOKESTATIC,
                MISSING_STUBS,
                stub(factoryDesc, handle.getOwner(), "<init>", handle.getDesc()),
                factoryDesc,
                false);
        }
        if (tag != Opcodes.H_INVOKEVIRTUAL && tag != Opcodes.H_INVOKEINTERFACE && tag != Opcodes.H_INVOKESTATIC) {
            return handle;
        }
        boolean isStatic = tag == Opcodes.H_INVOKESTATIC;
        for (String type : index.ancestors(api)) {
            BridgeIndex.TypeMapping mapping = index.types.get(type);
            if (mapping == null) continue;
            String expected = isStatic ? handle.getDesc() : withReceiver(type, handle.getDesc());
            if (mapping.bridge != null
                && index.hasStaticMethod(mapping.bridge, handle.getName() + " " + mapDesc(expected))) {
                return new Handle(Opcodes.H_INVOKESTATIC, mapping.bridge, handle.getName(), expected, false);
            }
        }
        BridgeIndex.TypeMapping mapping = directMapping(api);
        if (mapping != null && isDirectTarget(mapping.target)) return handle;
        coverage.missing(api, handle.getName(), handle.getDesc(), node.name);
        String desc = isStatic ? handle.getDesc() : withReceiver(api, handle.getDesc());
        return new Handle(
            Opcodes.H_INVOKESTATIC,
            MISSING_STUBS,
            stub(desc, api, handle.getName(), handle.getDesc()),
            desc,
            false);
    }

    private void redirect(MethodInsnNode insn, String owner, String name, String desc) {
        insn.setOpcode(Opcodes.INVOKESTATIC);
        insn.owner = owner;
        insn.name = name;
        insn.desc = desc;
        insn.itf = false;
    }

    private static String withReceiver(String owner, String desc) {
        return "(" + Type.getObjectType(owner)
            .getDescriptor() + desc.substring(1);
    }

    /** Overrides of 1.20 methods the bridge never calls are dead code; worth knowing about. */
    private void checkOverride(ClassNode node, MethodNode method, String api) {
        if ((method.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0 || !SRG.matcher(method.name)
            .matches() || !isApi(api)) {
            return;
        }
        String member = method.name + " " + mapDesc(method.desc);
        String base = baseFor(api);
        BridgeIndex.TypeMapping mapping = directMapping(api);
        String target = base != null ? base : mapping != null ? mapping.target : null;
        if (target == null || !index.hasMethod(target, member)) {
            coverage.unhooked(api, method.name, method.desc, node.name);
        }
    }

    /** 1.7.10 creates entities through a (World) constructor. */
    private void addWorldConstructor(ClassNode node) {
        String typed = "(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V";
        String world = "(Lnet/minecraft/world/level/Level;)V";
        boolean hasTyped = false;
        for (MethodNode m : node.methods) {
            if ("<init>".equals(m.name) && world.equals(m.desc)) return;
            if ("<init>".equals(m.name) && typed.equals(m.desc)) hasTyped = true;
        }
        if (!hasTyped) {
            coverage.note(node.name + " has no (EntityType, Level) constructor, so 1.7.10 can't create it");
            return;
        }
        MethodNode ctor = new MethodNode(Opcodes.ACC_PUBLIC, "<init>", world, null, null);
        InsnList code = ctor.instructions;
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new LdcInsnNode(Type.getObjectType(node.name)));
        code.add(
            new MethodInsnNode(
                Opcodes.INVOKESTATIC,
                ENTITY_TYPES,
                "forClass",
                "(Ljava/lang/Class;)Lnet/minecraft/world/entity/EntityType;",
                false));
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, node.name, "<init>", typed, false));
        code.add(new InsnNode(Opcodes.RETURN));
        ctor.maxStack = 3;
        ctor.maxLocals = 2;
        node.methods.add(ctor);
    }

    // Stubs and placeholders

    private String stub(String desc, String owner, String name, String originalDesc) {
        String message = "Mob Backport 1 has no bridge for " + owner + "." + name + originalDesc;
        String key = desc + " " + message;
        String existing = stubs.get(key);
        if (existing != null) return existing;
        String stubName = "s" + stubs.size();
        stubs.put(key, stubName);
        return stubName;
    }

    private List<ClassNode> extraClasses() {
        List<ClassNode> extra = new ArrayList<>();
        ClassNode stubClass = new ClassNode();
        stubClass.visit(
            Opcodes.V1_8,
            Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL | Opcodes.ACC_SUPER,
            MISSING_STUBS,
            null,
            "java/lang/Object",
            null);
        for (Map.Entry<String, String> stub : stubs.entrySet()) {
            String desc = stub.getKey()
                .substring(
                    0,
                    stub.getKey()
                        .indexOf(' '));
            String message = stub.getKey()
                .substring(
                    stub.getKey()
                        .indexOf(' ') + 1);
            MethodNode m = new MethodNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, stub.getValue(), desc, null, null);
            failWith(m.instructions, message);
            m.maxStack = 1;
            m.maxLocals = Type.getArgumentsAndReturnSizes(desc) >> 2;
            stubClass.methods.add(m);
        }
        extra.add(stubClass);

        // Placeholders take their 1.20 supertypes, so they stay assignable where the verifier checks
        List<String> work = new ArrayList<>(placeholders.keySet());
        Set<String> done = new HashSet<>();
        while (!work.isEmpty()) {
            String name = work.remove(work.size() - 1);
            if (!done.add(name)) continue;
            BridgeIndex.ClassInfo info = index.hierarchy.get(name);
            boolean isClass = placeholders.get(name) || (info != null && !info.isInterface);
            String superName = "java/lang/Object";
            List<String> interfaces = new ArrayList<>();
            if (info != null) {
                if (isClass && info.superName != null) superName = placeholderSuper(info.superName, work);
                for (String itf : info.interfaces) {
                    String mapped = placeholderInterface(itf, work);
                    if (mapped != null) interfaces.add(mapped);
                }
            }
            ClassNode node = new ClassNode();
            node.visit(
                Opcodes.V1_8,
                Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT | (isClass ? Opcodes.ACC_SUPER : Opcodes.ACC_INTERFACE),
                name,
                null,
                superName,
                interfaces.toArray(new String[0]));
            Set<String> ctors = placeholderConstructors.get(name);
            if (isClass && ctors != null) {
                for (String desc : ctors) {
                    // Never constructed: it throws before calling a super constructor, which the verifier allows
                    MethodNode m = new MethodNode(Opcodes.ACC_PUBLIC, "<init>", desc, null, null);
                    failWith(m.instructions, "Mob Backport 1 has no bridge for " + name);
                    m.maxStack = 1;
                    m.maxLocals = Type.getArgumentsAndReturnSizes(desc) >> 2;
                    node.methods.add(m);
                }
            }
            extra.add(node);
        }
        return extra;
    }

    /** A placeholder's superclass in 1.20 space: a base, a mapped type, another placeholder or a JDK class. */
    private String placeholderSuper(String superName, List<String> work) {
        String base = index.bases.get(superName);
        if (base != null) return base;
        if (index.types.containsKey(superName) || !isApi(superName)) return superName;
        placeholders.put(superName, true);
        work.add(superName);
        return superName;
    }

    private String placeholderInterface(String itf, List<String> work) {
        if (!isApi(itf)) return itf;
        BridgeIndex.TypeMapping mapping = index.types.get(itf);
        if (mapping != null) {
            BridgeIndex.ClassInfo target = index.classes.get(mapping.target);
            return target == null || target.isInterface ? itf : null;
        }
        if (!placeholders.containsKey(itf)) placeholders.put(itf, false);
        work.add(itf);
        return itf;
    }

    private static void failWith(InsnList code, String message) {
        code.add(new LdcInsnNode(message));
        code.add(
            new MethodInsnNode(
                Opcodes.INVOKESTATIC,
                FAIL_OWNER,
                "fail",
                "(Ljava/lang/String;)Ljava/lang/RuntimeException;",
                false));
        code.add(new InsnNode(Opcodes.ATHROW));
    }

    private byte[] write(ClassNode node) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(new ClassRemapper(writer, types));
        return writer.toByteArray();
    }

    /** What the bridge doesn't cover yet. */
    static final class Coverage {

        private final Map<String, Set<String>> missing = new TreeMap<>();
        private final Map<String, Set<String>> unhooked = new TreeMap<>();
        private final Set<String> placeholders = new TreeSet<>();
        private final List<String> notes = new ArrayList<>();

        void missing(String owner, String name, String desc, String user) {
            missing.computeIfAbsent(owner + "." + name + desc, k -> new TreeSet<>())
                .add(user);
        }

        void unhooked(String owner, String name, String desc, String user) {
            unhooked.computeIfAbsent(owner + "." + name + desc, k -> new TreeSet<>())
                .add(user);
        }

        void placeholder(String type) {
            placeholders.add(type);
        }

        void note(String note) {
            notes.add(note);
        }

        String report() {
            StringBuilder out = new StringBuilder();
            out.append("# Mob Backport 1 bridge coverage\n")
                .append("missing members: ")
                .append(missing.size())
                .append('\n')
                .append("unhooked overrides: ")
                .append(unhooked.size())
                .append('\n')
                .append("placeholder types: ")
                .append(placeholders.size())
                .append("\n\n");
            section(out, "Missing members (used by)", missing);
            section(out, "Overrides the bridge never calls", unhooked);
            out.append("## Placeholder types\n");
            for (String type : placeholders) out.append(type)
                .append('\n');
            if (!notes.isEmpty()) {
                out.append("\n## Notes\n");
                for (String note : notes) out.append(note)
                    .append('\n');
            }
            return out.toString();
        }

        private static void section(StringBuilder out, String title, Map<String, Set<String>> entries) {
            out.append("## ")
                .append(title)
                .append('\n');
            for (Map.Entry<String, Set<String>> entry : entries.entrySet()) {
                out.append(entry.getKey())
                    .append("  <- ")
                    .append(String.join(", ", shortNames(entry.getValue())))
                    .append('\n');
            }
            out.append('\n');
        }

        private static List<String> shortNames(Set<String> names) {
            List<String> result = new ArrayList<>();
            for (String name : names)
                result.add(name.startsWith(GENERATED) ? name.substring(GENERATED.length()) : name);
            return result;
        }
    }
}
