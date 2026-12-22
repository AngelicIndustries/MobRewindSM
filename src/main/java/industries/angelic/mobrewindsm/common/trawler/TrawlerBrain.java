package industries.angelic.mobrewindsm.common.trawler;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;

public final class TrawlerBrain {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    private TrawlerBrain() {}

    public static final Behavior<Trawler> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "trawler",
            ModernGoals.<Trawler>targetSelector()
                .add(3, "hurt", p -> new TargetGoals.HurtBy<>(p, NAV, false))
                .add(4, "player", p -> new TargetGoals.NearestAttackable<>(p, NAV, EntityPlayer.class, false))
                .add(
                    5,
                    "camel",
                    p -> new TargetGoals.NearestAttackable<>(
                        p,
                        NAV,
                        EntityLiving.class,
                        10,
                        false,
                        e -> e.getClass()
                            .getSimpleName()
                            .equals("EntityCamel")))
                .build(),
            ModernGoals.<Trawler>goalSelector()
                .add(1, "pursue", p -> new MeleeAttackGoal<Trawler>(p, NAV, 1.1, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 0;
                    }
                })
                .add(2, "roam", p -> new RandomStrollGoal<>(p, NAV, 1))
                .build(),
            ModernGoals.<Trawler>controls(Trawler::stopped)))
        .walk(WalkProfile.NATURAL.withTurnRate(20))
        .fullDetail()
        .build();
}
