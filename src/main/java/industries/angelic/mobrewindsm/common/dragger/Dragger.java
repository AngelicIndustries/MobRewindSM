package industries.angelic.mobrewindsm.common.dragger;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.DraggerWeb;
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.TrawlerItems;

public final class Dragger extends AlphaMob implements GeoEntity {

    private static final int WEB = 21, PURSUING = 22;
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private int cycle, dragTicks;

    public Dragger(World world) {
        super(world);
        setSize(.8F, 1.8F);
        stepHeight = .8F;
    }

    @Override
    protected boolean enabled() {
        return Config.draggers;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20 * multiplier);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.25 * speed);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3 * multiplier);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(WEB, -1);
        dataWatcher.addObject(PURSUING, (byte) 0);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    public void setInWeb() {}

    @Override
    public void moveFlying(float strafe, float forward, float friction) {
        super.moveFlying(strafe, forward, isInWater() ? friction * 3 : friction);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!isEntityAlive()) return;
        if (worldObj.isRemote) {
            Entity victim = worldObj.getEntityByID(dataWatcher.getWatchableObjectInt(WEB));
            if (victim != null) DraggerWeb.link(this, victim);
            return;
        }
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        if (worldObj.getBlock(x, y, z) == Blocks.web || worldObj.getBlock(x, y + 1, z) == Blocks.web)
            addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 2, 3, true));
        EntityLivingBase target = getAttackTarget();
        dataWatcher.updateObject(PURSUING, (byte) (target == null ? 0 : 1));
        boolean near = target != null && target.isEntityAlive()
            && target.boundingBox.intersectsWith(
                net.minecraft.util.AxisAlignedBB
                    .getBoundingBox(posX - 10, posY - 10, posZ - 10, posX + 10, posY + 10, posZ + 10));
        cycle = (cycle + 1) % 200;
        if (cycle == 0 && near && rand.nextDouble() < .65) dragTicks = 100;
        if (!near) dragTicks = 0;
        boolean linked = dragTicks > 0 && clear(target);
        dataWatcher.updateObject(WEB, linked ? target.getEntityId() : -1);
        if (dragTicks == 0) return;
        dragTicks--;
        addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 20, 10, true));
        if (!linked) return;
        if (cycle % 10 != 1) return;
        Vec3 direction = Vec3
            .createVectorHelper(target.posX - posX, target.posY - posY - getEyeHeight(), target.posZ - posZ)
            .normalize();
        target.attackEntityFrom(new EntityDamageSource("mobrewindsm.dragger_web", this), .01F);
        double force = alpha() ? 2.6 : 1.8;
        target.motionX = -direction.xCoord * force;
        target.motionY = direction.yCoord * (alpha() ? .3 : .2);
        target.motionZ = -direction.zCoord * force;
        target.velocityChanged = true;
        playSound(ModernSound.WEB_PULL.id, 1.2F, 1.8F);
    }

    private boolean clear(EntityLivingBase target) {
        Vec3 eyes = Vec3.createVectorHelper(posX, posY + getEyeHeight(), posZ);
        Vec3 delta = Vec3.createVectorHelper(target.posX - posX, target.posY - eyes.yCoord, target.posZ - posZ);
        double t = Math.min(1, 5 / Math.max(1E-5, delta.lengthVector()));
        MovingObjectPosition hit = worldObj
            .rayTraceBlocks(eyes, eyes.addVector(delta.xCoord * t, delta.yCoord * t, delta.zCoord * t));
        return hit == null || !worldObj.getBlock(hit.blockX, hit.blockY, hit.blockZ)
            .isNormalCube();
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        triggerAnim("melee", "attack");
        return super.attackEntityAsMob(target);
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        if (Config.draggerSilk) dropItem(TrawlerItems.SILK, 1 + rand.nextInt(3));
        if (rand.nextInt(4) == 0) dropItem(Items.spider_eye, 1 + rand.nextInt(2));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("DraggerAttackTimer", cycle);
        tag.setInteger("DraggerPull", dragTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cycle = MathHelper.clamp_int(tag.getInteger("DraggerAttackTimer"), 0, 199);
        dragTicks = MathHelper.clamp_int(tag.getInteger("DraggerPull"), 0, 100);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.SPIDER_AMBIENT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.SPIDER_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.SPIDER_DEATH.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound(ModernSound.SPIDER_STEP.id, .15F, 1);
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
            walk = RawAnimation.begin()
                .thenLoop("walk"),
            drag = RawAnimation.begin()
                .thenLoop("dragging");
        controllers.add(
            new AnimationController<Dragger>(
                "movement",
                4,
                test -> test.setAndContinue(
                    dataWatcher.getWatchableObjectInt(WEB) >= 0 ? drag
                        : !test.isMoving() ? idle : dataWatcher.getWatchableObjectByte(PURSUING) != 0 ? run : walk)));
        controllers.add(
            new AnimationController<Dragger>("melee", 4, test -> PlayState.STOP).triggerableAnim(
                "attack",
                RawAnimation.begin()
                    .thenPlay("attack")));
    }
}
