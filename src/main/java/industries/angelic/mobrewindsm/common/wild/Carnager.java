package industries.angelic.mobrewindsm.common.wild;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ActionAnimations;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Carnager extends Raider implements GeoEntity {

    private static final int EQUIPMENT = 21, ACTION = 22;
    private static final byte IDLE = 0, PURSUE = 1, ROAR = 2, STRIKE = 3, SLASH = 4;
    private int timer, elapsed, spawnerTime, waves;
    private boolean rider;
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    static final Behavior<Carnager> BRAIN = Behavior.builder(
        Nodes.parallel(
            "carnager",
            ModernGoals.<Carnager>targetSelector()
                .add(
                    3,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .add(
                    4,
                    "golem",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityGolem.class, 10, false, false, e -> true))
                .add(
                    5,
                    "villager",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityVillager.class, 10, false, false, e -> true))
                .add(
                    6,
                    "warden",
                    m -> new TargetGoals.NearestAttackable<>(
                        m,
                        NAV,
                        EntityLiving.class,
                        10,
                        false,
                        false,
                        Carnager::warden))
                .add(7, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .build(),
            ModernGoals.<Carnager>goalSelector()
                .add(0, "special", Special::new)
                .add(1, "melee", m -> new MeleeAttackGoal<Carnager>(m, NAV, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 16;
                    }

                    @Override
                    protected void checkAndPerformAttack(EntityLivingBase target, double distance) {
                        if (mob.action() < ROAR) super.checkAndPerformAttack(target, distance);
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, .9))
                .add(8, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(9, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Carnager>controls()))
        .walk(WalkProfile.NATURAL)
        .fullDetail()
        .build();

    public Carnager(World world) {
        super(world);
        setSize(2.6F, 3);
        stepHeight = 2;
        experienceValue = 60;
        func_110163_bv();
    }

    private static boolean warden(EntityLivingBase living) {
        String id = EntityList.getEntityString(living);
        return id != null && id.substring(Math.max(id.lastIndexOf(':'), id.lastIndexOf('.')) + 1)
            .equalsIgnoreCase("warden");
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(EQUIPMENT, (byte) 0);
        dataWatcher.addObject(ACTION, IDLE);
    }

    @Override
    protected boolean enabled() {
        return Config.carnagers;
    }

    @Override
    protected double range() {
        return 64;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(300, .25, 15);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.WARDEN_AMBIENT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.WITHER_DEATH.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.WITHER_HURT.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound(ModernSound.RAVAGER_STEP.id, .15F, 1);
    }

    @Override
    public double getMountedYOffset() {
        return super.getMountedYOffset() + .8;
    }

    public int equipmentFlags() {
        return dataWatcher.getWatchableObjectByte(EQUIPMENT);
    }

    private byte action() {
        return dataWatcher.getWatchableObjectByte(ACTION);
    }

    private void begin(byte type) {
        dataWatcher.updateObject(ACTION, type);
        elapsed = 0;
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        if (!worldObj.isRemote) {
            dataWatcher.updateObject(EQUIPMENT, (byte) rand.nextInt(4));
            rider = rand.nextBoolean();
            begin(ROAR);
        }
        return super.onSpawnWithEgg(data);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (action() >= ROAR) return false;
        if (!worldObj.isRemote) triggerAnim("melee", "attack");
        return super.attackEntityAsMob(target);
    }

    private boolean tickingPotions, totemEffectsPending;

    @Override
    protected void updatePotionEffects() {
        tickingPotions = true;
        try {
            super.updatePotionEffects();
        } finally {
            tickingPotions = false;
        }
        if (totemEffectsPending && isEntityAlive()) applyTotemEffects();
    }

    private void applyTotemEffects() {
        totemEffectsPending = false;
        addPotionEffect(new PotionEffect(Potion.regeneration.id, 30, 8, true));
        addPotionEffect(new PotionEffect(Potion.resistance.id, 30, 1, true));
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        // Trigger on the next incoming hit below 30 health, before applying that hit.
        if (worldObj instanceof WorldServer world && isEntityAlive()
            && getHealth() < 30
            && (equipmentFlags() & 2) != 0) {
            dataWatcher.updateObject(EQUIPMENT, (byte) (equipmentFlags() & 1));
            setHealth(60);
            if (tickingPotions) totemEffectsPending = true;
            else applyTotemEffects();
            begin(ROAR);
            playSound(ModernSound.TOTEM_USE.id, 2, .9F);
            for (String type : new String[] { "happyVillager", "instantSpell", "fireworksSpark" })
                world.func_147487_a(type, posX, posY + 2, posZ, 20 + rand.nextInt(10), 2, 1.5, 2, .02);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void moveEntityWithHeading(float side, float forward) {
        float scale = action() == ROAR || action() == STRIKE ? 0 : isInWater() ? 3 : 1;
        super.moveEntityWithHeading(side * scale, forward * scale);
    }

    private void reinforcement(WorldServer world) {
        if (rider) {
            rider = false;
            if (Config.sorcerers && riddenByEntity == null) {
                Sorcerer sorcerer = new Sorcerer(world);
                sorcerer.setLocationAndAngles(posX, posY + getMountedYOffset(), posZ, rotationYaw, 0);
                sorcerer.onSpawnWithEgg(null);
                if (world.spawnEntityInWorld(sorcerer)) sorcerer.mountEntity(this);
            }
        }
        if ((equipmentFlags() & 1) == 0 || !Config.ragers) return;
        boolean spent = waves > 10;
        if (rand.nextFloat() < (spent ? .15 : .25))
            world.func_147487_a(spent ? "smoke" : "flame", posX, posY + 4, posZ, 1, .5, .3, .5, .02);
        if (spent || ++spawnerTime < 300) return;
        spawnerTime = 0;
        if (!rand.nextBoolean()) return;
        waves++;
        int count = 3 + rand.nextInt(2);
        for (int i = 0; i < count; i++) {
            Rager r = new Rager(world);
            r.setLocationAndAngles(
                posX + rand.nextDouble() * 4 - 2,
                posY + rand.nextDouble() * 2 - 1,
                posZ + rand.nextDouble() * 4 - 2,
                rotationYaw,
                rotationPitch);
            if (!world.getCollidingBoundingBoxes(r, r.boundingBox)
                .isEmpty()) r.setPosition(r.posX, posY, r.posZ);
            r.onSpawnWithEgg(null);
            world.spawnEntityInWorld(r);
            world.func_147487_a("flame", posX, posY, posZ, 30 + rand.nextInt(10), 2, 1, 2, .05);
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!(worldObj instanceof WorldServer world) || !isEntityAlive()) return;
        reinforcement(world);
        if (ticksExisted % 10 == 1 && (Math.abs(motionX) > .01 || Math.abs(motionZ) > .01))
            playSound(ModernSound.GOLEM_STEP.id, 2, .6F);
        EntityLivingBase target = getAttackTarget();
        if (target != null && !target.isEntityAlive()) target = null;
        if (action() < ROAR) {
            dataWatcher.updateObject(ACTION, target == null ? IDLE : PURSUE);
            if (++timer >= 140) timer = 0;
            if (target == null) return;
            if (timer == 120 && box(posX, posY, posZ, 3).intersectsWith(target.boundingBox) && rand.nextFloat() < .55F)
                begin(STRIKE);
            if (timer == 130 && rand.nextFloat() < .35F) begin(SLASH);
            if (action() < ROAR) return;
        }
        elapsed++;
        if (action() == ROAR) {
            if (elapsed == 3) playSound(ModernSound.RAVAGER_ROAR.id, 2.6F, .35F);
            if (elapsed >= 29) begin(IDLE);
            else timer++;
            return;
        }
        if (target != null) {
            boolean strike = action() == STRIKE;
            if (strike) {
                if (elapsed == 48) strike(world, direction(target, 0));
                if (elapsed < 64) return;
            } else {
                if (elapsed == 1) playSound(ModernSound.RAVAGER_ROAR.id, 2.8F, .15F);
                if (elapsed % 10 == 0) sweep(world, direction(target, .95 * target.getEyeHeight()));
                if (elapsed < 140) return;
            }
        }
        timer = 0;
        begin(IDLE);
    }

    private static final class Special extends ModernGoal<Carnager> {

        private Special(String path) {
            super(path, NAV);
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return mob.action() >= ROAR;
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
            boolean chase = mob.action() == SLASH;
            if (!chase) navigation().stop();
            if (target == null || mob.action() == ROAR) return;
            if (chase && mob.elapsed % 5 == 0) navigation().moveTo(target, 1.2);
            if (chase || mob.elapsed < 62) lookControl()
                .setLookAt(target.posX, target.posY + (chase ? .95 * target.getEyeHeight() : 0), target.posZ, 180, 180);
        }

        @Override
        public void stop() {
            navigation().stop();
        }
    }

    private Vec3 direction(EntityLivingBase target, double height) {
        return Vec3
            .createVectorHelper(target.posX - posX, target.posY + height - posY - getEyeHeight(), target.posZ - posZ)
            .normalize();
    }

    private static AxisAlignedBB box(double x, double y, double z, double radius) {
        return AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
    }

    private void strike(WorldServer world, Vec3 dir) {
        Set<EntityLivingBase> hit = new HashSet<>();
        for (double distance = 1; distance <= 2.5; distance += .5) {
            double x = posX + distance * dir.xCoord, y = posY + 1.75 + distance * dir.yCoord,
                z = posZ + distance * dir.zCoord;
            for (Object o : world.getEntitiesWithinAABB(EntityLivingBase.class, box(x, y, z, 1.25))) {
                EntityLivingBase victim = (EntityLivingBase) o;
                if (!ally(victim) && hit.add(victim)) victim.attackEntityFrom(DamageSource.causeMobDamage(this), 40);
            }
            world.func_147487_a("largesmoke", x, y, z, 10, .6, .3, .6, .1);
        }
        playSound(ModernSound.NETHER_WART_BREAK.id, 2.6F, .75F);
        playSound(ModernSound.ANVIL_FALL.id, 2.3F, .1F);
        for (int i = 0; i < 10; i++) world.spawnEntityInWorld(new Shard(this, dir));
    }

    private void sweep(WorldServer world, Vec3 dir) {
        for (Object o : world.getEntitiesWithinAABB(EntityLivingBase.class, box(posX, posY, posZ, 3.5))) {
            EntityLivingBase victim = (EntityLivingBase) o;
            if (ally(victim) || victim.getMaxHealth() <= 1) continue;
            victim.attackEntityFrom(DamageSource.causeMobDamage(this), 10);
            victim.addVelocity(dir.xCoord + .5, dir.yCoord + .25, dir.zCoord + .5);
            victim.velocityChanged = true;
            world.func_147487_a("crit", victim.posX, victim.posY + .8 * victim.height, victim.posZ, 8, .4, .2, .4, .12);
        }
        playSound(ModernSound.WEB_PULL.id, 1.5F, .3F);
        playSound(ModernSound.NETHER_WART_BREAK.id, 1, .7F);
        if (!world.getGameRules()
            .getGameRuleBooleanValue("mobGriefing")) return;
        int bx = MathHelper.floor_double(posX), by = MathHelper.floor_double(posY), bz = MathHelper.floor_double(posZ);
        for (int x = bx - 3; x < bx + 3; x++) for (int y = by; y < by + 4; y++) for (int z = bz - 3; z < bz + 3; z++) {
            if (rand.nextFloat() >= .2F || world.isAirBlock(x, y, z)) continue;
            Block block = world.getBlock(x, y, z);
            float strength = block.getBlockHardness(world, x, y, z);
            if (strength >= 0 && strength <= 2
                && world.getTileEntity(x, y, z) == null
                && block.canEntityDestroy(world, x, y, z, this)) world.func_147480_a(x, y, z, true);
        }
    }

    public static final class Shard extends EntityThrowable {

        public Shard(World world) {
            super(world);
            setSize(.4F, .4F);
        }

        private Shard(Carnager owner, Vec3 dir) {
            super(owner.worldObj, owner);
            setSize(.4F, .4F);
            setPosition(owner.posX, owner.posY + .2, owner.posZ);
            if (dir.xCoord == 0 && dir.zCoord == 0) setThrowableHeading(0, 0, 1, 1, 60);
            else setThrowableHeading(dir.xCoord, 0, dir.zCoord, 1, 60);
        }

        @Override
        protected float getGravityVelocity() {
            return .05F;
        }

        @Override
        protected void onImpact(MovingObjectPosition hit) {
            if (worldObj.isRemote) return;
            if (hit.entityHit == null) worldObj.createExplosion(
                null,
                hit.hitVec.xCoord,
                hit.hitVec.yCoord,
                hit.hitVec.zCoord,
                1,
                worldObj.getGameRules()
                    .getGameRuleBooleanValue("mobGriefing"));
            setDead();
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
            if (ticksExisted >= 3) setDead();
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("HasSpawner", (equipmentFlags() & 1) != 0);
        tag.setBoolean("HasTotem", (equipmentFlags() & 2) != 0);
        tag.setBoolean("PendingRider", rider);
        tag.setInteger("CarnagerSpawnerTimer", spawnerTime);
        tag.setInteger("CarnagerSpawnerCounter", waves);
        tag.setInteger("CarnagerAttackTimer", timer);
        tag.setByte("CarnagerAction", action());
        tag.setInteger("CarnagerActionTimer", elapsed);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        dataWatcher.updateObject(
            EQUIPMENT,
            (byte) ((tag.getBoolean("HasSpawner") ? 1 : 0) | (tag.getBoolean("HasTotem") ? 2 : 0)));
        rider = tag.getBoolean("PendingRider");
        spawnerTime = tag.getInteger("CarnagerSpawnerTimer");
        waves = tag.getInteger("CarnagerSpawnerCounter");
        timer = tag.getInteger("CarnagerAttackTimer");
        begin(tag.getByte("CarnagerAction"));
        elapsed = tag.getInteger("CarnagerActionTimer");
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
            roar = RawAnimation.begin()
                .thenPlay("roar"),
            strike = RawAnimation.begin()
                .thenPlay("destroyer_strike"),
            slash = RawAnimation.begin()
                .thenLoop("slashing_attack");
        controllers
            .add(new AnimationController<Carnager>("movement", 8, state -> state.setAndContinue(switch (action()) {
            case ROAR -> roar;
            case STRIKE -> strike;
            case SLASH -> slash;
            default -> !state.isMoving() ? idle : action() == PURSUE ? run : walk;
            })));
        controllers.add(ActionAnimations.<Carnager>once("melee", 8, "attack"));
    }
}
