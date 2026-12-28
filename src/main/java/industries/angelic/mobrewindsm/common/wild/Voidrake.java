package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.WingSpace;

public final class Voidrake extends HeavyMob {

    private static final NavProfile AIR = NavProfile.of(Free.flyer());
    private int shots, cooldown, pulse;
    static final Behavior<Voidrake> BRAIN = Behavior.builder(
        Nodes.parallel(
            "voidrake",
            ModernGoals.<Voidrake>targetSelector()
                .add(3, "hurt", m -> new TargetGoals.HurtBy<>(m, AIR, false))
                .add(
                    4,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, AIR, EntityPlayer.class, 10, false, false, e -> true))
                .build(),
            ModernGoals.<Voidrake>goalSelector()
                .add(1, "bite", m -> new MeleeAttackGoal<Voidrake>(m, AIR, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 9;
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<Voidrake>(m, AIR, .8, 20) {

                    @Override
                    protected Vec3 getPosition() {
                        return Vec3.createVectorHelper(mob.posX + offset(), mob.posY + offset(), mob.posZ + offset());
                    }

                    private double offset() {
                        return (mob.getRNG()
                            .nextFloat() * 2 - 1) * 16;
                    }
                })
                .add(6, "float", m -> new FloatGoal<>(m, AIR))
                .add(5, "look", m -> new LookGoals.RandomLookAround<>(m, AIR))

                .build(),
            ModernGoals.<Voidrake>controls()))
        .motor(FlightMotor.of(FlightMotor.Profile.hovering(.4F, 10)))
        .build();

    public Voidrake(World world) {
        super(world);
        setSize(3, 3);
        stepHeight = 1;
        experienceValue = 26;
        isImmuneToFire = true;
    }

    @Override
    protected boolean enabled() {
        return Config.voidrakes;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    protected double range() {
        return 64;
    }

    @Override
    public int getTotalArmorValue() {
        return 6;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.DRAGON_GROWL.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.DRAGON_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.RAVAGER_DEATH.id;
    }

    @Override
    protected void dropFewItems(boolean hit, int looting) {
        dropItem(Voidfire.SCALE, 4 + rand.nextInt(7));
    }

    @Override
    protected void stats(double multiplier, double speed) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(160);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.4);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(16);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return enabled() && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        return enabled() && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && Inferno.unlocked(worldObj)
            && OuterEnd.outer(worldObj, x, y, z, true)
            && validSpawn(x, y, z)
            && World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        WingSpace.travel(this);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.fall && source != DamageSource.cactus && super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        // Strength III adds nine damage on the source version. Legacy Strength is multiplicative.
        return target.attackEntityFrom(
            DamageSource.causeMobDamage(this),
            16 + (isPotionActive(Potion.damageBoost)
                ? 3 * (1 + getActivePotionEffect(Potion.damageBoost).getAmplifier())
                : 0));
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote && action() != Action.IDLE && rand.nextFloat() < .4F) FloreParticles
            .drake(this, action() == Action.LUNGE, action() == Action.SHOOT ? 2 : action() == Action.BREATH ? 1.2 : 1);
    }

    @Override
    protected void combat(EntityLivingBase target) {
        if (ridingEntity instanceof EntityBoat || ridingEntity instanceof EntityMinecart) mountEntity(null);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        if (worldObj.getBlock(x, y - 2, z)
            .isOpaqueCube()
            || worldObj.getBlock(x, y - 3, z)
                .isOpaqueCube()) {
            motionX = motionZ = 0;
            motionY = .08;
        }
        if (cooldown > 0 && --cooldown == 1) shots = 0;
        cycle++;
        if (target != null && action() == Action.IDLE) {
            if (cycle == 60 && cooldown == 0) {
                begin(Action.SHOOT);
                cycle = 0;
                if (++shots == 3) {
                    cooldown = 600;
                    sound(ModernSound.EXTINGUISH, 2, .5F);
                }
            } else if (cycle == 80) {
                begin(near(target, 10) ? Action.BREATH : Action.LUNGE);
                cycle = 0;
            }
        }
        if (cycle >= 80) cycle = 0;
        if (action() == Action.IDLE) return;
        if (target == null) {
            finish();
            return;
        }
        int tick = elapsed() + 1;
        Vec3 dir = Vec3
            .createVectorHelper(
                target.posX - posX,
                target.boundingBox.minY + (action() == Action.BREATH ? 2 : 0) - posY - getEyeHeight(),
                target.posZ - posZ)
            .normalize();
        getLookHelper().setLookPosition(
            target.posX,
            target.boundingBox.minY + (action() == Action.BREATH ? 2 : 0),
            target.posZ,
            180,
            180);
        if (action() == Action.LUNGE) {
            addPotionEffect(new PotionEffect(Potion.damageBoost.id, 10, 2, false));
            motionX = .25 * dir.xCoord;
            motionY = .3 * dir.yCoord;
            motionZ = .25 * dir.zCoord;
            if (tick >= 80) finish();
            return;
        }
        addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 0, false));
        if (action() == Action.SHOOT) {
            if (tick == 14) {
                worldObj.spawnEntityInWorld(new EnderShot.Blast(this, dir));
                sound(ModernSound.DRAGON_SHOOT, 2, .5F);
            }
            if (tick >= 20) finish();
        } else if (action() == Action.BREATH) {
            if (++pulse == 2 && tick >= 16 && tick < 36) {
                worldObj.spawnEntityInWorld(new EnderShot.Breath(this, dir));
                sound(ModernSound.DRAGON_SHOOT, 2, 1);
                pulse = 0;
            }
            if (pulse > 2) pulse = 0;
            if (tick >= 40) finish();
        }
    }

    private void finish() {
        begin(Action.IDLE);
        cycle = 0;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("BlastCount", shots);
        tag.setInteger("BlastCooldown", cooldown);
        tag.setInteger("BreathPulse", pulse);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        shots = tag.getInteger("BlastCount");
        cooldown = tag.getInteger("BlastCooldown");
        pulse = tag.getInteger("BreathPulse");
    }
}
