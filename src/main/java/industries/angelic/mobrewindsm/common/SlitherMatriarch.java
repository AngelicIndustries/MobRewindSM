package industries.angelic.mobrewindsm.common;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.mobrewindsm.Config;

public final class SlitherMatriarch extends Slither {

    private int cooldown, action;

    public SlitherMatriarch(World world) {
        super(world);
        setSize(1.1F, .9F);
        experienceValue = 5;
        stepHeight = 1.6F;
    }

    @Override
    protected void onBite(Entity victim) {
        strengthen(this);
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(
            victim.posX - 5,
            victim.posY - 5,
            victim.posZ - 5,
            victim.posX + 5,
            victim.posY + 5,
            victim.posZ + 5);
        for (Slither mob : worldObj.getEntitiesWithinAABB(Slither.class, area)) {
            if (!(mob instanceof SlitherMatriarch)) strengthen(mob);
        }
    }

    private static void strengthen(Slither mob) {
        mob.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 60));
    }

    @Override
    boolean summoning() {
        return action != 0;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (ridingEntity instanceof EntityBoat || ridingEntity instanceof EntityMinecart) mountEntity(null);
        if (!summoning()) {
            if (++cooldown < 140) return;
            cooldown = 0;
            EntityLivingBase target = getAttackTarget();
            if (target == null || !target.isEntityAlive()
                || !target.boundingBox.intersectsWith(
                    AxisAlignedBB.getBoundingBox(posX - 8, posY - 8, posZ - 8, posX + 8, posY + 8, posZ + 8))
                || rand.nextDouble() >= .45) return;
        }
        ++action;
        if (action == 1) {
            triggerAnim("action", "summon");
            playSound(ModernSound.SILVERFISH_DEATH.id, 2.4F, .4F);
        }
        if (action == 11 || action == 21) playSound(ModernSound.SILVERFISH_DEATH.id, 2.4F, action == 11 ? .5F : .6F);
        if (action == 30) {
            int count = 2 + rand.nextInt(2);
            for (int i = 0; i < count; i++) spawnChild(true);
            ((WorldServer) worldObj)
                .func_147487_a("happyVillager", posX, posY, posZ, 10 + rand.nextInt(10), .5, .1, .5, .02);
        }
        if (action >= 60) action = 0;
        else addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 10, true));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("SummonCooldown", cooldown);
        tag.setInteger("SummonTick", action);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cooldown = tag.getInteger("SummonCooldown");
        action = tag.getInteger("SummonTick");
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        if (Config.leechingGland) dropItem(SlitherItems.GLAND, 1 + rand.nextInt(2));
    }
}
