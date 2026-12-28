package industries.angelic.mobrewindsm.common.trawler;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.anextratouch.handlers.client.camera.ScreenShakeManager;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.Achievements;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Trawler extends EntityMob {

    public enum Phase {
        ROAM,
        WINDUP,
        CHARGE,
        SWALLOWED
    }

    private static final Phase[] PHASES = Phase.values();
    private static final int STATE = 20;
    private static final byte QUAKE = 81;
    private int elapsed, period;

    public Trawler(World world) {
        super(world);
        setSize(3.2F, 2.4F);
        stepHeight = 1;
        experienceValue = 20;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(STATE, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(160);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(8);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.14);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
    }

    @Override
    public int getTotalArmorValue() {
        return super.getTotalArmorValue() + 4;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return source != DamageSource.cactus && super.attackEntityFrom(source, damage);
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        if (Config.trawlerShells) dropItem(TrawlerItems.SHELL, 1 + rand.nextInt(2));
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.RAVAGER_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.RAVAGER_DEATH.id;
    }

    private AxisAlignedBB around(double d) {
        return AxisAlignedBB.getBoundingBox(posX - d, posY - d, posZ - d, posX + d, posY + d, posZ + d);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return Config.trawlers && SpawnRules.accepts(this);
        return Config.trawlers && posY > 60
            && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && TrawlerWorld.unlocked(worldObj)
            && worldObj.getEntitiesWithinAABB(Trawler.class, around(60))
                .isEmpty()
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    public Phase phase() {
        return PHASES[dataWatcher.getWatchableObjectInt(STATE) & 3];
    }

    public int phaseTicks() {
        // World time keeps the clip in sync when a client starts tracking an attack halfway through.
        // A client behind the server by one tick must not jump to the end of a clip.
        int delta = ((int) worldObj.getTotalWorldTime() << 2) - dataWatcher.getWatchableObjectInt(STATE);
        return Math.max(0, (delta + 3) >> 2);
    }

    private void begin(Phase phase, int age) {
        elapsed = age;
        dataWatcher.updateObject(STATE, ((int) (worldObj.getTotalWorldTime() - age) << 2) | phase.ordinal());
    }

    boolean stopped() {
        return phase() == Phase.WINDUP || phase() == Phase.SWALLOWED;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("TrawlerPhase", phase().ordinal());
        tag.setInteger("TrawlerElapsed", elapsed);
        tag.setInteger("TrawlerPeriod", period);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        period = tag.getInteger("TrawlerPeriod");
        begin(PHASES[tag.getInteger("TrawlerPhase") & 3], tag.getInteger("TrawlerElapsed"));
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !Config.trawlers) {
            setDead();
            return;
        }
        super.onUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (phase() == Phase.SWALLOWED) {
            if (++elapsed >= 60) detonate();
            return;
        }
        EntityLivingBase target = getAttackTarget();
        if (phase() == Phase.ROAM) {
            if (++period < 100) return;
            period = 0;
            if (target == null || !target.isEntityAlive() || !around(16).intersectsWith(target.boundingBox)) return;
            begin(Phase.WINDUP, 1);
            addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 105, 10, true));
            playSound(ModernSound.RAVAGER_AMBIENT.id, 2, .35F);
            return;
        }
        if (target == null || !target.isEntityAlive()) {
            begin(Phase.ROAM, 0);
            return;
        }
        if (phase() == Phase.WINDUP) {
            if (++elapsed == 105) playSound(ModernSound.RAVAGER_ROAR.id, 2, .35F);
            if (elapsed <= 105) return;
            begin(Phase.CHARGE, 0);
        }
        addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 5, 6, true));
        if (elapsed % 5 == 0) worldObj.setEntityState(this, QUAKE);
        collide(target);
        if (phase() == Phase.CHARGE && ++elapsed >= 120) begin(Phase.ROAM, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte status) {
        if (status != QUAKE) super.handleHealthUpdate(status);
        else if (Config.cameraShakes && Loader.isModLoaded("anextratouch")) quake();
    }

    @SideOnly(Side.CLIENT)
    @Optional.Method(modid = "anextratouch")
    private void quake() {
        if (!industries.angelic.anextratouch.Config.cameraOverhaulEnabled
            || !industries.angelic.anextratouch.Config.cameraSoundShakesEnabled) return;
        ScreenShakeManager.Slot slot = ScreenShakeManager.createDirect();
        slot.position.set(posX, posY, posZ);
        slot.radius = 15;
        slot.lengthInSeconds = .25F;
        slot.trauma = .36F;
        slot.frequency = 1;
    }

    private void collide(EntityLivingBase target) {
        WorldServer world = (WorldServer) worldObj;
        List<Entity> nearby = world.getEntitiesWithinAABBExcludingEntity(this, around(2.5));
        nearby.sort(java.util.Comparator.comparingDouble(this::getDistanceSqToEntity));
        Vec3 look = getLookVec();
        for (Entity e : nearby) {
            if (e.isDead || e instanceof EntityItem || e instanceof Trawler) continue;
            if (e instanceof EntityTNTPrimed) {
                e.setDead();
                begin(Phase.SWALLOWED, 0);
                getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0);
                playSound(ModernSound.RAVAGER_AMBIENT.id, 2, .15F);
                return;
            }
            if (e == target) {
                EntityPlayer blocking = target instanceof EntityPlayer player && player.isBlocking() ? player : null;
                target.attackEntityFrom(DamageSource.causeMobDamage(this), blocking != null ? 20 : 38);
                if (blocking != null) BlockCooldown.interrupt(blocking);
                swingItem();
                begin(Phase.ROAM, 0);
                playSound(ModernSound.NETHER_WART_BREAK.id, 2, .2F);
            } else e.attackEntityFrom(DamageSource.causeMobDamage(this), 6);
            e.addVelocity(look.xCoord * .1, look.yCoord * .05, look.zCoord * .1);
        }
        world.func_147487_a("explode", posX, posY + 2, posZ, 1 + rand.nextInt(2), 1.2, 1.2, 1.2, .05);
    }

    private void detonate() {
        WorldServer world = (WorldServer) worldObj;
        world.func_147487_a("largeexplode", posX, posY, posZ, 20, .35, .3, .35, .02);
        world.func_147487_a("largesmoke", posX, posY, posZ, 40, 1, 1, 1, .08);
        playSound(ModernSound.EXPLODE.id, 2.5F, .6F);
        playSound(ModernSound.WART_BLOCK_BREAK.id, 2.5F, .6F);
        attackEntityFrom(DamageSource.generic, 1000);
        for (EntityPlayer player : world.getEntitiesWithinAABB(EntityPlayer.class, around(50)))
            Achievements.award(player, Achievements.GRAB);
    }
}
