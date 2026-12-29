package industries.angelic.mobrewindsm.common.endorah;

import java.util.EnumSet;
import java.util.function.Function;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.WingSpace;
import industries.angelic.mobrewindsm.common.wild.WildMobs;

public abstract class Endorah extends LightEntities.Monster implements GeoEntity {

    static final NavProfile AIR = NavProfile.of(Free.flyer());
    private static final int ACTION = 20, BODY_ID = 21;
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private Combat.Action current = Combat.Action.IDLE;
    int timer, elapsed;
    Body body;

    public static void register() {
        register(64, "body", Body.class, .15F);
        register(65, "head_main", Main.class, 0);
        register(66, "head_melee", Melee.class, 0);
        register(67, "head_ranged", Ranged.class, 0);
        register(68, "head_main_flying", FlyingMain.class, .35F);
        register(69, "head_melee_flying", FlyingMelee.class, .3F);
        register(70, "head_ranged_flying", FlyingRanged.class, .2F);
        register(71, "energy_jaws", Jaws.class, .3F);
        register(72, "energy_jaws_big", BigJaws.class, .3F);
        egg("body", Body::new, -14543055, -4379276);
        egg("head_main", Main::new, -14673633, -12310981);
        egg("head_melee", Melee::new, -14673633, -12576230);
        egg("head_ranged", Ranged::new, -14673633, -12576230);
        EnderProjectile.register();
        Pulse.register();
        DragonHead.register();
    }

