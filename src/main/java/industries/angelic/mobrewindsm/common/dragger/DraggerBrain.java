package industries.angelic.mobrewindsm.common.dragger;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;

public final class DraggerBrain {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    private DraggerBrain() {}

    public static final Behavior<Dragger> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "dragger",
            ModernGoals.<Dragger>targetSelector()
                .add(
                    2,
                    "player",
                    p -> new TargetGoals.NearestAttackable<>(p, NAV, EntityPlayer.class, 10, true, true, e -> true))
                .add(4, "hurt", p -> new TargetGoals.HurtBy<>(p, NAV, false))
                .build(),
            ModernGoals.<Dragger>goalSelector()
                .add(1, "bite", p -> new MeleeAttackGoal<Dragger>(p, NAV, 1.1, false) {

                    @Override
                    protected void checkAndPerformAttack(EntityLivingBase target, double distance) {
                        super.checkAndPerformAttack(target, distance);
                        if (mob.getDataWatcher()
                            .getWatchableObjectInt(21) == target.getEntityId())
                            lookControl().setLookAt(target, 180, 180);
                    }

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 4.84;
                    }
                })
                .add(3, "roam", p -> new RandomStrollGoal<>(p, NAV, .9))
                .add(5, "look", p -> new LookGoals.RandomLookAround<>(p, NAV))
                .add(6, "float", p -> new FloatGoal<>(p, NAV))
                .build(),
            ModernGoals.<Dragger>controls()))
        .walk(WalkProfile.NATURAL)
        .fullDetail()
        .build();
}
