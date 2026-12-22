package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityAnimal;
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

final class HeavyBrain {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    private HeavyBrain() {}

    static Behavior<HeavyMob> create(boolean wretch) {
        var targets = ModernGoals.<HeavyMob>targetSelector()
            .add(1, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
            .add(
                2,
                "player",
                m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true));
        if (wretch) targets.add(
            3,
            "prey",
            m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityAnimal.class, 10, false, false, e -> true));
        else targets.add(
            3,
            "husk",
            m -> new TargetGoals.NearestAttackable<>(
                m,
                NAV,
                EntityZombie.class,
                10,
                false,
                false,
                e -> String.valueOf(EntityList.getEntityString(e))
                    .toLowerCase(java.util.Locale.ROOT)
                    .endsWith("husk")));
        return Behavior.builder(
            Nodes.parallel(
                wretch ? "wretch" : "wrought",
                targets.build(),
                ModernGoals.<HeavyMob>goalSelector()
                    .add(1, "pursue", m -> new MeleeAttackGoal<HeavyMob>(m, NAV, 1.2, false) {

                        @Override
                        protected double getAttackReachSqr(EntityLivingBase target) {
                            return 0;
                        }

                        @Override
                        protected void checkAndPerformAttack(EntityLivingBase target, double distance) {
                            if (mob.action() != HeavyMob.Action.STRIKE || mob.elapsed() < 25)
                                lookControl().setLookAt(target, 180, 180);
                        }
                    })
                    .add(3, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                    .add(5, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                    .add(6, "float", m -> new FloatGoal<>(m, NAV))
                    .build(),
                ModernGoals.<HeavyMob>controls()))
            .walk(WalkProfile.NATURAL)
            .fullDetail()
            .build();
    }
}
