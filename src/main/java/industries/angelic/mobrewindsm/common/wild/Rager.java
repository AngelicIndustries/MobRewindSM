package industries.angelic.mobrewindsm.common.wild;

import java.util.EnumSet;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.AvoidEntityGoal;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Rager extends Raider implements GeoEntity {

    private static final int STATE = 21;
    private int rage;
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    static final Behavior<Rager> BRAIN = Behavior.builder(
        Nodes.parallel(
            "rager",
            ModernGoals.<Rager>targetSelector()
                .add(
                    4,
                    "villager",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityVillager.class, 10, false, false, e -> true))
                .add(
                    5,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, true, true, e -> true))
                .add(7, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, true))
                .build(),
            ModernGoals.<Rager>goalSelector()
                .add(1, "panic", m -> new AvoidEntityGoal<>(m, NAV, EntityIronGolem.class, 7, 1.2, 1.2))
                .add(2, "hit", m -> new MeleeAttackGoal<Rager>(m, NAV, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 4;
                    }
                })
                .add(3, "follow", Follow::new)
                .add(6, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(8, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(9, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Rager>controls()))
        .walk(WalkProfile.NATURAL)
        .fullDetail()
        .build();

    private static final class Follow extends ModernGoal<Rager> {

        private EntityLiving other;

        private Follow(String path) {
            super(path, NAV);
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            for (Object object : mob.worldObj
                .getEntitiesWithinAABB(EntityLiving.class, mob.boundingBox.expand(6, 6, 6))) {
                EntityLiving candidate = (EntityLiving) object;
                if (candidate instanceof Rager || candidate.isInvisible() || !candidate.isEntityAlive()) continue;
                other = candidate;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return other != null && other.isEntityAlive()
                && !navigation().isDone()
                && mob.getDistanceSqToEntity(other) > 144;
        }

        @Override
        public void tick() {
            if (other == null || mob.getLeashed()) return;
            lookControl().setLookAt(other, 10, mob.getVerticalFaceSpeed());
            if (mob.getDistanceSqToEntity(other) > 144) navigation().moveTo(other, 1);
            else {
                navigation().stop();
                if (mob.getDistanceSqToEntity(other) <= 12)
                    navigation().moveTo(2 * mob.posX - other.posX, mob.posY, 2 * mob.posZ - other.posZ, 1);
            }
        }

        @Override
        public void stop() {
            other = null;
            navigation().stop();
        }
    }

    public Rager(World world) {
        super(world);
        setSize(.4F, 1.5F);
        stepHeight = 1;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(STATE, (byte) 0);
    }

    @Override
    protected boolean enabled() {
        return Config.ragers;
    }

    @Override
    protected double range() {
        return 64;
    }

    @Override
    protected void stats(double factor, double speed) {
        attributes(15, .32, 2);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.PILLAGER.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.PILLAGER_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.PILLAGER_DEATH.id;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (target instanceof EntityVillager) rage = 120;
        if (!worldObj.isRemote) triggerAnim("melee", "attack");
        return super.attackEntityAsMob(target);
    }

    public boolean enraged() {
        return (dataWatcher.getWatchableObjectByte(STATE) & 1) != 0;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!(worldObj instanceof WorldServer world) || !isEntityAlive()) return;
        if (rage > 0 && --rage > 0) {
            addPotionEffect(new PotionEffect(Potion.damageBoost.id, 40, 0, false));
            addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 0, false));
            if (rand.nextFloat() < .08F) world.func_147487_a("angryVillager", posX, posY, posZ, 1, .2, 1, .2, .1);
            if (rand.nextFloat() < .02F) playSound(ModernSound.RAVAGER_AMBIENT.id, 1.2F, 2);
        }
        boolean scared = !world
            .getEntitiesWithinAABB(
                EntityIronGolem.class,
                AxisAlignedBB.getBoundingBox(posX - 4, posY - 4, posZ - 4, posX + 4, posY + 4, posZ + 4))
            .isEmpty();
        if (scared && rand.nextFloat() < .04F) playSound(ModernSound.VILLAGER_NO.id, 1.1F, 1.7F);
        dataWatcher.updateObject(
            STATE,
            (byte) ((rage > 1 ? 1 : 0) | (scared && (motionX > 0 || motionZ > 0) ? 2 : 0)
                | (getAttackTarget() != null ? 4 : 0)));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("RagerRageTimer", rage);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        rage = tag.getInteger("RagerRageTimer");
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle"),
            walk = RawAnimation.begin()
                .thenLoop("walk"),
            run = RawAnimation.begin()
                .thenLoop("run"),
            panic = RawAnimation.begin()
                .thenLoop("panic_run");
        controllers.add(new AnimationController<Rager>("movement", 4, state -> {
            int flags = dataWatcher.getWatchableObjectByte(STATE);
            return state.setAndContinue(
                (flags & 2) != 0 || isSprinting() ? panic : !state.isMoving() ? idle : (flags & 4) != 0 ? run : walk);
        }));
        controllers.add(
            new AnimationController<Rager>("melee", 4, state -> PlayState.STOP).triggerableAnim(
                "attack",
                RawAnimation.begin()
                    .thenPlay("attack")));
    }
}
