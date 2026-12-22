package industries.angelic.mobrewindsm.common.wild;

import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;

public abstract class HeavyMob extends AlphaMob {

    public enum Action {

        IDLE,
        STRIKE,
        WINDUP,
        SHIELD,
        BASH,
        ROAR,
        SWIPE,
        BITE,
        FLINCH,
        DIG,
        BURIED,
        EXIT,
        ACID,
        LEVITATE,
        LUNGE,
        SHOOT,
        DOUBLE_STRIKE,
        SPIN,
        BREATH,
        TAILSTRIKE;

        private static final Action[] ALL = values();
    }

    private static final int ACTION = 21, START = 22;
    protected int cycle;

    protected HeavyMob(World world) {
        super(world);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(ACTION, (byte) 0);
        dataWatcher.addObject(START, 0);
    }

    protected void attributes(double hp, double speed, double damage) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(hp);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(speed);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(damage);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    public Action action() {
        return Action.ALL[dataWatcher.getWatchableObjectByte(ACTION)];
    }

    public int elapsed() {
        return Math.max(0, (int) worldObj.getTotalWorldTime() - dataWatcher.getWatchableObjectInt(START));
    }

    protected void begin(Action next) {
        dataWatcher.updateObject(ACTION, (byte) next.ordinal());
        dataWatcher.updateObject(START, (int) worldObj.getTotalWorldTime());
    }

    @Override
    public boolean attackEntityAsMob(Entity other) {
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!worldObj.isRemote && isEntityAlive()) {
            EntityLivingBase target = getAttackTarget();
            combat(target != null && target.isEntityAlive() ? target : null);
        }
    }

    protected abstract void combat(EntityLivingBase target);

    protected AxisAlignedBB box(double radius) {
        return AxisAlignedBB.getBoundingBox(posX, posY, posZ, posX, posY, posZ)
            .expand(radius, radius, radius);
    }

    protected boolean near(EntityLivingBase target, double radius) {
        return target != null && box(radius).intersectsWith(target.boundingBox);
    }

    protected Vec3 aim(EntityLivingBase target) {
        if (target == null) return getLookVec();
        return Vec3
            .createVectorHelper(
                target.posX - posX,
                target.boundingBox.minY + target.getEyeHeight() - posY - getEyeHeight(),
                target.posZ - posZ)
            .normalize();
    }

    // Overlapping samples describe one swing. A wide target can only be hit once per swing.
    protected Set<EntityLivingBase> victims(Vec3 direction, double y, double radius, double... distances) {
        Set<EntityLivingBase> hit = new LinkedHashSet<>();
        for (double distance : distances) {
            AxisAlignedBB area = box(radius)
                .offset(direction.xCoord * distance, y + direction.yCoord * distance, direction.zCoord * distance);
            for (Object obj : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
                EntityLivingBase e = (EntityLivingBase) obj;
                if (e.getClass() != getClass() && e.isEntityAlive()
                    && !(e instanceof EntityPlayer player && player.capabilities.disableDamage)) hit.add(e);
            }
        }
        return hit;
    }

    protected boolean hit(EntityLivingBase e, float normal, float blocked, int delay) {
        boolean blocking = e instanceof EntityPlayer player && player.isBlocking();
        e.attackEntityFrom(DamageSource.causeMobDamage(this), blocking ? blocked : normal);
        if (blocking && delay > 0) BlockCooldown.interrupt((EntityPlayer) e, delay);
        return blocking;
    }

    protected void sound(ModernSound event, float volume, float pitch) {
        playSound(event.id, volume, pitch);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setString("Attack", action().name());
        nbt.setInteger("AttackAge", elapsed());
        nbt.setInteger("Cycle", cycle);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        for (Action action : Action.ALL) if (action.name()
            .equals(nbt.getString("Attack"))) begin(action);
        dataWatcher.updateObject(START, (int) worldObj.getTotalWorldTime() - nbt.getInteger("AttackAge"));
        cycle = nbt.getInteger("Cycle");
    }
}
