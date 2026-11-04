package industries.angelic.mobbackportone.bridge.mc.world.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.mobbackportone.bridge.annotation.ModernBase;
import industries.angelic.mobbackportone.bridge.mc.core.BlockPos;
import industries.angelic.mobbackportone.bridge.mc.network.syncher.SynchedEntityData;
import industries.angelic.mobbackportone.bridge.mc.sounds.SoundEvent;
import industries.angelic.mobbackportone.bridge.mc.util.RandomSource;
import industries.angelic.mobbackportone.bridge.mc.world.DifficultyInstance;
import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityDimensions;
import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityType;
import industries.angelic.mobbackportone.bridge.mc.world.entity.LivingEntityBridge;
import industries.angelic.mobbackportone.bridge.mc.world.entity.MobSpawnType;
import industries.angelic.mobbackportone.bridge.mc.world.entity.MobType;
import industries.angelic.mobbackportone.bridge.mc.world.entity.Pose;
import industries.angelic.mobbackportone.bridge.mc.world.entity.SpawnPlacements;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.Attributes;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.control.MoveControl;
import industries.angelic.mobbackportone.bridge.mc.world.level.block.state.BlockState;
import industries.angelic.mobbackportone.bridge.runtime.EntityTypes;
import industries.angelic.mobbackportone.bridge.runtime.LootTables;
import industries.angelic.mobbackportone.bridge.runtime.MissingBridgeException;
import industries.angelic.mobbackportone.bridge.runtime.ModernEntities;

/**
 * What converted 1.20 monsters extend. Each 1.7.10 entry point calls the matching 1.20 method under its SRG name,
 * whose default here falls back to 1.7.10, so a converted override and its {@code super} call behave as on 1.20.
 */
@ModernBase(value = "net/minecraft/world/entity/monster/Monster", entity = true)
public abstract class ModernMonster extends EntityMob {

    /** Below {@link SynchedEntityData#FIRST_ID}; bit 1: aggressive. */
    private static final int FLAGS_ID = SynchedEntityData.FIRST_ID - 1;

    // No initializers: entityInit runs from the super constructor, before field initializers would
    private SynchedEntityData synchedData;
    private boolean noAi;
    /** moveControl, which converted mobs may replace; 1.7.10's move helper still does the steering */
    public MoveControl f_21342_;

    public ModernMonster(EntityType<?> type, World world) {
        super(world);
        setSize(type.width, type.height);
        this.isImmuneToFire = type.fireImmune;
        if (!world.isRemote) this.m_8099_();
    }

    public EntityType<?> modernType() {
        return EntityTypes.forClass(getClass());
    }

    public SynchedEntityData synchedData() {
        if (synchedData == null) synchedData = new SynchedEntityData(getDataWatcher());
        return synchedData;
    }

    // Construction

    @Override
    protected void entityInit() {
        super.entityInit();
        getDataWatcher().addObject(FLAGS_ID, (byte) 0);
        this.m_8097_();
    }

    /** defineSynchedData() */
    protected void m_8097_() {}

