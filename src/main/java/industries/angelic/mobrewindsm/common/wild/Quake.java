package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenDesert;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Quake extends EntityTameable {

    private static final int STOMP = 21;
    private int timer, cooldown;
    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    static final Behavior<Quake> BRAIN = Behavior.builder(
        Nodes.parallel(
            "quake",
            ModernGoals.<Quake>targetSelector()
                .add(3, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, true))
                .build(),
            ModernGoals.<Quake>goalSelector()
                .add(1, "charge", m -> new MeleeAttackGoal<Quake>(m, NAV, 1, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 0;
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(4, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(5, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Quake>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public Quake(World world) {
        super(world);
        setSize(2.2F, 3.2F);
        stepHeight = 1.2F;
        experienceValue = 5;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(STOMP, 0);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return false;
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.RAVAGER_AMBIENT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.RAVAGER_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.RAVAGER_DEATH.id;
    }

    @Override
    protected void dropFewItems(boolean hit, int looting) {
        int bones = rand.nextInt(3);
        if (bones > 0) dropItem(Quakes.BONE, bones);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(80);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.15);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damage, float amount) {
        return damage != DamageSource.cactus && super.attackEntityFrom(damage, amount);
    }

    public static boolean desert(BiomeGenBase biome) {
        return biome instanceof BiomeGenDesert || biome.biomeID == 130 || Habitats.desert(biome);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return Config.quakes && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        return Config.quakes && worldObj.provider.dimensionId == 0
            && rand.nextFloat() < .15F
            && desert(Habitats.at(worldObj, x, y, z))
            && worldObj.canBlockSeeTheSky(x, y, z)
            && World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.cactus);
    }

    @Override
    public Quake createChild(EntityAgeable mate) {
        return new Quake(worldObj);
    }

    private boolean owner(EntityPlayer p) {
        return isTamed() && p.getUniqueID()
            .toString()
            .equals(func_152113_b());
    }

    @Override
    public boolean interact(EntityPlayer p) {
        ItemStack stack = p.getHeldItem();
        if (!Config.quakes || isTamed() && !owner(p)) return false;
        if (isBreedingItem(stack)) {
            if (isTamed() && getHealth() >= getMaxHealth()) return super.interact(p);
            if (worldObj.isRemote) return true;
            if (!p.capabilities.isCreativeMode && --stack.stackSize <= 0)
                p.inventory.setInventorySlotContents(p.inventory.currentItem, null);
            if (isTamed()) heal(4);
            else {
                boolean success = rand.nextInt(3) == 0;
                if (success) {
                    setTamed(true);
                    func_152115_b(
                        p.getUniqueID()
                            .toString());
                    setAttackTarget(null);
                    getNavigator().clearPathEntity();
                }
                func_110163_bv();
                worldObj.setEntityState(this, (byte) (success ? 7 : 6));
            }
            return true;
        }
        if (!owner(p) || riddenByEntity != null) return false;
        if (!worldObj.isRemote) p.mountEntity(this);
        return true;
    }

    @Override
    public double getMountedYOffset() {
        return super.getMountedYOffset() + .5;
    }

    @Override
    public boolean canBeSteered() {
        return riddenByEntity instanceof EntityPlayer p && owner(p);
    }

    @Override
    public void moveEntityWithHeading(float side, float forward) {
        if (!canBeSteered()) {
            super.moveEntityWithHeading(side, forward);
            return;
        }
        EntityPlayer rider = (EntityPlayer) riddenByEntity;
        prevRotationYaw = rotationYaw = rotationYawHead = renderYawOffset = rider.rotationYaw;
        rotationPitch = rider.rotationPitch * .5F;
        setRotation(rotationYaw, rotationPitch);
        setAIMoveSpeed((float) getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
        // A camera-relative forward press can arrive entirely on the strafe axis.
        if (stompTick() == 0) super.moveEntityWithHeading(rider.moveStrafing, rider.moveForward);
        else super.moveEntityWithHeading(0, 0);
    }

    public int stompTick() {
        return dataWatcher.getWatchableObjectInt(STOMP);
    }

    public int cooldown() {
        return cooldown;
    }

    public void requestStomp(EntityPlayer p) {
        if (!worldObj.isRemote && isEntityAlive()
            && p == riddenByEntity
            && owner(p)
            && cooldown == 0
            && stompTick() == 0) {
            cooldown = 200;
            start();
        }
    }

    private void start() {
        dataWatcher.updateObject(STOMP, 1);
        playSound(ModernSound.RAVAGER_AMBIENT.id, 2, .4F);
    }

    @Override
    public void onUpdate() {
        if (!Config.quakes && !worldObj.isRemote) {
            setDead();
            return;
        }
        super.onUpdate();
        if (!(worldObj instanceof WorldServer world) || !isEntityAlive()) return;
        if (ridingEntity instanceof EntityBoat || ridingEntity instanceof EntityMinecart) mountEntity(null);
        if (riddenByEntity != null) addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 3, false));
        if (cooldown > 0) cooldown--;
        if (++timer == 60 && riddenByEntity == null
            && stompTick() == 0
            && getAttackTarget() != null
            && area().intersectsWith(getAttackTarget().boundingBox)
            && rand.nextFloat() < .7F) {
            start();
            timer = 0;
            return;
        }
        if (timer >= 61) timer = 0;
        int tick = stompTick();
        if (tick == 0) return;
        tick++;
        if (tick >= 65) {
            dataWatcher.updateObject(STOMP, 0);
            timer = 0;
            return;
        }
        dataWatcher.updateObject(STOMP, tick);
        addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 10, false));
        if (tick == 47) playSound(ModernSound.RAVAGER_ROAR.id, 2, .4F);
        if (tick == 54) {
            for (Entity e : world.getEntitiesWithinAABBExcludingEntity(this, area().expand(2, 2, 2))) {
                if (e instanceof Quake || e instanceof EntityPlayer p && owner(p)) continue;
                e.attackEntityFrom(
                    DamageSource.causeMobDamage(this)
                        .setExplosion(),
                    14);
                if (e instanceof EntityLivingBase target)
                    target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, 4, false));
            }
            world.func_147487_a("largesmoke", posX, posY + .03, posZ, 50, 5, .03, 5, .02);
            playSound(ModernSound.DEBRIS.id, 2, .4F);
            playSound(ModernSound.EXPLODE.id, 1, .5F);
        }
    }

    private AxisAlignedBB area() {
        return AxisAlignedBB.getBoundingBox(posX - 4, posY - 4, posZ - 4, posX + 4, posY + 4, posZ + 4);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Stomp", stompTick());
        tag.setInteger("QuakeCooldown", cooldown);
        tag.setInteger("QuakeAttackTimer", timer);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        dataWatcher.updateObject(STOMP, tag.getInteger("Stomp"));
        cooldown = tag.getInteger("QuakeCooldown");
        timer = tag.getInteger("QuakeAttackTimer");
    }
}