    private static void egg(String key, Function<World, ? extends Endorah> factory, int primary, int secondary) {
        String name = "endorah_" + key;
        WildMobs.egg(
            name,
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                name,
                primary,
                secondary,
                factory,
                () -> Config.spawnEggs && Config.endorah));
    }

    private static void register(int id, String key, Class<? extends Endorah> type, float speed) {
        String name = "endorah_" + key;
        EntityRegistry.registerModEntity(type, name, id, MobRewindSM.instance, 160, 1, true);
        boolean attached = speed == 0, hunt = attached || type == Body.class;
        Behavior<Endorah> brain = Behavior.builder(
            Nodes.parallel(
                name,
                ModernGoals.<Endorah>targetSelector()
                    .add(
                        2,
                        "player",
                        m -> new TargetGoals.NearestAttackable<>(
                            m,
                            AIR,
                            EntityPlayer.class,
                            10,
                            false,
                            false,
                            e -> true))
                    .add(
                        3,
                        "prey",
                        m -> new TargetGoals.NearestAttackable<>(
                            m,
                            AIR,
                            EntityLivingBase.class,
                            10,
                            false,
                            false,
                            e -> hunt && !(e instanceof Endorah)))
                    .add(4, "hurt", m -> new TargetGoals.HurtBy<>(m, AIR, false))
                    .build(),
                ModernGoals.<Endorah>goalSelector()
                    .add(1, "pursue", Pursue::new)
                    .add(5, "roam", m -> new RandomStrollGoal<Endorah>(m, AIR, 1, 20) {

                        @Override
                        public boolean canUse() {
                            return !hunt && super.canUse();
                        }

                        @Override
                        protected Vec3 getPosition() {
                            return Vec3
                                .createVectorHelper(mob.posX + offset(), mob.posY + offset(), mob.posZ + offset());
                        }

                        private double offset() {
                            return (mob.rand.nextFloat() * 2 - 1) * 16;
                        }
                    })
                    .add(6, "look", m -> new LookGoals.RandomLookAround<>(m, AIR))
                    .build(),
                ModernGoals.<Endorah>controls()))
            .motor(
                FlightMotor.of(
                    FlightMotor.Profile.hovering(speed, 10)
                        .withTurnRate(hunt ? 180 : 10)))
            .fullDetail()
            .build();
        Replacements.own("mobrewindsm." + name, type, brain);
    }

    private static final class Pursue extends ModernGoal<Endorah> {

        Pursue(String path) {
            super(path, AIR);
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            EntityLivingBase target = mob.getAttackTarget();
            return target != null && target.isEntityAlive() && !(target instanceof Endorah);
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            EntityLivingBase target = mob.getAttackTarget();
            if (target == null) return;
            lookControl().setLookAt(target.posX, target.posY + mob.aimHeight(), target.posZ, 180, 180);
            if (Combat.steer(mob, moveControl()) || mob.ticksExisted % 5 != 0) return;
            for (Endorah other : mob.worldObj
                .getEntitiesWithinAABB(Endorah.class, mob.boundingBox.expand(10, 10, 10))) {
                if (other == mob || !other.free()
                    || other.getClass() == mob.getClass()
                    || mob.getDistanceSqToEntity(other) > 100) continue;
                Vec3 away = Vec3.createVectorHelper(mob.posX - other.posX, mob.posY - other.posY, mob.posZ - other.posZ)
                    .normalize();
                navigation()
                    .moveTo(mob.posX + away.xCoord * 10, mob.posY + away.yCoord * 10, mob.posZ + away.zCoord * 10, 1.2);
                return;
            }
            navigation().moveTo(target, 1.2);
        }

        @Override
        public void stop() {
            navigation().stop();
        }
    }

    protected Endorah(World world, float width, float height) {
        super(world);
        setSize(width, height);
        stepHeight = this instanceof Body ? 5 : this instanceof FlyingMelee ? 1 : .6F;
        isImmuneToFire = true;
        experienceValue = 0;
        if (!(this instanceof Jaws)) func_110163_bv();
        ignoreFrustumCheck = true;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(ACTION, "idle");
        if (attached()) dataWatcher.addObject(BODY_ID, -1);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean getCanSpawnHere() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean isOnSameTeam(EntityLivingBase other) {
        return other instanceof Endorah || super.isOnSameTeam(other);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return false;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        boolean body = this instanceof Body, jaws = this instanceof Jaws;
        double hp = body ? 1000
            : this instanceof Main ? 500
                : this instanceof FlyingMain ? 400 : this instanceof BigJaws ? 20 : jaws ? 10 : 150;
        double speed = body ? .15
            : this instanceof FlyingMain ? .35 : this instanceof FlyingRanged ? .2 : attached() ? 0 : .3;
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(hp);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(speed);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(
            body ? 10
                : jaws ? 16 : this instanceof Melee || this instanceof Ranged || this instanceof FlyingMelee ? 0 : 3);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(jaws || this instanceof Melee ? 64 : 128);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .setBaseValue(jaws ? .3 : main() || this instanceof FlyingRanged ? 0 : 1);
    }

    @Override
    public int getTotalArmorValue() {
        return this instanceof Body ? 16
            : this instanceof FlyingMain ? 6
                : this instanceof Main || this instanceof FlyingMelee ? 4 : this instanceof Jaws ? 0 : 2;
    }

    @Override
    protected String getLivingSound() {
        return this instanceof Body ? ModernSound.DRAGON_GROWL.id : null;
    }

    @Override
    protected String getHurtSound() {
        return this instanceof Jaws ? ModernSound.AMETHYST_RESONATE.id : ModernSound.DRAGON_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return this instanceof Jaws ? ModernSound.AMETHYST_BUD.id : ModernSound.WITHER_DEATH.id;
    }

    final boolean main() {
        return this instanceof Main || this instanceof FlyingMain;
    }

    void attach(Body parent) {
        body = parent;
        dataWatcher.updateObject(BODY_ID, parent.getEntityId());
    }

    public Body attachedBody() {
        if (!attached()) return null;
        if (!worldObj.isRemote) return body;
        int id = dataWatcher.getWatchableObjectInt(BODY_ID);
        return id != -1 && worldObj.getEntityByID(id) instanceof Body parent ? parent : null;
    }

    public double neckOffset() {
        return this instanceof Main ? 0 : this instanceof Melee ? 3.4 : -3.4;
    }

    public double neckHeight() {
        return this instanceof Main ? 5.7 : 5.5;
    }

    final boolean attached() {
        return this instanceof Main || this instanceof Melee || this instanceof Ranged;
    }

    final boolean free() {
        return this instanceof FlyingMain || this instanceof FlyingMelee || this instanceof FlyingRanged;
    }

    public boolean shielded() {
        return this instanceof Main && body != null && (body.alive(1) || body.alive(2));
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.isFireDamage() || source == DamageSource.fall
            || source == DamageSource.cactus
            || source.getEntity() instanceof Endorah
            || source.getSourceOfDamage() instanceof EnderProjectile) return false;
        if (this instanceof Jaws && (source == DamageSource.drown || source == DamageSource.wither
            || source == DamageSource.anvil
            || source.getSourceOfDamage() instanceof net.minecraft.entity.projectile.EntityWitherSkull)) return false;
        if (shielded()) {
            if (worldObj instanceof WorldServer world) {
                playSound(ModernSound.DRIPSTONE_BREAK.id, 3, 1.8F);
                world.func_147487_a("portal", posX, posY + 6, posZ, 8 + rand.nextInt(8), .4, .2, .4, .02);
            }
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    Combat.Action action() {
        return current;
    }

    void start(Combat.Action next) {
        current = next;
        elapsed = 0;
        timer = 0;
        dataWatcher.updateObject(ACTION, next.clip);
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == 56) FloreParticles.pulse(this);
        else super.handleHealthUpdate(state);
    }

    private double aimHeight() {
        if (this instanceof Body) return action() == Combat.Action.PULSE ? 1 : 0;
        if (getAttackTarget() == null) return 1;
        return switch (current) {
            case VOLLEY, FLYING_VOLLEY, RAPID, CHOMP -> 2;
            case FIRE, FLYING_FIRE -> getAttackTarget().height;
            case LUNGE -> getAttackTarget().height * .75;
            case BLAST, BIG_BLAST, FLYING_BLAST -> 0;
            default -> 1;
        };
    }

    Vec3 aim() {
        EntityLivingBase target = getAttackTarget();
        if (target == null) return getLookVec();
        return Vec3
            .createVectorHelper(
                target.posX - posX,
                target.posY + aimHeight() - posY - getEyeHeight(),
                target.posZ - posZ)
            .normalize();
    }

    AxisAlignedBB area(double r) {
        return AxisAlignedBB.getBoundingBox(posX - r, posY - r, posZ - r, posX + r, posY + r, posZ + r);
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (attached()) {
            motionX = motionY = motionZ = 0;
            return;
        }
        if (this instanceof Body) WingSpace.travel(this);
        else FlightMotor.travel(this);
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !Config.endorah) {
            setDead();
            return;
        }
        super.onUpdate();
        if (!(worldObj instanceof WorldServer world) || !isEntityAlive()) return;
        if (ridingEntity != null) mountEntity(null);
        if (this instanceof Body root) root.link();
        if (attached() && body == null) {
            release();
            return;
        }
        // A body that unloaded saved its heads with it, and grows them again when it loads.
        if (body != null && !present(body)) {
            setDead();
            return;
        }
        if (body != null && getAttackTarget() == null && body.getAttackTarget() != null)
            setAttackTarget(body.getAttackTarget());
        Combat.tick(this, world);
    }

    void release() {
        Endorah free = this instanceof Main ? new FlyingMain(worldObj)
            : this instanceof Melee ? new FlyingMelee(worldObj) : new FlyingRanged(worldObj);
        free.setLocationAndAngles(posX, posY + (main() ? 5 : 4), posZ, rotationYaw, rotationPitch);
        free.onSpawnWithEgg(null);
        free.setAttackTarget(getAttackTarget());
        if (worldObj.spawnEntityInWorld(free)) setDead();
    }

    @Override
    public void onDeath(DamageSource source) {
        if (dead) return;
        super.onDeath(source);
        if (dead && !worldObj.isRemote && this instanceof Main && body != null) body.collapse(source);
    }

    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        // Attached heads are saved once inside their own body, including across chunk borders.
        return body == null && super.writeToNBTOptional(tag);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("EndorahAction", current.name());
        tag.setInteger("EndorahElapsed", elapsed);
        tag.setInteger("EndorahTimer", timer);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("EndorahAction")) {
            try {
                start(Combat.Action.valueOf(tag.getString("EndorahAction")));
            } catch (IllegalArgumentException missing) {
                start(Combat.Action.IDLE);
            }
        }
        elapsed = tag.getInteger("EndorahElapsed");
        timer = tag.getInteger("EndorahTimer");
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        java.util.Map<String, RawAnimation> clips = new java.util.HashMap<>();
        controllers.add(new AnimationController<Endorah>("movement", 4, state -> {
            String name = dataWatcher.getWatchableObjectString(ACTION);
            if (name.equals("idle") && (this instanceof FlyingMelee || this instanceof FlyingRanged)) name = "fly";
            return state.setAndContinue(
                clips.computeIfAbsent(
                    name,
                    key -> key.equals("idle") || key.equals("fly")
                        || key.equals("rapid_biting")
                        || key.equals("bite") && this instanceof FlyingMain
                            ? RawAnimation.begin()
                                .thenLoop(key)
                            : RawAnimation.begin()
                                .thenPlay(key)));
        }));
    }

    public static final class Main extends Endorah implements IBossDisplayData {

        public Main(World world) {
            super(world, 2, 7);
        }
    }

    public static final class Melee extends Endorah {

        public Melee(World world) {
            super(world, 1.4F, 5);
        }
    }

    public static final class Ranged extends Endorah {

        public Ranged(World world) {
            super(world, 1.4F, 5);
        }
    }

    public static final class FlyingMain extends Endorah implements IBossDisplayData {

        public FlyingMain(World world) {
            super(world, 2.6F, 2.6F);
        }
    }

    public static final class FlyingMelee extends Endorah {

        public FlyingMelee(World world) {
            super(world, 2.4F, 2.4F);
        }
    }

    public static final class FlyingRanged extends Endorah {

        public FlyingRanged(World world) {
            super(world, 2.4F, 2.4F);
        }
    }

    public static class Jaws extends Endorah {

        public Jaws(World world) {
            super(world, 1.6F, 1.4F);
        }
    }

    public static final class BigJaws extends Jaws {

        public BigJaws(World world) {
            super(world);
            setSize(2.2F, 1.6F);
        }
    }

    /** Not dead, and not unloaded with its chunk, which leaves it looking alive. */
    static boolean present(Entity part) {
        return !part.isDead && part.worldObj.getEntityByID(part.getEntityId()) == part;
    }
}
