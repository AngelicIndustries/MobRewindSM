package industries.angelic.mobrewindsm.common.grave;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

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
import industries.angelic.mobrewindsm.client.GraveParticles;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public class GraveConstruct extends LightEntities.Monster implements IBossDisplayData {

    public static final class Melee extends GraveConstruct {

        public Melee(World world) {
            super(world);
        }
    }

    public static final class Ranged extends GraveConstruct {

        public Ranged(World world) {
            super(world);
        }
    }

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    static Behavior<GraveConstruct> brain(double speed) {
        return Behavior.builder(
            Nodes.parallel(
                "construct",
                ModernGoals.<GraveConstruct>targetSelector()
                    .add(3, "hurt", p -> new TargetGoals.HurtBy<>(p, NAV, false))
                    .add(4, "player", p -> new TargetGoals.NearestAttackable<>(p, NAV, EntityPlayer.class, false))
                    .add(
                        5,
                        "creature",
                        p -> new TargetGoals.NearestAttackable<>(
                            p,
                            NAV,
                            EntityCreature.class,
                            10,
                            false,
                            GraveConstruct::enemy))
                    .build(),
                ModernGoals.<GraveConstruct>goalSelector()
                    .add(1, "follow", p -> new MeleeAttackGoal<GraveConstruct>(p, NAV, speed, false) {

                        @Override
                        protected void checkAndPerformAttack(EntityLivingBase target, double distance) {
                            if (mob.action() != Action.IDLE) lookControl().setLookAt(target, 180, 180);
                        }

                        @Override
                        protected double getAttackReachSqr(EntityLivingBase target) {
                            return 0;
                        }
                    })
                    .add(2, "roam", p -> new RandomStrollGoal<>(p, NAV, 1))
                    .add(6, "look", p -> new LookGoals.RandomLookAround<>(p, NAV))
                    .add(7, "float", p -> new FloatGoal<>(p, NAV))
                    .build(),
                ModernGoals.<GraveConstruct>controls()))
            .walk(WalkProfile.NATURAL)
            .fullDetail()
            .build();
    }

    public enum Action {
        IDLE,
        BIRTH,
        PUNCH,
        SHOOT,
        THUMP,
        SUMMON
    }

    private static final Action[] ACTIONS = Action.values();
    private static final int STATE = 20, START = 21, POWER = 22, VOLLEY = 23;
    private final boolean melee = this instanceof Melee, ranged = this instanceof Ranged;
    private int timer, elapsed, volleyTimer, volleyTick;
    private boolean summoned, scatter;
    private float meleeDamage, rangedDamage;

    public GraveConstruct(World world) {
        super(world);
        setSize(melee ? 1.6F : ranged ? 1 : 1.2F, secondPhase() ? 4 : 3);
        // Like Endorah, the renderer refreshes the boss bar even when the player looks away.
        ignoreFrustumCheck = true;
        experienceValue = secondPhase() ? 50 : 0;
        stepHeight = 1;
        if (secondPhase()) begin(Action.BIRTH);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(STATE, (byte) 0);
        dataWatcher.addObject(START, 0);
        dataWatcher.addObject(POWER, (byte) 0);
        dataWatcher.addObject(VOLLEY, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.2);
        getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(this instanceof Melee ? 200 : this instanceof Ranged ? 100 : 150);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(64);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public int getTotalArmorValue() {
        return melee ? 8 : 2;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    public boolean attackEntityAsMob(Entity victim) {
        return false;
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.WITHER.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.WITHER_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.WITHER.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound(ModernSound.GOLEM_STEP.id, .15F, 1);
    }

    static boolean enemy(Entity entity) {
        return entity instanceof EntityLivingBase living && living.isEntityAlive()
            && !(entity instanceof GraveConstruct)
            && !(entity instanceof GraveTotem)
            && !(entity instanceof GraveHazard)
            && !(entity instanceof EntityPlayer player && player.capabilities.disableDamage);
    }

    private boolean secondPhase() {
        return melee || ranged;
    }

    public boolean powered() {
        return dataWatcher.getWatchableObjectByte(POWER) != 0;
    }

    public boolean charging() {
        return dataWatcher.getWatchableObjectByte(VOLLEY) != 0;
    }

    public boolean showsShield() {
        return !ranged && powered();
    }

    public boolean showsCharge() {
        return charging() || action() == Action.SHOOT || action() == Action.BIRTH;
    }

    public Action action() {
        return ACTIONS[dataWatcher.getWatchableObjectByte(STATE)];
    }

    public int actionTime() {
        return (int) worldObj.getTotalWorldTime() - dataWatcher.getWatchableObjectInt(START);
    }

    private void begin(Action action) {
        elapsed = timer = 0;
        dataWatcher.updateObject(STATE, (byte) action.ordinal());
        dataWatcher.updateObject(START, (int) worldObj.getTotalWorldTime());
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.cactus || source == DamageSource.drown
            || melee && source.getSourceOfDamage() instanceof EntityArrow) return false;
        return super.attackEntityFrom(source, amount);
    }

    // Count only damage that passes the hurt cooldown. The killing hit must count before onDeath.
    @Override
    protected void damageEntity(DamageSource source, float amount) {
        boolean shot = source.isProjectile() || source == DamageSource.onFire
            || source == DamageSource.fallingBlock
            || source.isExplosion() && source.getEntity() instanceof EntityPlayer
            || "lightningBolt".equals(source.damageType);
        if (!secondPhase()) {
            if (shot) rangedDamage += amount;
            else meleeDamage += amount;
        } else if (ranged && !shot && source != DamageSource.outOfWorld) {
            amount *= .1F;
            playSound(ModernSound.SHIELD_BLOCK.id, 1, 1.8F);
        }
        super.damageEntity(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        if (dead) return;
        super.onDeath(source);
        if (!dead || worldObj.isRemote) return;
        for (GraveTotem totem : totems()) if (totem.belongsTo(this)) totem.setDead();
        if (secondPhase()) {
            TrawlerWorld.defeatConstruct(worldObj);
        } else {
            GraveConstruct next = rangedDamage > meleeDamage ? new Melee(worldObj) : new Ranged(worldObj);
            next.setLocationAndAngles(posX, posY, posZ, rotationYaw, rotationPitch);
            next.setAttackTarget(getAttackTarget());
            worldObj.spawnEntityInWorld(next);
            setDead();
        }
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        if (secondPhase()) dropItem(GraveRitual.FLESH, 6 + rand.nextInt(7));
    }

    private List<GraveTotem> totems() {
        return worldObj.getEntitiesWithinAABB(GraveTotem.class, boundingBox.expand(50, 50, 50));
    }

    private void refreshPower() {
        boolean active = false;
        for (GraveTotem totem : totems()) {
            if (totem.isEntityAlive() && totem.belongsTo(this)) {
                active = true;
                break;
            }
        }
        dataWatcher.updateObject(POWER, (byte) (active ? 1 : 0));
        if (!active) return;
        if (!ranged) addPotionEffect(new PotionEffect(Potion.resistance.id, melee ? 10 : 20, melee ? 5 : 2, true));
        if (secondPhase()) addPotionEffect(new PotionEffect(Potion.moveSpeed.id, melee ? 10 : 20, melee ? 0 : 1, true));
    }

    @Override
    public void onUpdate() {
        if (!Config.graveConstructs) {
            setDead();
            return;
        }
        super.onUpdate();
        if (!isEntityAlive()) return;
        if (worldObj.isRemote) {
            if (showsCharge()) GraveParticles.charge(this);
            return;
        }
        if (summoned && ticksExisted % 5 == 0) refreshPower();
        EntityLivingBase target = getAttackTarget();
        boolean hasTarget = enemy(target);
        double range = melee ? 5 : 4.5;
        boolean close = hasTarget && boundingBox.expand(range, range, range)
            .intersectsWith(target.boundingBox);
        int period = melee ? 80 : ranged ? 150 : 70;
        if (hasTarget) {
            if (ranged) volley(target, close);
            if (action() == Action.IDLE) {
                timer++;
                if (melee && timer >= 80) {
                    if (close) begin(rand.nextFloat() < .25F ? Action.PUNCH : Action.THUMP);
                    else if (rand.nextFloat() < .85F) begin(Action.PUNCH);
                } else if (!secondPhase() && timer == 60 && close) begin(Action.PUNCH);
                else if (!melee && timer >= period && !close) begin(Action.SHOOT);
                if (timer >= period) timer = 0;
            }
        }
        if (action() == Action.IDLE && !summoned && getHealth() <= getMaxHealth() * .5F) {
            summoned = true;
            begin(Action.SUMMON);
        }
        if (action() == Action.IDLE) return;
        elapsed++;
        switch (action()) {
            case BIRTH -> {
                hold();
                if (elapsed == 22) playSound(ModernSound.WITHER.id, 1, .4F);
                if (elapsed >= 30) begin(Action.IDLE);
            }
            case SUMMON -> {
                if (elapsed == 13) {
                    playSound(ModernSound.BELL.id, 3, .25F);
                    int offset = melee ? 24 : ranged ? 20 : 12;
                    for (int sign : new int[] { -1, 1 }) {
                        GraveTotem.place(this, offset * sign, 0);
                        if (secondPhase()) GraveTotem.place(this, 0, offset * sign);
                    }
                }
                if (elapsed >= 20) begin(Action.IDLE);
            }
            case THUMP -> {
                hold();
                if (elapsed == 1) playSound(ModernSound.WITHER.id, 1, .4F);
                if (elapsed == 18) {
                    strike(0, 8, 20, 20, true, null);
                    playSound(ModernSound.DEBRIS.id, 2, .4F);
                    impact();
                }
                if (elapsed >= 40) begin(Action.IDLE);
            }
            case PUNCH -> punch(hasTarget);
            case SHOOT -> {
                if (elapsed == (ranged ? 18 : 12) || elapsed == (ranged ? 40 : 24)) {
                    GraveHazard.launch(this, elapsed < 20);
                    playSound(ModernSound.WITHER_SHOOT.id, 1, ranged ? .5F : .6F);
                }
                if (elapsed >= (ranged ? 50 : 36)) finish(hasTarget && rand.nextFloat() < (ranged ? .5F : .3F));
            }
            default -> {}
        }
    }

    @Override
    public void handleHealthUpdate(byte status) {
        if (status == 41 || status == 42) GraveParticles.pulse(this, status == 41 ? 10 : 30);
        else super.handleHealthUpdate(status);
    }

    private void hold() {
        addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 10, true));
    }

    private void impact() {
        playSound(ModernSound.EXPLODE.id, 2, .5F);
        worldObj.setEntityState(this, (byte) 42);
    }

    private void finish(boolean chain) {
        if (chain && action() == Action.PUNCH)
            addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 26, melee ? 2 : 1, true));
        if (!chain) playSound(ModernSound.SPIT.id, 1, .5F);
        begin(chain ? action() : Action.IDLE);
    }

    Vec3 aim(double targetHeight) {
        EntityLivingBase target = getAttackTarget();
        if (!enemy(target)) return getLookVec();
        return Vec3
            .createVectorHelper(
                target.posX - posX,
                target.posY + target.height * targetHeight - posY - getEyeHeight(),
                target.posZ - posZ)
            .normalize();
    }

    private void punch(boolean hasTarget) {
        if (elapsed == 9 || elapsed == 18) {
            playSound(ModernSound.NETHER_WART_BREAK.id, 3, .5F);
            playSound(ModernSound.WEB_PULL.id, 2, .65F);
            Set<EntityLivingBase> struck = new HashSet<>();
            for (int i = 1; i <= (melee ? 4 : 3); i++) strike(i, 1, melee ? 5 : 4, 3, false, struck);
        }
        if (melee && elapsed == 35) {
            Vec3 look = aim(.75);
            for (int i = 1; i < 21; i += 2) GraveHazard.spike(this, posX + look.xCoord * i, posZ + look.zCoord * i);
            playSound(ModernSound.EXPLODE.id, 2, .65F);
        }
        if (melee && elapsed == 36) {
            strike(1, 3, 8, 4, false, null);
            impact();
        }
        if (elapsed >= (melee ? 47 : 26)) finish(hasTarget && rand.nextFloat() < .6F);
    }

    private void strike(int distance, double radius, float damage, float blocked, boolean slow,
        Set<EntityLivingBase> struck) {
        Vec3 aim = aim(.75);
        double x = posX + distance * aim.xCoord, y = posY + (slow ? 0 : 1) + distance * aim.yCoord,
            z = posZ + distance * aim.zCoord;
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x, y, z, x, y, z)
            .expand(radius, radius, radius);
        for (Object entry : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
            EntityLivingBase victim = (EntityLivingBase) entry;
            if (!enemy(victim) || struck != null && !struck.add(victim)) continue;
            if (slow) victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 2));
            else victim.addVelocity(aim.xCoord * .15, aim.yCoord * .1, aim.zCoord * .15);
            EntityPlayer blocking = victim instanceof EntityPlayer p && p.isBlocking() ? p : null;
            victim.attackEntityFrom(DamageSource.causeMobDamage(this), blocking == null ? damage : blocked);
            if (blocking != null && !slow && (!melee || radius == 3))
                BlockCooldown.interrupt(blocking, melee ? 180 : 120);
        }
    }

    private void volley(EntityLivingBase target, boolean close) {
        if (volleyTick == 0) {
            if (++volleyTimer < 40) return;
            volleyTimer = 0;
            if (!close && rand.nextFloat() >= .75F) return;
            scatter = close;
            dataWatcher.updateObject(VOLLEY, (byte) 1);
        }
        volleyTick++;
        if (volleyTick == 30 || !scatter && volleyTick > 30 && volleyTick % 10 == 0) {
            for (int i = 0; i < (scatter ? 10 : 1); i++) GraveBullet
                .fire(this, target, scatter ? 1.2F : 2, scatter ? 20 : 1.2F, scatter ? 5 : 4, scatter ? 10 : 0);
            playSound((scatter ? ModernSound.BLAZE_DEATH : ModernSound.BLAZE_SHOOT).id, scatter ? 1 : 2, 1.3F);
        }
        if (volleyTick >= (scatter ? 40 : 70)) {
            volleyTick = 0;
            dataWatcher.updateObject(VOLLEY, (byte) 0);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setFloat("DamageTakenRanged", rangedDamage);
        tag.setFloat("DamageTakenMelee", meleeDamage);
        tag.setBoolean("Summoned", summoned);
        tag.setByte("Action", (byte) action().ordinal());
        tag.setInteger("Elapsed", elapsed);
        tag.setInteger("AttackTimer", timer);
        tag.setInteger("VolleyTimer", volleyTimer);
        tag.setInteger("VolleyTick", volleyTick);
        tag.setBoolean("Scatter", scatter);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        rangedDamage = tag.getFloat("DamageTakenRanged");
        meleeDamage = tag.getFloat("DamageTakenMelee");
        summoned = tag.getBoolean("Summoned");
        if (tag.hasKey("Action")) {
            int state = tag.getByte("Action");
            Action saved = state >= 0 && state < ACTIONS.length ? ACTIONS[state] : Action.IDLE;
            boolean valid = switch (saved) {
                case BIRTH -> secondPhase();
                case THUMP -> melee;
                case PUNCH -> !ranged;
                case SHOOT -> !melee;
                default -> true;
            };
            begin(valid ? saved : Action.IDLE);
            elapsed = valid ? Math.max(0, tag.getInteger("Elapsed")) : 0;
            dataWatcher.updateObject(START, (int) worldObj.getTotalWorldTime() - elapsed);
        }
        timer = tag.getInteger("AttackTimer");
        volleyTimer = tag.getInteger("VolleyTimer");
        volleyTick = tag.getInteger("VolleyTick");
        scatter = tag.getBoolean("Scatter");
        dataWatcher.updateObject(VOLLEY, (byte) (volleyTick > 0 ? 1 : 0));
    }
}