    /** registerGoals() */
    protected void m_8099_() {}

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        ModernEntities.applyAttributes(this);
    }

    @Override
    protected boolean isAIEnabled() {
        return !noAi;
    }

    /** setNoAi(boolean) */
    public void m_21557_(boolean noAi) {
        this.noAi = noAi;
    }

    /** isNoAi() */
    public boolean m_21525_() {
        return noAi;
    }

    // Ticking and death

    // Converted overrides that reach an unbridged member stop there instead of crashing the game; MissingBridge logs
    // the gap once.

    @Override
    public void onEntityUpdate() {
        try {
            this.m_6075_();
        } catch (MissingBridgeException ignored) {}
    }

    /** baseTick() */
    public void m_6075_() {
        super.onEntityUpdate();
    }

    @Override
    protected void onDeathUpdate() {
        try {
            this.m_6153_();
        } catch (MissingBridgeException e) {
            if (deathTime >= 20) setDead();
        }
    }

    /** tickDeath() */
    protected void m_6153_() {
        super.onDeathUpdate();
    }

    /** The experience part of 1.7.10's death update, for converted code that calls dropExperience(). */
    public void dropExperienceNow() {
        if (worldObj.isRemote || !(recentlyHit > 0 || isPlayer())
            || !func_146066_aG()
            || !worldObj.getGameRules()
                .getGameRuleBooleanValue("doMobLoot")) {
            return;
        }
        int experience = getExperiencePoints(attackingPlayer);
        while (experience > 0) {
            int split = EntityXPOrb.getXPSplit(experience);
            experience -= split;
            worldObj.spawnEntityInWorld(new EntityXPOrb(worldObj, posX, posY, posZ, split));
        }
    }

    // Loot

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (!LootTables.drop(this, modernType().name, recentlyHit, looting)) super.dropFewItems(recentlyHit, looting);
    }

    // Combat

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        try {
            return this.m_6469_(source, amount);
        } catch (MissingBridgeException e) {
            return false;
        }
    }

    /** hurt(DamageSource, float) */
    public boolean m_6469_(DamageSource source, float amount) {
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        try {
            return this.m_7327_(target);
        } catch (MissingBridgeException e) {
            return false;
        }
    }

    /** doHurtTarget(Entity) */
    public boolean m_7327_(Entity target) {
        return super.attackEntityAsMob(target);
    }

    /** 1.20's armor attribute counts towards 1.7.10's armor value, which does the damage reduction. */
    @Override
    public int getTotalArmorValue() {
        IAttributeInstance armor = getEntityAttribute(Attributes.f_22284_.vanilla);
        int extra = armor == null ? 0 : (int) Math.round(armor.getAttributeValue());
        return Math.min(20, super.getTotalArmorValue() + extra);
    }

    /** isAggressive() */
    public boolean m_5912_() {
        return (getDataWatcher().getWatchableObjectByte(FLAGS_ID) & 1) != 0;
    }

    /** setAggressive(boolean) */
    public void m_21561_(boolean aggressive) {
        byte flags = getDataWatcher().getWatchableObjectByte(FLAGS_ID);
        getDataWatcher().updateObject(FLAGS_ID, (byte) (aggressive ? flags | 1 : flags & ~1));
    }

    /** getTarget() */
    public EntityLivingBase m_5448_() {
        return getAttackTarget();
    }

    /** setTarget(LivingEntity) */
    public void m_6710_(EntityLivingBase target) {
        setAttackTarget(target);
    }

    /** canAttack(LivingEntity) */
    public boolean m_6779_(EntityLivingBase target) {
        return LivingEntityBridge.canAttack(this, target);
    }

    // Spawning and saving

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        try {
            return this.m_6518_(worldObj, new DifficultyInstance(worldObj), MobSpawnType.NATURAL, data, null);
        } catch (MissingBridgeException e) {
            return data;
        }
    }

    /** finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData, CompoundTag) */
    public IEntityLivingData m_6518_(World world, DifficultyInstance difficulty, MobSpawnType reason,
        IEntityLivingData data, NBTTagCompound tag) {
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        this.m_7380_(tag);
    }

    /** addAdditionalSaveData(CompoundTag) */
    public void m_7380_(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        this.m_7378_(tag);
    }

    /** readAdditionalSaveData(CompoundTag) */
    public void m_7378_(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
    }

    // Looks and sounds

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return this.m_6336_().vanilla;
    }

    /** getMobType() */
    public MobType m_6336_() {
        return MobType.f_21640_;
    }

    /** getDimensions(Pose) */
    public EntityDimensions m_6972_(Pose pose) {
        EntityType<?> type = modernType();
        return EntityDimensions.m_20395_(type.width, type.height);
    }

    public void refreshDimensionsNow() {
        EntityDimensions dimensions = this.m_6972_(Pose.STANDING);
        if (dimensions.f_20377_ != width || dimensions.f_20378_ != height) {
            setSize(dimensions.f_20377_, dimensions.f_20378_);
        }
    }

    @Override
    protected String getLivingSound() {
        SoundEvent sound = this.m_7515_();
        return sound != null ? sound.vanillaName : super.getLivingSound();
    }

    /** getAmbientSound() */
    public SoundEvent m_7515_() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        SoundEvent sound = this.m_7975_(DamageSource.generic);
        return sound != null ? sound.vanillaName : super.getHurtSound();
    }

    /** getHurtSound(DamageSource) */
    public SoundEvent m_7975_(DamageSource source) {
        return null;
    }

    @Override
    protected String getDeathSound() {
        SoundEvent sound = this.m_5592_();
        return sound != null ? sound.vanillaName : super.getDeathSound();
    }

    /** getDeathSound() */
    public SoundEvent m_5592_() {
        return null;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        this.m_7355_(new BlockPos(x, y, z), new BlockState(block, worldObj.getBlockMetadata(x, y, z)));
    }

    /** playStepSound(BlockPos, BlockState) */
    public void m_7355_(BlockPos pos, BlockState state) {
        super.func_145780_a(pos.m_123341_(), pos.m_123342_(), pos.m_123343_(), state.block);
    }

    // Spawning rules

    /** The converted spawn rule decides when there is one, like SpawnPlacements in 1.20. */
    @Override
    public boolean getCanSpawnHere() {
        SpawnPlacements.SpawnPredicate predicate = SpawnPlacements.predicate(modernType());
        if (predicate == null) return super.getCanSpawnHere();
        BlockPos pos = new BlockPos(posX, boundingBox.minY, posZ);
        return predicate.m_217080_(modernType(), worldObj, MobSpawnType.NATURAL, pos, RandomSource.of(rand))
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    protected boolean canDespawn() {
        return this.m_6785_(0.0);
    }

    /** removeWhenFarAway(double) */
    public boolean m_6785_(double distanceToClosestPlayer) {
        return super.canDespawn();
    }

    // Environment

    @Override
    public boolean canBreatheUnderwater() {
        return this.m_6040_();
    }

    /** canBreatheUnderwater() */
    public boolean m_6040_() {
        return super.canBreatheUnderwater();
    }

    @Override
    public boolean isPushedByWater() {
        return this.m_6063_();
    }

    /** isPushedByFluid() */
    public boolean m_6063_() {
        return super.isPushedByWater();
    }
}
