package industries.angelic.mobrewindsm.common.grave;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.GraveParticles;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.ModernSound;

public class GraveTotem extends LightEntities.Monster {

    public static final class Melee extends GraveTotem {

        public Melee(World world) {
            super(world);
        }
    }

    public static final class Ranged extends GraveTotem {

        public Ranged(World world) {
            super(world);
        }
    }

    private static final int OWNER = 20;
    private UUID owner;
    private int missing, timer, burst;

    public GraveTotem(World world) {
        super(world);
        setSize(.6F, 1.8F);
        experienceValue = 0;
    }

    static void place(GraveConstruct boss, int x, int z) {
        GraveTotem totem = boss instanceof GraveConstruct.Melee ? new Melee(boss.worldObj)
            : boss instanceof GraveConstruct.Ranged ? new Ranged(boss.worldObj) : new GraveTotem(boss.worldObj);
        totem.setLocationAndAngles(boss.posX + x, boss.posY, boss.posZ + z, 0, 0);
        totem.owner = boss.getUniqueID();
        totem.dataWatcher.updateObject(OWNER, boss.getEntityId());
        boss.worldObj.spawnEntityInWorld(totem);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(OWNER, -1);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(this instanceof Melee ? 100 : 30);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public int getTotalArmorValue() {
        return this instanceof Melee ? 8 : 0;
    }

    @Override
    protected void fall(float distance) {}

    @Override
    protected void updateEntityActionState() {}

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.TOTEM_AMBIENT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.TOTEM_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.TOTEM_DEATH.id;
    }

    boolean belongsTo(GraveConstruct boss) {
        return boss.getUniqueID()
            .equals(owner);
    }

    private GraveConstruct host() {
        Entity entity = worldObj.getEntityByID(dataWatcher.getWatchableObjectInt(OWNER));
        if (entity instanceof GraveConstruct boss && boss.isEntityAlive() && (worldObj.isRemote || belongsTo(boss)))
            return boss;
        if (!worldObj.isRemote && owner != null && missing % 10 == 0) {
            for (GraveConstruct boss : worldObj
                .getEntitiesWithinAABB(GraveConstruct.class, boundingBox.expand(64, 64, 64))) {
                if (boss.isEntityAlive() && belongsTo(boss)) {
                    dataWatcher.updateObject(OWNER, boss.getEntityId());
                    return boss;
                }
            }
        }
        return null;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!Config.graveConstructs) {
            setDead();
            return;
        }
        if (!isEntityAlive()) return;
        GraveConstruct boss = host();
        if (worldObj.isRemote) {
            if (boss != null && boss.powered()) GraveParticles.link(this, boss);
            return;
        }
        if (boss == null) {
            if (++missing > 100) setDead();
            return;
        }
        missing = 0;
        motionX = motionZ = 0;
        motionY = -5;
        if (this instanceof Melee) return;
        EntityLivingBase target = worldObj.getClosestVulnerablePlayerToEntity(this, 32);
        if (target == null) target = boss.getAttackTarget();
        if (!GraveConstruct.enemy(target) || getDistanceSqToEntity(target) > 1024) return;
        faceEntity(target, 180, 180);
        rotationYawHead = rotationYaw;
        if (burst > 0) {
            if (burst >= 30 && burst % 15 == 0) {
                GraveBullet.fire(this, target, 1.6F, 1.2F, 4, 0);
                playSound(ModernSound.BLAZE_SHOOT.id, 2, 1.3F);
            }
            if (++burst > 75) burst = 0;
        } else if (++timer >= 140) {
            timer = 0;
            if (this instanceof Ranged) {
                if (rand.nextFloat() < .85F) burst = 1;
            } else if (rand.nextBoolean()) GraveBullet.fire(this, target, 1.6F, .5F, 4, 1);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (owner != null) {
            tag.setLong("OwnerMost", owner.getMostSignificantBits());
            tag.setLong("OwnerLeast", owner.getLeastSignificantBits());
        }
        tag.setInteger("Timer", timer);
        tag.setInteger("Burst", burst);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("OwnerMost")) owner = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
        timer = tag.getInteger("Timer");
        burst = tag.getInteger("Burst");
    }
}
