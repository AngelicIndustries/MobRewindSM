package industries.angelic.mobrewindsm.common.living;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class HealingFlesh extends LightEntities.Living {

    private int age;

    public HealingFlesh(World world) {
        super(world);
        setSize(.6F, .6F);
        isImmuneToFire = true;
    }

    static void scatter(EntityLivingBase target) {
        World world = target.worldObj;
        Vec3 dir = target.getLookVec();
        int count = 1 + world.rand.nextInt(3);
        for (int i = 0; i < count; i++) {
            HealingFlesh piece = new HealingFlesh(world);
            piece.setLocationAndAngles(
                target.posX,
                target.posY + target.height * .8,
                target.posZ,
                world.rand.nextFloat() * 360,
                0);
            piece.motionX = dir.xCoord * (world.rand.nextDouble() - .5) * .8;
            piece.motionZ = dir.zCoord * (world.rand.nextDouble() - .5) * .8;
            piece.motionY = dir.yCoord * (.4 + world.rand.nextDouble() * .4);
            world.spawnEntityInWorld(piece);
        }
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected void updateEntityActionState() {}

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!worldObj.isRemote) {
            if (!Config.semiLivingArmor) setDead();
            else if (++age >= 400) expire();
            else if (rand.nextFloat() < .02F && worldObj instanceof WorldServer world)
                world.func_147487_a("heart", posX, posY + .2, posZ, 2 + rand.nextInt(4), .1, .2, .1, .02);
        }
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (isDead || !Config.semiLivingArmor) return false;
        if (worldObj instanceof WorldServer world) {
            player.setHealth(player.getHealth() + 6);
            world.func_147487_a("heart", posX, posY + .2, posZ, 4, .1, .1, .1, .04);
            world.func_147487_a("heart", player.posX, player.posY + 1.6, player.posZ, 8, .1, .4, .1, .02);
            expire();
        }
        return true;
    }

    private void expire() {
        playSound(ModernSound.VINES.id, 2, .4F);
        worldObj.setEntityState(this, (byte) 41);
        setDead();
    }

    @Override
    public void handleHealthUpdate(byte status) {
        if (status == 41) industries.angelic.mobrewindsm.client.LivingModels.splat(this, .2, 6);
        else super.handleHealthUpdate(status);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("FleshAge", age);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        age = tag.getInteger("FleshAge");
    }
}
