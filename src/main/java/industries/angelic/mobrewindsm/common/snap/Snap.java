package industries.angelic.mobrewindsm.common.snap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Snap extends EntityMob implements SnapBody {

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private int cooldown;

    public Snap(World world) {
        super(world);
        setSize(.3F, .6F);
        stepHeight = 0;
        experienceValue = 0;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        SnapBody.attributes(this);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return Config.snaps && SpawnRules.accepts(this);
        return Config.snaps && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && worldObj.isDaytime()
            && worldObj.canBlockSeeTheSky(
                MathHelper.floor_double(posX),
                MathHelper.floor_double(boundingBox.minY),
                MathHelper.floor_double(posZ))
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean ready() {
        return cooldown == 0;
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !Config.snaps) {
            setDead();
            return;
        }
        if (cooldown > 0) cooldown--;
        super.onUpdate();
    }

    @Override
    public boolean attackEntityAsMob(Entity victim) {
        if (worldObj.isRemote || !ready() || !super.attackEntityAsMob(victim)) return false;
        cooldown = 80;
        return true;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("SnapCooldown", cooldown);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cooldown = MathHelper.clamp_int(tag.getInteger("SnapCooldown"), 0, 80);
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        if (Config.snapTraps && rand.nextInt(5) == 0) dropItem(SnapEgg.ITEM, 1);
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
