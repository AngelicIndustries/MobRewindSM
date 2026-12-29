package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public abstract class Burrower extends HeavyMob implements GeoEntity {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    static final Behavior<Burrower> BRAIN = Behavior.builder(
        Nodes.parallel(
            "burrower",
            ModernGoals.<Burrower>targetSelector()
                .add(3, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .add(
                    5,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, true, e -> true))
                .build(),
            ModernGoals.<Burrower>goalSelector()
                .add(1, "pursue", m -> new MeleeAttackGoal<Burrower>(m, NAV, 1, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 0;
                    }

                    @Override
                    protected void checkAndPerformAttack(EntityLivingBase target, double distance) {
                        lookControl().setLookAt(target, 180, 180);
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(4, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .build(),
            ModernGoals.<Burrower>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public static final class Eater extends Burrower {

        public Eater(World world) {
            super(world);
            setSize(.9F, 1.4F);
            experienceValue = 5;
        }

        @Override
        protected boolean enabled() {
            return Config.eaters;
        }
    }

    public static final class Gorger extends Burrower {

        public Gorger(World world) {
            super(world);
            setSize(2, 2.8F);
            experienceValue = 20;
        }

        @Override
        protected boolean enabled() {
            return Config.gorgers;
        }
    }

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    private Burrower(World world) {
        super(world);
    }

    public boolean large() {
        return this instanceof Gorger;
    }

    public boolean buried() {
        return action() == Action.BURIED;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    public int getTotalArmorValue() {
        return large() ? 6 : 2;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(large() ? 100 : 20, .25, 0);
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.GENERIC_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.GENERIC_DEATH.id;
    }

    @Override
    public boolean canBeCollidedWith() {
        return super.canBeCollidedWith() && !buried();
    }

    @Override
    public boolean canBePushed() {
        return super.canBePushed() && !buried();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.fall || (buried() && !source.isExplosion() && source != DamageSource.outOfWorld))
            return false;
        return super.attackEntityFrom(source, amount);
    }

    static boolean inRange(World world, int y, boolean large) {
        int modern = WildMobs.modernHeight(world, y);
        return modern < 40 && modern > (large ? -20 : 0);
    }

    @Override
    protected boolean validSpawn(int x, int y, int z) {
        if (worldObj.getSavedLightValue(EnumSkyBlock.Block, x, y, z) != 0) return false;
        if (!inRange(worldObj, y, large())) return false;
        if (large() && (!TrawlerWorld.unlocked(worldObj) || !worldObj.getEntitiesWithinAABB(Gorger.class, box(30))
            .isEmpty())) return false;
        return WildMobs.cave(worldObj, x, y, z, true);
    }

    private void dust(int count) {
        if (worldObj instanceof WorldServer server)
            server.func_147487_a("explode", posX, posY + .1, posZ, count, .3, count == 3 ? .02 : .5, .3, .02);
    }

    @Override
    protected void combat(EntityLivingBase target) {
        if (ridingEntity instanceof EntityBoat || ridingEntity instanceof EntityMinecart) mountEntity(null);
        cycle = (cycle + 1) % 41;
        boolean close = near(target, large() ? 4 : 3);
        int t = elapsed();
        switch (action()) {
            case BURIED:
                if (close) {
                    begin(Action.EXIT);
                    sound(ModernSound.PLACE_TRAP, large() ? 1.5F : 1, 1);
                } else if (rand.nextFloat() < .3F) dust(3);
                break;
            case BITE:
                if (t == (large() ? 8 : 17)) {
                    sound(ModernSound.NETHER_WART_BREAK, 2, large() ? .35F : .75F);
                    sound(ModernSound.FANGS, large() ? 1.5F : 1, large() ? .35F : .75F);
                }
                if (t == (large() ? 22 : 20)) bite(aim(target));
                if (t >= (large() ? 30 : 29) || target == null) finish();
                break;
            case ACID:
                if (t >= 24 && t <= 36 && t % 4 == 0 && target != null) {
                    Vec3 direction = aim(target);
                    int count = 4 + rand.nextInt(3);
                    for (int i = 0; i < count; i++) AcidShot.fire(this, direction);
                    sound(ModernSound.SPIDER_STEP, 1.5F, .1F);
                }
                if (t >= 40 || target == null) finish();
                break;
            case DIG:
                if (close || (large() && near(target, 10))) begin(Action.IDLE);
                else if (t == 20) dust(10);
                else if (t >= 30) {
                    begin(Action.BURIED);
                    dust(10);
                    sound(ModernSound.PLACE_TRAP, large() ? 1.5F : 1, .7F);
                }
                break;
            case EXIT:
            case IDLE:
                if (!near(target, large() ? 10 : 3)) {
                    dust(10);
                    begin(Action.DIG);
                } else if (cycle == 40 && close) {
                    begin(large() && rand.nextFloat() >= .8F ? Action.ACID : Action.BITE);
                } else if (large() && cycle == 0 && !close && rand.nextFloat() < .4F) begin(Action.ACID);
                else if (action() == Action.EXIT && t >= 20) begin(Action.IDLE);
                break;
            default:
                finish();
        }
        if (!buried()) addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 10, 10, true));
    }

    private void finish() {
        cycle = 0;
        begin(Action.IDLE);
    }

    private void bite(Vec3 look) {
        double[] range = large() ? new double[] { 1, 2, 3, 4 } : new double[] { .5, 1.5 };
        for (EntityLivingBase victim : victims(look, 1, large() ? 2 : 1, range)) {
            if (large() && victim instanceof Eater) continue;
            victim.attackEntityFrom(DamageSource.causeMobDamage(this), large() ? 20 : 6);
        }
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        Burrowers.drop(this, rand);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle"),
            dig = RawAnimation.begin()
                .thenPlayAndHold("burrowing"),
            emerge = RawAnimation.begin()
                .thenPlay("exiting"),
            attack = RawAnimation.begin()
                .thenPlay("attack"),
            acid = RawAnimation.begin()
                .thenPlay("acid_spit");
        controllers.add(new AnimationController<Burrower>("body", 0, test -> test.setAndContinue(switch (action()) {
            case DIG, BURIED -> dig;
            case EXIT -> emerge;
            case BITE -> attack;
            case ACID -> acid;
            default -> idle;
        })));
    }
}
