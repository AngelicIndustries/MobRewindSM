package industries.angelic.mobrewindsm.client;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.ToLongBiFunction;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MathHelper;

import com.geckolib.animation.state.ModelPose;

import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.BodyShape;
import industries.angelic.mobrewindsm.common.WingSpace;
import industries.angelic.mobrewindsm.common.endorah.Body;
import industries.angelic.mobrewindsm.common.wild.Gadlisk;
import industries.angelic.mobrewindsm.common.wild.Voidrake;

/** These wings have no hit targets. Resolve them once per visible mob, across all render passes. */
final class WingClearance {

    private static final Map<EntityLiving, WingClearance> STATES = new WeakHashMap<>();
    private final ToLongBiFunction<EntityLiving, BodyPose> check = checker();
    private int tick = -1, nextCheck;
    private long mask;
    private float left, right, oldLeft, oldRight;

    @SuppressWarnings("unchecked")
    private static ToLongBiFunction<EntityLiving, BodyPose> checker() {
        BodyShape<EntityLiving> open = WingSpace::open;
        try {
            return (ToLongBiFunction<EntityLiving, BodyPose>) Class
                .forName("industries.angelic.behavioral.entity.body.FoldingParts")
                .getConstructor(BodyShape.class, int.class)
                .newInstance(open, 6);
        } catch (ClassNotFoundException | NoSuchMethodException oldVersion) {
            return new BodyClearance<>(open, Collections.emptySet())::blocked;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot create Behavioral wing clearance", ex);
        }
    }

    private static WingClearance state(EntityLiving mob) {
        WingClearance w = STATES.computeIfAbsent(mob, key -> new WingClearance());
        int now = mob.ticksExisted;
        if (now == w.tick) return w;
        if (now >= w.nextCheck || now < w.tick) {
            w.mask = w.check.applyAsLong(mob, new BodyPose(mob.posX, mob.posY, mob.posZ, mob.renderYawOffset, 0, 0, 0));
            w.nextCheck = now + 3;
        }
        int dt = w.tick < 0 ? 10 : MathHelper.clamp_int(now - w.tick, 1, 10);
        w.oldLeft = w.left;
        w.oldRight = w.right;
        w.left = MathHelper.clamp_float(w.left + dt * ((w.mask & 1) == 0 ? -.1F : .25F), 0, 1);
        w.right = MathHelper.clamp_float(w.right + dt * ((w.mask & 2) == 0 ? -.1F : .25F), 0, 1);
        if (dt > 1) {
            w.oldLeft = w.left;
            w.oldRight = w.right;
        }
        w.tick = now;
        return w;
    }

    private float amount(int side, float partial) {
        return side > 0 ? oldLeft + partial * (left - oldLeft) : oldRight + partial * (right - oldRight);
    }

    static void apply(EntityLiving mob, LayerData mesh, float partial) {
        WingClearance w = state(mob);
        for (int side = 1; side >= -1; side -= 2) {
            float weight = w.amount(side, partial);
            if (weight <= 0) continue;
            if (mob instanceof Voidrake) {
                // Tilt the front pair above the rear pair so the two membranes never coincide.
                tuck(mesh, side > 0 ? "wing1" : "wing2", weight, side, .29F);
                tuck(mesh, side > 0 ? "wing4" : "wing3", weight, side, -.14F);
            } else if (mob instanceof Gadlisk) tuck(mesh, side > 0 ? "wingleft1" : "wingright1", weight, side, .1F);
            else tuck(mesh, side > 0 ? "wing1" : "wing2", weight, side, 0);
        }
    }

    private static void tuck(LayerData mesh, String name, float weight, int side, float tilt) {
        LayerData.Bone wing = mesh.bones.get(name);
        if (wing == null) return;
        float yaw = -side * 1.5F;
        if (tilt == 0) yaw += side * .3927F; // Serene's child plane already sweeps back.
        wing.rotateAngleY += weight * (yaw - wing.rotateAngleY);
        wing.rotateAngleZ *= 1 - weight;
        wing.rotateAngleX += weight * (tilt - wing.rotateAngleX);
    }

    static void apply(Body mob, ModelPose pose, float partial) {
        WingClearance w = state(mob);
        fold(pose, "wingleft", w.amount(1, partial), 1);
        fold(pose, "wingright", w.amount(-1, partial), -1);
    }

    private static void fold(ModelPose pose, String wing, float weight, int side) {
        if (weight <= 0) return;
        // Gecko mirrors model X. The membrane extends 68 pixels past the elbow and
        // starts just 20 pixels above the floor. Limit its roll independently of the tip.
        pose.get(wing + "1")
            .ifPresent(
                b -> b.setRotY(b.getRotY() * (1 - weight) + side * 1.48F * weight)
                    .setRotZ(b.getRotZ() * (1 - weight))
                    .setRotX(b.getRotX() * (1 - weight)));
        pose.get(wing + "2")
            .ifPresent(
                b -> b.setRotZ(b.getRotZ() * (1 - weight) + side * .22F * weight)
                    .setRotY(b.getRotY() * (1 - weight))
                    .setRotX(b.getRotX() * (1 - weight)));
        pose.get(wing + "3")
            .ifPresent(
                b -> b.setRotZ(b.getRotZ() * (1 - weight) + side * .8F * weight)
                    .setRotY(b.getRotY() * (1 - weight))
                    .setRotX(b.getRotX() * (1 - weight)));
    }
}
