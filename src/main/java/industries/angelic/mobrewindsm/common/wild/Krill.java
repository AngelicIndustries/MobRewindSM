package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.AvoidEntityGoal;
import industries.angelic.behavioral.compat.modern.goal.FollowBoatGoal;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.Angles;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.Motor;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Krill extends EntityMob implements GeoEntity {

    private static final NavProfile NAV = NavProfile.of(Free.swimmer());
    static final Behavior<Krill> BRAIN = Behavior.builder(
        Nodes.parallel(
            "krill",
            ModernGoals.<Krill>targetSelector()
                .add(5, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .add(
                    7,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .build(),
            ModernGoals.<Krill>goalSelector()
                .add(1, "avoid", m -> new AvoidEntityGoal<>(m, NAV, EntityLivingBase.class, 10, 1, 1.4, Krill::dolphin))
                .add(2, "bite", m -> new MeleeAttackGoal<Krill>(m, NAV, 1.3, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return mob.width * mob.width + target.width;
                    }
                })
                .add(3, "boat", m -> new FollowBoatGoal<>(m, NAV))
                .add(6, "swim", m -> new RandomSwimmingGoal<>(m, NAV, 1, 40))
                .build(),
            ModernGoals.<Krill>controls()))
        .motor((mob, behavior) -> mob.new Swim())
        .build();

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    public Krill(World world) {
        super(world);
        setSize(.4F, .4F);
        experienceValue = 1;
    }

    static boolean dolphin(EntityLivingBase entity) {
        String name = EntityList.getEntityString(entity);
        if (name == null) return false;
        String path = name.substring(Math.max(name.lastIndexOf('.'), name.lastIndexOf(':')) + 1);
        return path.equalsIgnoreCase("dolphin");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.3);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(5);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(24);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    public int getTotalArmorValue() {
        return 2;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.drown && super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.waterCreature : super.isCreatureType(type, false);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 6;
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return Config.krill && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        return Config.krill && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && worldObj.getBlock(x, y, z)
                .getMaterial() == Material.water
            && worldObj.getBlock(x, y + 1, z)
                .getMaterial() == Material.water
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty();
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !Config.krill) {
            setDead();
            return;
        }
        super.onUpdate();
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.SILVERFISH_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.SILVERFISH_DEATH.id;
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        dropItem(Oceans.RAW, 1);
    }

    private final class Swim implements Motor {

        private float pitch;

        @Override
        public void rest() {
            setAIMoveSpeed(0);
            moveForward = moveStrafing = 0;
        }

        @Override
        public void commit(Move move) {
            rest();
            if (isInWater()) motionY += .005;
            if (move == null || !move.isTowardPoint() || move.isArriving() || move.speed() <= 0) return;
            double dx = move.x() - posX, dy = move.y() - posY, dz = move.z() - posZ;
            rotationYawHead = renderYawOffset = rotationYaw = Angles
                .approach(rotationYaw, Angles.yawToward(dx, dz), 10);
            float speed = (float) (move.speed()
                * getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
            if (!isInWater()) {
                setAIMoveSpeed(speed * .05F);
                return;
            }
            float aim = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
            pitch = Angles.approach(pitch, MathHelper.clamp_float(aim, -85, 85), 5);
            rotationPitch = pitch;
            moveForward = speed * (float) Math.cos(Math.toRadians(pitch));
            motionY += speed * dy * .03;
        }
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!isInWater()) {
            super.moveEntityWithHeading(strafe, forward);
            return;
        }
        // Swim speed 0.3 * 5, with the horizontal drag of Dolphin's Grace.
        moveFlying(strafe, forward, .03F);
        moveEntity(motionX, motionY, motionZ);
        motionX *= .96;
        motionZ *= .96;
        motionY = motionY * .8 - .005;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle");
        controllers.add(new AnimationController<Krill>("body", 3, state -> state.setAndContinue(idle)));
    }
}
