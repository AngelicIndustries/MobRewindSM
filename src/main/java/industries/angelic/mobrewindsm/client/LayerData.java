package industries.angelic.mobrewindsm.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

import org.lwjgl.opengl.GL11;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import com.google.common.io.ByteStreams;

import industries.angelic.depensurer.api.DepEnsurerAPI;
import industries.angelic.mobrewindsm.MobRewindSM;

/** Blockbench Java exports. Read literal mesh builder arguments without defining or running the source classes. */
final class LayerData {

    final Map<String, Bone> bones = new LinkedHashMap<>();
    final ModelRenderer root;

    static AbstractInsnNode[] instructions(String file, String method) {
        String path = "net/mcreator/skarriermobs/client/model/" + file + ".class";
        try (InputStream stream = DepEnsurerAPI.open(MobRewindSM.MODID, "sm112", path)) {
            if (stream == null) throw new IOException("Missing " + path);
            byte[] data = ByteStreams.toByteArray(stream);
            // ASM 5 accepts the constant pool in these model definitions with the Java 8 header.
            data[7] = Opcodes.V1_8;
            ClassNode node = new ClassNode();
            new ClassReader(data).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            for (MethodNode m : node.methods) if (m.name.equals(method)) return m.instructions.toArray();
            throw new IOException("Missing " + method + " in " + path);
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read Skarrier model metadata", failure);
        }
    }

    static float number(AbstractInsnNode op, int back) {
        while (back-- > 0) op = op.getPrevious();
        if (op instanceof LdcInsnNode ldc) return ((Number) ldc.cst).floatValue();
        if (op instanceof IntInsnNode i) return i.operand;
        int code = op.getOpcode();
        if (code >= Opcodes.ICONST_M1 && code <= Opcodes.ICONST_5) return code - Opcodes.ICONST_0;
        if (code >= Opcodes.FCONST_0 && code <= Opcodes.FCONST_2) return code - Opcodes.FCONST_0;
        if (code == Opcodes.DCONST_0 || code == Opcodes.DCONST_1) return code - Opcodes.DCONST_0;
        throw new IllegalStateException("Expected a constant, got opcode " + code);
    }

    LayerData(ModelBase model, String file) {
        AbstractInsnNode[] ops = instructions(file, "createBodyLayer");
        for (AbstractInsnNode op : ops) if (op instanceof MethodInsnNode call && call.name.equals("m_171565_")) {
            model.textureWidth = (int) number(op, 2);
            model.textureHeight = (int) number(op, 1);
        }
        root = new ModelRenderer(model);
        Map<Integer, ModelRenderer> slots = new HashMap<>();
        ModelRenderer parent = null;
        Bone bone = null;
        String name = null;
        for (AbstractInsnNode op : ops) {
            if (op instanceof LdcInsnNode ldc && ldc.cst instanceof String key) name = key;
            if (op.getOpcode() == Opcodes.ALOAD) parent = slots.get(((VarInsnNode) op).var);
            if (!(op instanceof MethodInsnNode call)) continue;
            switch (call.name) {
                case "m_171576_" -> slots.put(((VarInsnNode) op.getNext()).var, root);
                case "m_171558_" -> bone = new Bone(model);
                case "m_171514_" -> bone.setTextureOffset((int) number(op, 2), (int) number(op, 1));
                case "m_171480_" -> bone.mirror = true;
                case "m_171555_" -> bone.mirror = number(op, 1) != 0;
                case "m_171488_" -> bone.addBox(
                    number(op, 10),
                    number(op, 9),
                    number(op, 8),
                    (int) number(op, 7),
                    (int) number(op, 6),
                    (int) number(op, 5),
                    number(op, 2));
                case "m_171419_" -> bone.origin(number(op, 3), number(op, 2), number(op, 1));
                case "m_171423_" -> {
                    bone.rx = number(op, 3);
                    bone.ry = number(op, 2);
                    bone.rz = number(op, 1);
                    bone.origin(number(op, 6), number(op, 5), number(op, 4));
                }
                case "m_171599_" -> {
                    parent.addChild(bone);
                    bones.put(name, bone);
                    slots.put(((VarInsnNode) op.getNext()).var, bone);
                }
            }
        }
        if (bones.isEmpty()) throw new IllegalStateException("Empty layer " + file);
    }

    static final class Bone extends ModelRenderer {

        private float x, y, z, rx, ry, rz;
        float sx, sy, sz;

        Bone(ModelBase model) {
            super(model);
        }

        void origin(float a, float b, float c) {
            x = a;
            y = b;
            z = c;
            reset();
        }

        void reset() {
            setRotationPoint(x, y, z);
            rotateAngleX = rx;
            rotateAngleY = ry;
            rotateAngleZ = rz;
            sx = sy = sz = 1;
        }

        @Override
        public void render(float unit) {
            if (isHidden || !showModel) return;
            if (sx == 1 && sy == 1 && sz == 1) {
                super.render(unit);
                return;
            }
            float a = rotationPointX, b = rotationPointY, c = rotationPointZ;
            float rx = rotateAngleX, ry = rotateAngleY, rz = rotateAngleZ;
            GL11.glPushMatrix();
            try {
                postRender(unit);
                GL11.glScalef(sx, sy, sz);
                setRotationPoint(0, 0, 0);
                rotateAngleX = rotateAngleY = rotateAngleZ = 0;
                super.render(unit);
            } finally {
                setRotationPoint(a, b, c);
                rotateAngleX = rx;
                rotateAngleY = ry;
                rotateAngleZ = rz;
                GL11.glPopMatrix();
            }
        }
    }
}
