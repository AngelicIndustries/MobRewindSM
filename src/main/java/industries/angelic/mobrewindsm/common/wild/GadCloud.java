package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.FloreParticles;

public final class GadCloud extends EntityMob {

    private int age;

    public GadCloud(World world) {
        super(world);
        setSize(2, .2F);
        experienceValue = 0;
        isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(0);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.15);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.fall && source != DamageSource.cactus
            && source != DamageSource.drown
            && source != DamageSource.anvil
            && !source.isExplosion()
            && super.attackEntityFrom(source, amount);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!isEntityAlive()) return;
        if (worldObj.isRemote) {
            FloreParticles.toxic(this);
            return;
        }
        if (!Config.gadlisks) {
            setDead();
            return;
        }
        if (++age % 40 == 0) {
            AxisAlignedBB area = AxisAlignedBB
                .getBoundingBox(posX - 2, posY - 2, posZ - 2, posX + 2, posY + 2, posZ + 2);
            for (Object obj : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
                EntityLivingBase e = (EntityLivingBase) obj;
                if (e == this || e instanceof Gadlisk) continue;
                int id = switch (rand.nextInt(4)) {
                    case 0 -> Potion.poison.id;
                    case 1 -> Config.venomPotionId;
                    case 2 -> Potion.blindness.id;
                    default -> Potion.weakness.id;
                };
                e.addPotionEffect(new PotionEffect(id, 100));
            }
        }
        if (age >= 200) setDead();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("CloudAge", age);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        age = tag.getInteger("CloudAge");
    }
}
