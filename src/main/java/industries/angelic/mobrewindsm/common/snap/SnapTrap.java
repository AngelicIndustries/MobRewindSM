package industries.angelic.mobrewindsm.common.snap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class SnapTrap extends EntityTameable implements SnapBody {

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    public SnapTrap(World world) {
        super(world);
        setSize(.3F, .6F);
        stepHeight = 0;
        experienceValue = 0;
        func_110163_bv();
    }

    void bind(EntityPlayer owner) {
        func_152115_b(
            owner.getUniqueID()
                .toString());
        setTamed(true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        SnapBody.attributes(this);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable mate) {
        return null;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && (!Config.snaps || !Config.snapTraps)) {
            setDead();
            return;
        }
        super.onUpdate();
    }

    @Override
    public boolean attackEntityAsMob(Entity victim) {
        if (worldObj.isRemote || !(victim instanceof EntityLiving mob) || isOnSameTeam(mob)) return false;
        float damage = (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        return mob.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.cactus && super.attackEntityFrom(source, amount);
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
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }
}
