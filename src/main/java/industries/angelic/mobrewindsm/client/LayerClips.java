package industries.angelic.mobrewindsm.client;

import static industries.angelic.mobrewindsm.client.LayerData.number;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

import industries.angelic.mobrewindsm.client.LayerData.Bone;

/** Keyframe channels from the installed mod's AnimationDefinition builders. */
final class LayerClips {

    private final Map<String, Clip> clips = new HashMap<>();

    LayerClips(LayerData mesh, String file) {
        Clip clip = null;
        String part = null;
        Channel channel = null;
        for (AbstractInsnNode op : LayerData.instructions("animations/" + file, "<clinit>")) {
            if (op instanceof LdcInsnNode ldc && ldc.cst instanceof String name) part = name;
            if (op instanceof FieldInsnNode field) {
                if (op.getOpcode() == Opcodes.PUTSTATIC) clips.put(field.name, clip);
                else if (field.owner.endsWith("$Targets")) {
                    channel = new Channel(mesh.bones.get(part), field.name);
                    clip.channels.add(channel);
                } else if (field.owner.endsWith("$Interpolations")) {
                    AbstractInsnNode vec = op.getPrevious();
                    channel.add(
                        number(vec, 4),
                        number(vec, 3),
                        number(vec, 2),
                        number(vec, 1),
                        field.name.equals("f_232230_"));
                }
            }
            if (op instanceof MethodInsnNode call) {
                if (call.name.equals("m_232275_")) clip = new Clip(number(op, 1));
                if (call.name.equals("m_232274_")) clip.loop = true;
            }
        }
    }

    void apply(String name, float ticks, float weight) {
        if (weight <= 0) return;
        Clip clip = clips.get(name);
        if (clip == null) return;
        float seconds = ticks * .05F;
        if (clip.loop) seconds %= clip.duration;
        for (Channel channel : clip.channels) channel.apply(seconds, weight);
    }

    private static final class Clip {

        final List<Channel> channels = new ArrayList<>();
        final float duration;
        boolean loop;

        Clip(float duration) {
            this.duration = duration;
        }
    }

    private static final class Channel {

        private final Bone bone;
        private final String target;
        private final List<Frame> keys = new ArrayList<>();

        Channel(Bone bone, String target) {
            this.bone = java.util.Objects.requireNonNull(bone, "Unknown animation part");
            this.target = target;
        }

        void add(float time, float x, float y, float z, boolean smooth) {
            switch (target) {
                case "f_232250_" -> y = -y;
                case "f_232251_" -> {
                    x *= Math.PI / 180;
                    y *= Math.PI / 180;
                    z *= Math.PI / 180;
                }
                case "f_232252_" -> {
                    x--;
                    y--;
                    z--;
                }
                default -> throw new IllegalStateException("Unknown channel " + target);
            }
            keys.add(new Frame(time, x, y, z, smooth));
        }

        void apply(float seconds, float weight) {
            int last = keys.size() - 1;
            int end = 0;
            while (end < last && keys.get(end).time < seconds) end++;
            int start = Math.max(0, end - 1);
            Frame a = keys.get(start), b = keys.get(end);
            float t = b.time == a.time ? 0 : Math.min(1, Math.max(0, (seconds - a.time) / (b.time - a.time)));
            Frame before = keys.get(Math.max(0, start - 1)), after = keys.get(Math.min(last, end + 1));
            float x = weight * sample(before.x, a.x, b.x, after.x, t, b.smooth);
            float y = weight * sample(before.y, a.y, b.y, after.y, t, b.smooth);
            float z = weight * sample(before.z, a.z, b.z, after.z, t, b.smooth);
            switch (target) {
                case "f_232250_" -> {
                    bone.rotationPointX += x;
                    bone.rotationPointY += y;
                    bone.rotationPointZ += z;
                }
                case "f_232251_" -> {
                    bone.rotateAngleX += x;
                    bone.rotateAngleY += y;
                    bone.rotateAngleZ += z;
                }
                case "f_232252_" -> {
                    bone.sx += x;
                    bone.sy += y;
                    bone.sz += z;
                }
            }
        }

        private static float sample(float p, float a, float b, float q, float t, boolean smooth) {
            if (!smooth) return a + t * (b - a);
            return a + .5F * t * ((b - p) + t * ((2 * p - 5 * a + 4 * b - q) + t * (3 * (a - b) + q - p)));
        }
    }

    private static final class Frame {

        final float time, x, y, z;
        final boolean smooth;

        Frame(float time, float x, float y, float z, boolean smooth) {
            this.time = time;
            this.x = x;
            this.y = y;
            this.z = z;
            this.smooth = smooth;
        }
    }
}
