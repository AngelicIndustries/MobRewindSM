package industries.angelic.mobrewindsm.common;

import java.util.EnumSet;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;

public final class SlitherBrain {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    private SlitherBrain() {}

    public static Behavior<Slither> create(boolean matriarch) {
        ModernGoals.Builder<Slither> goals = ModernGoals.<Slither>goalSelector()
            .add(1, "bite", p -> new MeleeAttackGoal<Slither>(p, NAV, matriarch ? 1.1 : 1.3, !matriarch) {

                @Override
                protected double getAttackReachSqr(EntityLivingBase target) {
                    return matriarch ? 4.84 : 1.44;
                }
            });
        if (!matriarch) goals.add(2, "follow", Follow::new);
        goals.add(4, "swim", p -> new RandomSwimmingGoal<>(p, NAV, matriarch ? 1.3 : 1, 40))
            .add(5, "wander", p -> new RandomStrollGoal<>(p, NAV, 1))
            .add(7, "float", p -> new FloatGoal<>(p, NAV))
            .add(8, "look", p -> new LookGoals.RandomLookAround<>(p, NAV));
        return Behavior.builder(
            Nodes.parallel(
                "slither",
                ModernGoals.<Slither>targetSelector()
                    .add(
                        1,
                        "player",
                        p -> new TargetGoals.NearestAttackable<>(
                            p,
                            NAV,
                            EntityPlayer.class,
                            10,
                            matriarch,
                            matriarch,
                            t -> true))
                    .add(2, "retaliate", p -> new TargetGoals.HurtBy<>(p, NAV, false))
                    .build(),
                goals.build(),
                ModernGoals.<Slither>controls(Slither::summoning)))
            .walk(WalkProfile.NATURAL)
            .fullDetail()
            .build();
    }

    // The follow goal notices other species within six blocks but only starts walking beyond thirty.
    private static final class Follow extends ModernGoal<Slither> {

        private EntityLiving other;
        private int nextPath;

        Follow(String path) {
            super(path, NAV);
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            for (Object candidate : mob.worldObj
                .getEntitiesWithinAABB(EntityLiving.class, mob.boundingBox.expand(6, 6, 6))) {
                EntityLiving living = (EntityLiving) candidate;
                if (living.getClass() != mob.getClass() && !living.isInvisible()) {
                    other = living;
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return other != null && !navigation().isDone() && mob.getDistanceSqToEntity(other) > 900;
        }

        @Override
        public void tick() {
            if (mob.getLeashed()) return;
            lookControl().setLookAt(other, 10, mob.getVerticalFaceSpeed());
            if (--nextPath > 0) return;
            nextPath = 10;
            if (mob.getDistanceSqToEntity(other) > 900) navigation().moveTo(other, 1);
            else navigation().stop();
        }

        @Override
        public void stop() {
            nextPath = 0;
            other = null;
            navigation().stop();
        }
    }
}
