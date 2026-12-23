package industries.angelic.mobrewindsm.common;

import java.util.Collections;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLiving;

import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.BodyShape;
import industries.angelic.mobrewindsm.common.endorah.Body;
import industries.angelic.mobrewindsm.common.wild.Gadlisk;
import industries.angelic.mobrewindsm.common.wild.Serene;
import industries.angelic.mobrewindsm.common.wild.Voidrake;

public final class WingSpace {

    private WingSpace() {}

    // The pinned Behavioral release has BodyClearance but predates the shared flight policy.
    @SuppressWarnings("unchecked")
    private static Predicate<EntityLiving> register(BodyShape<EntityLiving> open, Class<?>... types) {
        try {
            return (Predicate<EntityLiving>) Class.forName("industries.angelic.behavioral.entity.body.WingFlight")
                .getMethod("register", BodyShape.class, Class[].class)
                .invoke(null, open, types);
        } catch (ClassNotFoundException | NoSuchMethodException older) {
            BodyClearance<EntityLiving> clearance = new BodyClearance<>(open, Collections.emptySet());
            return mob -> mob.worldObj == null || mob.worldObj.isRemote
                || mob.noClip
                || clearance.fitsAt(
                    mob,
                    new BodyPose(mob.posX, mob.posY, mob.posZ, mob.renderYawOffset, mob.rotationPitch, 0, 0));
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot register wing clearance", ex);
        }
    }

    private static final Predicate<EntityLiving> LIFT = register(
        WingSpace::open,
        Voidrake.class,
        Gadlisk.class,
        Body.class);

    public static void travel(EntityLiving mob) {
        if (!LIFT.test(mob)) {
            // Older FlightMotor builds did not apply gravity on a blocked stroke.
            mob.motionY = Math.min(mob.motionY, -.08);
            mob.fallDistance = 0;
        }
        FlightMotor.travel(mob);
    }

    public static void open(EntityLiving mob, BodyPose pose, BodyShape.Parts out) {
        double a = Math.toRadians(pose.yaw), c = Math.cos(a), s = Math.sin(a);
        for (int side = 1; side >= -1; side -= 2) {
            out.none();
            if (mob instanceof Voidrake) {
                // Two adjacent pairs, rooted 15 pixels off center, 34 pixels long.
                for (int i = 0; i < 4; i++) slab(out, c, s, side * (1.2 + .53 * i), -.25, .3, .98, 1.75, 4);
            } else if (mob instanceof Gadlisk) {
                slab(out, c, s, side * .65, .06, .51, .26, .94, 2.65);
            } else if (mob instanceof Serene) {
                slab(out, c, s, side * .38, -.21, .14, .14, .18, .76);
            } else if (mob instanceof Body) {
                for (int i = 2; i <= 8; i++) slab(out, c, s, side * i, -2.6, .55, 1.1, 1, 10);
            }
        }
    }

    private static void slab(BodyShape.Parts out, double c, double s, double side, double forward, double width,
        double depth, double bottom, double top) {
        double x = c * side - s * forward, z = s * side + c * forward;
        double rx = Math.abs(c) * width + Math.abs(s) * depth, rz = Math.abs(s) * width + Math.abs(c) * depth;
        out.also(x - rx, bottom, z - rz, x + rx, top, z + rz);
    }

}
