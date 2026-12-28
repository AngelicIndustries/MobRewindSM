package industries.angelic.mobrewindsm.common.flore;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.core.motion.Look;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.core.node.Status;
import industries.angelic.behavioral.core.node.Task;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.entity.Walker;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.SpawnRules;

public final class Flores {

    private static final NavProfile GROUND = NavProfile.MODERN_WALKER, AIR = NavProfile.of(Free.flyer());

    private Flores() {}

    public static void register() {
        EntityRegistry.registerModEntity(Carniflore.class, "carniflore", 7, MobRewindSM.instance, 64, 3, true);
        EntityRegistry.registerModEntity(Zombiflore.class, "zombiflore", 8, MobRewindSM.instance, 64, 3, true);
        EntityRegistry.registerModEntity(FloreHead.class, "flore_head", 9, MobRewindSM.instance, 64, 2, true);
        EntityRegistry
            .registerModEntity(FloreSpit.class, "flore_head_poison_shoot", 10, MobRewindSM.instance, 64, 1, true);
        Replacements.own("mobrewindsm.carniflore", Carniflore.class, host(false));
        Replacements.own("mobrewindsm.zombiflore", Zombiflore.class, host(true));
        Replacements.own(
            "mobrewindsm.flore_head",
            FloreHead.class,
            Behavior.builder(
                Nodes.parallel(
                    "flore_head",
                    ModernGoals.<FloreHead>targetSelector()
                        .add(4, "hurt", p -> new TargetGoals.HurtBy<>(p, AIR, true, FloreHost.class, FloreHead.class))
                        .add(6, "player", p -> new TargetGoals.NearestAttackable<>(p, AIR, EntityPlayer.class, true))
                        .build(),
                    Nodes.<FloreHead>action("fly", Flight::new)))
                .motor(FlightMotor.of(FlightMotor.Profile.hovering(.9F, 10)))
                // Part of its host, and its brain times its attacks.
                .fullDetail()
                .build());
        egg(
            "carniflore",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "carniflore",
                -11111375,
                -3659222,
                Carniflore::new,
                () -> Config.spawnEggs && Config.carniflores));
        egg(
            "zombiflore",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "zombiflore",
                -11967692,
                -9552290,
                Zombiflore::new,
                () -> Config.spawnEggs && Config.zombiflores));
    }

    public static void spawns() {
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            if (Config.carniflores && FloreHost.habitat(biome, false))
                SpawnRules.addSpawn(Carniflore.class, 60, 1, 1, EnumCreatureType.monster, biome);
            if (Config.zombiflores && FloreHost.habitat(biome, true))
                SpawnRules.addSpawn(Zombiflore.class, 20, 1, 2, EnumCreatureType.monster, biome);
        }
    }

    private static void egg(String name, ItemMobSpawnEgg egg) {
        GameRegistry.registerItem(egg, name + "_spawn_egg");
        egg.registerDispenserBehavior();
    }

    private static <E extends FloreHost> Behavior<E> host(boolean walking) {
        ModernGoals.Builder<E> goals = ModernGoals.<E>goalSelector()
            .add(1, "bite", p -> new MeleeAttackGoal<E>(p, GROUND, walking ? 1.2 : 0, false) {

                @Override
                protected double getAttackReachSqr(EntityLivingBase target) {
                    return walking ? 1.96 : 3.61;
                }
            });
        if (walking) goals.add(2, "roam", p -> new RandomStrollGoal<>(p, GROUND, .8));
        return Behavior.builder(
            Nodes.parallel(
                "flore",
                ModernGoals.<E>targetSelector()
                    .add(3, "hurt", p -> new TargetGoals.HurtBy<>(p, GROUND, false, FloreHost.class, FloreHead.class))
                    .add(5, "player", p -> new TargetGoals.NearestAttackable<>(p, GROUND, EntityPlayer.class, false))
                    .build(),
                goals.build(),
                ModernGoals.<E>controls()))
            .walk(WalkProfile.NATURAL)
            .build();
    }

    private static final class Flight extends Task<FloreHead> {

        Flight(String path) {
            super(path);
        }

        @Override
        protected Status onTick(Agent<FloreHead> agent) {
            FloreHead head = agent.host();
            EntityLivingBase target = head.getAttackTarget();
            if (target != null)
                request(agent, Walker.LOOK, Look.at(target.posX, target.posY + target.getEyeHeight(), target.posZ));
            Move move = head.fly(target);
            if (move != null) request(agent, Walker.MOVE, move);
            return Status.RUNNING;
        }
    }
}
