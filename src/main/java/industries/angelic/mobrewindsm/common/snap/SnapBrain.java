package industries.angelic.mobrewindsm.common.snap;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.core.motion.Look;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.core.node.Status;
import industries.angelic.behavioral.core.node.Task;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.Walker;
import industries.angelic.behavioral.entity.nav.NavProfile;

public final class SnapBrain<E extends EntityCreature & SnapBody> extends Task<E> {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    // The attack clip lasts three seconds. A trap can bite again without restarting it.
    private int biteDelay, clipDelay;

    private SnapBrain(String path) {
        super(path);
    }

    public static Behavior<Snap> wild() {
        return behavior(
            ModernGoals.<Snap>targetSelector()
                .add(2, "player", p -> new TargetGoals.NearestAttackable<>(p, NAV, EntityPlayer.class, false))
                .add(3, "villager", p -> new TargetGoals.NearestAttackable<>(p, NAV, EntityVillager.class, false))
                .add(
                    4,
                    "rabbit",
                    p -> new TargetGoals.NearestAttackable<>(
                        p,
                        NAV,
                        EntityLiving.class,
                        10,
                        false,
                        e -> species(e, "EntityRabbit")))
                .add(
                    5,
                    "camel",
                    p -> new TargetGoals.NearestAttackable<>(
                        p,
                        NAV,
                        EntityLiving.class,
                        10,
                        false,
                        e -> species(e, "EntityCamel"))));
    }

    // Rabbit and camel backports live in optional mods on 1.7.10.
    private static boolean species(EntityLiving mob, String name) {
        for (Class<?> type = mob.getClass(); type != EntityLiving.class; type = type.getSuperclass()) {
            if (type.getSimpleName()
                .equals(name)) return true;
        }
        return false;
    }

    public static Behavior<SnapTrap> trap() {
        return behavior(
            ModernGoals.<SnapTrap>targetSelector()
                .add(2, "mob", p -> new TargetGoals.NearestAttackable<>(p, NAV, EntityLiving.class, false))
                .add(3, "monster", p -> new TargetGoals.NearestAttackable<>(p, NAV, EntityMob.class, false)));
    }

    private static <T extends EntityCreature & SnapBody> Behavior<T> behavior(ModernGoals.Builder<T> targets) {
        return Behavior.builder(Nodes.parallel("snap", targets.build(), Nodes.<T>action("bite", SnapBrain<T>::new)))
            .walk(WalkProfile.NATURAL)
            .fullDetail()
            .build();
    }

    @Override
    protected Status onTick(Agent<E> agent) {
        E mob = agent.host();
        if (biteDelay > 0) biteDelay--;
        if (clipDelay > 0) clipDelay--;
        EntityLivingBase target = mob.getAttackTarget();
        if (!mob.isEntityAlive() || !mob.ready() || target == null || !target.isEntityAlive()) return Status.RUNNING;
        request(agent, Walker.LOOK, Look.at(target.posX, target.posY + target.getEyeHeight(), target.posZ));
        if (biteDelay == 0 && mob.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ) <= 1.44) {
            biteDelay = 20;
            mob.swingItem();
            if (clipDelay == 0) {
                mob.triggerAnim("attacking", "attack");
                clipDelay = 60;
            }
            mob.attackEntityAsMob(target);
        }
        return Status.RUNNING;
    }
}
