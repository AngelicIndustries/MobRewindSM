package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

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
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public abstract class IceMob extends HeavyMob {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    static final Behavior<IceMob> BRAIN = Behavior.builder(
        Nodes.parallel(
            "ice",
            ModernGoals.<IceMob>targetSelector()
                .add(3, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .add(
                    4,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .build(),
            ModernGoals.<IceMob>goalSelector()
                .add(1, "attack", m -> new MeleeAttackGoal<IceMob>(m, NAV, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return mob instanceof Freeze ? 5.76 : 0;
                    }

                    @Override
                    protected void checkAndPerformAttack(EntityLivingBase target, double distance) {
                        super.checkAndPerformAttack(target, distance);
                        lookControl().setLookAt(target, 180, 180);
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(5, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(6, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<IceMob>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    private IceMob(World world) {
        super(world);
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.GLASS_PLACE.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.GLASS_BREAK.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        sound(ModernSound.GLASS_STEP, .15F, 1);
    }

    @Override
    protected boolean validSpawn(int x, int y, int z) {
        return eligible(worldObj, x, y, z, this instanceof Freeze);
    }

    static boolean eligible(World world, int x, int y, int z, boolean freeze) {
        if (!world.canBlockSeeTheSky(x, y, z)) return false;
        BiomeGenBase biome = Habitats.at(world, x, y, z);
        String key = WildMobs.biome(world, x, y, z);
        return spikes(biome, key) || freeze && peaks(biome, key) && TrawlerWorld.unlocked(world);
    }

    static boolean spikes(BiomeGenBase biome, String key) {
        String name = name(biome);
        return biome.biomeID == 140 || name.equals("ice_spikes")
            || name.equals("ice_plains_spikes")
            || name.equals("frosty_fingers")
            || key.endsWith("frosty_fingers")
            || key.endsWith("ice_spikes");
    }

    static boolean peaks(BiomeGenBase biome, String key) {
        String name = name(biome);
        return name.equals("frozen_peaks") || name.equals("snowy_slopes")
            || key.endsWith("frozen_peaks")
            || key.endsWith("snowy_slopes");
    }

    private static String name(BiomeGenBase biome) {
        return biome.biomeName == null ? ""
            : biome.biomeName.toLowerCase(java.util.Locale.ROOT)
                .replace(" ", "_");
    }

    public static final class Frost extends IceMob {

        public Frost(World world) {
            super(world);
            setSize(.4F, 1.1F);
            experienceValue = 2;
        }

        @Override
        protected boolean enabled() {
            return Config.frosts;
        }

        @Override
        protected double range() {
            return 34;
        }

        @Override
        protected void stats(double multiplier, double speed) {
            attributes(10, .25, 3);
            getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0);
        }

        @Override
        public boolean attackEntityFrom(DamageSource source, float amount) {
            return source != DamageSource.fall && source != DamageSource.drown
                && super.attackEntityFrom(source, amount);
        }

        @Override
        protected void combat(EntityLivingBase target) {
            if (target == null) {
                if (action() != Action.IDLE) begin(Action.IDLE);
                return;
            }
            Vec3 dir = aim(target);
            for (EntityLivingBase victim : victims(dir, 0, 1, 0)) {
                victim.attackEntityFrom(DamageSource.causeMobDamage(this), 2);
                if (rand.nextFloat() < .25F) Cold.chill(victim, 50, 400);
            }
            if (near(target, 3) && cycle == 0) {
                begin(Action.LEVITATE);
                cycle = 60;
            }
            if (cycle > 0) cycle--;
            if (action() == Action.LEVITATE) {
                fallDistance = 0;
                motionX = dir.xCoord * .15;
                motionY = dir.yCoord * .05;
                motionZ = dir.zCoord * .15;
                if (rand.nextFloat() < .35F && worldObj instanceof WorldServer server)
                    server.func_147487_a("explode", posX, posY, posZ, 1, .1, .3, .1, .08);
            }
        }

        @Override
        protected void dropFewItems(boolean player, int looting) {
            if (DeferredContent.TOTEMS && rand.nextBoolean()) dropItem(Cold.CRYSTAL, 1);
        }
    }

    public static final class Freeze extends IceMob {

        public Freeze(World world) {
            super(world);
            setSize(.5F, 3);
            experienceValue = 6;
        }

        @Override
        protected boolean enabled() {
            return Config.freezes;
        }

        @Override
        protected void stats(double multiplier, double speed) {
            attributes(40, .21, 4);
            getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0);
        }

        @Override
        public int getTotalArmorValue() {
            return 2;
        }

        @Override
        protected String getLivingSound() {
            return ModernSound.AMETHYST.id;
        }

        @Override
        public boolean attackEntityFrom(DamageSource source, float amount) {
            return source != DamageSource.cactus && super.attackEntityFrom(source, amount);
        }

        @Override
        public boolean attackEntityAsMob(net.minecraft.entity.Entity target) {
            return target.attackEntityFrom(DamageSource.causeMobDamage(this), 4);
        }

        @Override
        protected void combat(EntityLivingBase target) {
            if (action() == Action.IDLE) {
                cycle = (cycle + 1) % 81;
                if (target != null && cycle == 80) {
                    cycle = 0;
                    begin(near(target, 5) ? Action.LUNGE : Action.SHOOT);
                }
                return;
            }
            int age = elapsed();
            addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 1, true));
            Vec3 dir = aim(target);
            if (action() == Action.LUNGE) {
                if (age == 44) {
                    addVelocity(dir.xCoord * 3, (dir.yCoord + .4) * .4, dir.zCoord * 3);
                    sound(ModernSound.WEB_PULL, 2, 1.5F);
                }
                if (age >= 44 && age < 60) {
                    for (EntityLivingBase e : victims(dir, 1, 1, 0, 1, 2)) {
                        e.addVelocity(dir.xCoord * .05, dir.yCoord * .05, dir.zCoord * .05);
                        if (e.hurtTime == 0) sound(ModernSound.GLASS_BREAK, 1, .5F);
                        if (!hit(e, 10, 4, 0)) e.addPotionEffect(new PotionEffect(Config.frostbitePotionId, 300));
                    }
                }
                if (age >= 66) begin(Action.IDLE);
            } else if (action() == Action.SHOOT && target != null) {
                if (worldObj instanceof WorldServer server)
                    server.func_147487_a("explode", posX, posY + 2.4, posZ, 1, .5, .5, .5, .06);
                if (age == 46) {
                    worldObj.spawnEntityInWorld(new FreezingShot(this, dir));
                    sound(ModernSound.AMETHYST_BUD, 1, 1.6F);
                }
                if (age >= 62) begin(Action.IDLE);
            } else begin(Action.IDLE);
        }

        @Override
        public void onDeath(DamageSource source) {
            super.onDeath(source);
            if (worldObj.isRemote || !Config.frosts) return;
            for (int i = -1; i <= 1; i += 2) {
                Frost frost = new Frost(worldObj);
                frost.setLocationAndAngles(posX + i * .3, posY, posZ, rand.nextFloat() * 360, 0);
                worldObj.spawnEntityInWorld(frost);
            }
        }

        @Override
        protected void dropFewItems(boolean player, int looting) {
            if (!DeferredContent.TOTEMS) return;
            int count = rand.nextInt(3);
            if (count > 0) dropItem(Cold.ESSENCE, count);
        }
    }
}
