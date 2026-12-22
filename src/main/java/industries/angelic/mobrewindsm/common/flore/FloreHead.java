package industries.angelic.mobrewindsm.common.flore;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class FloreHead extends EntityMob implements GeoEntity {

    private static final int OWNER = 20, MODE = 21;
    private static final byte FREE = 0, SPIT = 1, CHARGE = 2;
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private UUID owner;
    private int cycle, elapsed, bite, orphanTicks, meleeDelay;
    private double wanderX, wanderY, wanderZ;

    public FloreHead(World world) {
        super(world);
        setSize(.6F, .6F);
        stepHeight = 1;
        experienceValue = 0;
        func_110163_bv();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.3);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(4);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(OWNER, -1);
        dataWatcher.addObject(22, (byte) 0);
        dataWatcher.addObject(MODE, FREE);
    }

    public boolean lush() {
        return dataWatcher.getWatchableObjectByte(22) != 0;
    }

    void attach(FloreHost parent) {
        if (owner == null) {
            boolean lush = FloreHost.lush(
                worldObj
                    .getBiomeGenForCoords(MathHelper.floor_double(parent.posX), MathHelper.floor_double(parent.posZ)));
            dataWatcher.updateObject(22, (byte) (lush ? 1 : 0));
        }
        owner = parent.getUniqueID();
        dataWatcher.updateObject(OWNER, parent.getEntityId());
    }

    boolean belongsTo(FloreHost host) {
        return host.getUniqueID()
            .equals(owner);
    }

    public FloreHost host() {
        Entity known = worldObj.getEntityByID(dataWatcher.getWatchableObjectInt(OWNER));
        if (known instanceof FloreHost parent && parent.isEntityAlive()
            && parent.boundingBox.intersectsWith(boundingBox.expand(16, 16, 16))
            && (worldObj.isRemote || belongsTo(parent))) return parent;
        if (worldObj.isRemote || owner == null) return null;
        for (FloreHost parent : worldObj.getEntitiesWithinAABB(FloreHost.class, boundingBox.expand(16, 16, 16))) {
            if (parent.isEntityAlive() && belongsTo(parent)) {
                attach(parent);
                return parent;
            }
        }
        return null;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!isEntityAlive()) return;
        if (worldObj.isRemote) {
            FloreParticles.stem(this);
            if (mode() == SPIT) FloreParticles.trail(this, 1 + rand.nextInt(5), .12);
            return;
        }
        if (host() != null) orphanTicks = 0;
        else if (++orphanTicks >= 5) {
            worldObj.setEntityState(this, (byte) 42);
            playSound(ModernSound.AZALEA_BREAK.id, 2, .6F);
            setDead();
        }
    }

    @Override
    public void onDeath(DamageSource cause) {
        FloreHost parent = host();
        super.onDeath(cause);
        if (!worldObj.isRemote && parent != null && !isEntityAlive()) parent.headSlain();
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        FlightMotor.travel(this);
    }

    @Override
    protected void fall(float distance) {}

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.cactus && super.attackEntityFrom(source, amount);
    }

    private byte mode() {
        return dataWatcher.getWatchableObjectByte(MODE);
    }

    private void mode(byte next) {
        dataWatcher.updateObject(MODE, next);
        elapsed = 0;
    }

    Move fly(EntityLivingBase target) {
        FloreHost parent = host();
        if (parent == null) return null;
        if (meleeDelay > 0) meleeDelay--;
        cycle = (cycle + 1) % 60;
        bite++;
        if (mode() != FREE && ++elapsed >= (mode() == SPIT ? 52 : 100)) mode(FREE);
        if (cycle == 50 && target != null && mode() == FREE) {
            if (rand.nextDouble() < .1) mode(SPIT);
            else if (rand.nextDouble() < .15) mode(CHARGE);
        }
        boolean returning = Math.abs(posX - parent.posX) > 4 || Math.abs(posZ - parent.posZ) > 4
            || Math.abs(posY - parent.posY) > 4;
        Move move = null;
        if (target != null && mode() != FREE) {
            Vec3 dir = direction(target, .75);
            if (mode() == SPIT && elapsed > 0) {
                move = Move.launch(dir.xCoord * .07, .07, dir.zCoord * .07);
                playSound("mob.spider.step", .2F, .75F);
                if (elapsed == 42) {
                    Vec3 shot = direction(target, 1.2);
                    int count = 1 + rand.nextInt(3);
                    for (int i = 0; i < count; i++) worldObj.spawnEntityInWorld(new FloreSpit(this, shot));
                    playSound(ModernSound.SPIT.id, .8F, .45F);
                }
            } else if (mode() == CHARGE) {
                move = Move.launch(dir.xCoord * .12, dir.yCoord * .12, dir.zCoord * .12);
                if (bite == 8) {
                    if (target.boundingBox.intersectsWith(boundingBox.expand(.7, .7, .7))) {
                        target.attackEntityFrom(FloreSpit.DAMAGE, 2);
                        worldObj.setEntityState(this, (byte) 43);
                    }
                    playSound(ModernSound.FANGS.id, .35F, .7F);
                    bite = 0;
                }
            }
        } else if (returning) {
            move = Move.toward(parent.posX, parent.posY + (parent instanceof Zombiflore ? 2.2 : 2), parent.posZ, 1.4F);
        } else if (target != null) {
            move = Move.toward(target.posX, target.posY + target.getEyeHeight(), target.posZ, 2);
            if (meleeDelay == 0 && getDistanceSqToEntity(target) <= 4) {
                meleeDelay = 20;
                swingItem();
                triggerAnim("melee", "attack");
                attackEntityAsMob(target);
            }
        } else {
            if (wanderY == 0 || cycle % 20 == 0) {
                wanderX = parent.posX + rand.nextInt(9) - 4;
                wanderY = parent.posY + 1 + rand.nextInt(4);
                wanderZ = parent.posZ + rand.nextInt(9) - 4;
            }
            move = Move.toward(wanderX, wanderY, wanderZ, 1);
        }
        if (bite >= 10) bite = 0;
        if (mode() == FREE && worldObj
            .getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY - 1.5), MathHelper.floor_double(posZ))
            .isOpaqueCube()) return Move.launch(0, .05, 0);
        return move;
    }

    private Vec3 direction(EntityLivingBase target, double fraction) {
        return Vec3
            .createVectorHelper(
                target.posX - posX,
                target.posY + target.height * fraction - posY - getEyeHeight(),
                target.posZ - posZ)
            .normalize();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (owner != null) {
            tag.setLong("HostMost", owner.getMostSignificantBits());
            tag.setLong("HostLeast", owner.getLeastSignificantBits());
        }
        tag.setBoolean("FloreLush", lush());
        tag.setByte("FloreMode", mode());
        tag.setInteger("FloreElapsed", elapsed);
        tag.setInteger("FloreCycle", cycle);
        tag.setInteger("FloreBite", bite);
        tag.setInteger("FloreMelee", meleeDelay);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("HostMost")) owner = new UUID(tag.getLong("HostMost"), tag.getLong("HostLeast"));
        dataWatcher.updateObject(22, (byte) (tag.getBoolean("FloreLush") ? 1 : 0));
        mode(tag.getByte("FloreMode"));
        elapsed = tag.getInteger("FloreElapsed");
        cycle = tag.getInteger("FloreCycle");
        bite = tag.getInteger("FloreBite");
        meleeDelay = tag.getInteger("FloreMelee");
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.SMALL_HIT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.SMALL_BREAK.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.SMALL_FALL.id;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle"),
            run = RawAnimation.begin()
                .thenLoop("run"),
            spit = RawAnimation.begin()
                .thenPlay("spitting"),
            charge = RawAnimation.begin()
                .thenLoop("biting");
        controllers.add(
            new AnimationController<FloreHead>(
                "movement",
                5,
                test -> test
                    .setAndContinue(mode() == CHARGE ? charge : mode() == SPIT ? spit : test.isMoving() ? run : idle)));
        controllers.add(
            new AnimationController<FloreHead>("melee", 5, test -> PlayState.STOP).triggerableAnim(
                "attack",
                RawAnimation.begin()
                    .thenPlay("attack")));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte event) {
        if (event == 42) FloreParticles.burst(this, 20, 0, .1, .05);
        else if (event == 43) for (int i = 0; i < 6; i++) worldObj.spawnParticle(
            "crit",
            posX,
            posY,
            posZ,
            rand.nextGaussian() * .1,
            rand.nextGaussian() * .1,
            rand.nextGaussian() * .1);
        else super.handleHealthUpdate(event);
    }
}
