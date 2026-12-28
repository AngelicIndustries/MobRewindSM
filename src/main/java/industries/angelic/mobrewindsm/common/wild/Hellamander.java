package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Hellamander extends HeavyMob {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    private static final int FLAGS = 23;
    private int heat, seeking, shoot;
    private long nextSearch;
    static final Behavior<Hellamander> BRAIN = Behavior.builder(
        Nodes.parallel(
            "hellamander",
            ModernGoals.<Hellamander>targetSelector()
                .add(4, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, true))
                .add(
                    5,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .add(
                    6,
                    "golem",
                    m -> new TargetGoals.NearestAttackable<>(
                        m,
                        NAV,
                        EntityIronGolem.class,
                        10,
                        false,
                        false,
                        e -> true))
                .build(),
            ModernGoals.<Hellamander>goalSelector()
                .add(0, "fire", m -> new RandomStrollGoal<Hellamander>(m, NAV, 1.6, 1, false) {

                    @Override
                    protected Vec3 getPosition() {
                        return mob.fire();
                    }

                    @Override
                    public boolean canContinueToUse() {
                        return !mob.ignited() && mob.seeking <= 100 && super.canContinueToUse();
                    }
                })
                .add(1, "bite", m -> new MeleeAttackGoal<Hellamander>(m, NAV, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 9;
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(3, "swim", m -> new RandomSwimmingGoal<>(m, NAV, 1, 40))
                .add(7, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(8, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Hellamander>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public Hellamander(World world) {
        super(world);
        setSize(2, 2);
        experienceValue = 20;
        isImmuneToFire = true;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(FLAGS, (byte) 0);
    }

    @Override
    protected boolean enabled() {
        return Config.hellamanders;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    public int getTotalArmorValue() {
        return 2;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(100, .22, 14);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(.5);
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.GENERIC_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.GENERIC_DEATH.id;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.inFire && source != DamageSource.drown && super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return Config.hellamanders && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        return Config.hellamanders && y > 30
            && y <= 40
            && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && Inferno.unlocked(worldObj)
            && World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    public boolean ignited() {
        return (dataWatcher.getWatchableObjectByte(FLAGS) & 1) != 0;
    }

    public boolean pursuing() {
        return (dataWatcher.getWatchableObjectByte(FLAGS) & 2) != 0;
    }

    public boolean swimming() {
        return (dataWatcher.getWatchableObjectByte(FLAGS) & 4) != 0;
    }

    void ignite() {
        heat = 240;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!(target instanceof EntityLivingBase e)) return false;
        if (!e.isImmuneToFire()) {
            e.addPotionEffect(new PotionEffect(Config.fireHexPotionId, 300, ignited() ? 1 : 0));
            if (ignited()) e.setFire(3);
        }
        return e.attackEntityFrom(DamageSource.causeMobDamage(this), 14);
    }

    private boolean hot(int x, int y, int z) {
        if (!worldObj.blockExists(x, y, z)) return false;
        Block block = worldObj.getBlock(x, y, z);
        return block == Blocks.fire || block.getMaterial() == Material.lava || block.getMaterial() == Material.fire;
    }

    private Vec3 fire() {
        long now = worldObj.getTotalWorldTime();
        if (ignited() || seeking > 100 || now < nextSearch) return null;
        nextSearch = now + 20;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        for (int dx = 5; dx >= -6; dx--) for (int dy = 1; dy >= -1; dy--) for (int dz = 5; dz >= -6; dz--)
            if (hot(x + dx, y + dy, z + dz)) return Vec3.createVectorHelper(posX + dx, posY + dy, posZ + dz);
        return null;
    }

    private boolean nearHeat(int x, int y, int z) {
        for (int dx = -2; dx < 2; dx++) for (int dy = -2; dy < 2; dy++)
            for (int dz = -2; dz < 2; dz++) if (hot(x + dx, y + dy, z + dz)) return true;
        return false;
    }

    private void temperature(EntityLivingBase target) {
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        boolean lava = handleLavaMovement();
        if (lava) addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 5, 4, true));
        if ((ticksExisted + getEntityId()) % 5 == 0 && nearHeat(x, y, z)) ignite();
        if (heat > 0) heat--;
        boolean lit = heat > 0;
        seeking = lit ? 0 : (seeking + 1) % 300;
        if (lit != ignited() && worldObj instanceof WorldServer server) {
            server.func_147487_a(lit ? "flame" : "largesmoke", posX, posY, posZ, 16, .5, .5, .5, .05);
            sound(lit ? ModernSound.BLAZE_SHOOT : ModernSound.EXTINGUISH, .85F, .5F);
        }
        dataWatcher
            .updateObject(FLAGS, (byte) ((lit ? 1 : 0) | (target != null ? 2 : 0) | (lava || isInWater() ? 4 : 0)));
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        boolean water = isInWater();
        super.moveEntityWithHeading(strafe, forward);
        if (water) {
            motionX *= 1.2;
            motionZ *= 1.2;
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote && action() == Action.BREATH && rand.nextFloat() < .8F) FloreParticles.sear(this, 2);
    }

    @Override
    protected void combat(EntityLivingBase target) {
        temperature(target);
        if (++cycle >= 100) {
            cycle = 0;
            if (ignited() && action() == Action.IDLE && near(target, 8)) begin(Action.BREATH);
        }
        if (action() != Action.BREATH) return;
        int tick = elapsed() + 1;
        if (target == null || tick >= 120) {
            begin(Action.IDLE);
            cycle = 0;
            shoot = 0;
            return;
        }
        faceEntity(target, 180, 180);
        addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 9, true));
        if (++shoot == 2 && tick >= 52 && tick < 108) {
            worldObj.spawnEntityInWorld(new FireBreath(this, aim(target)));
            sound(ModernSound.BLAZE_SHOOT, .5F, .3F);
            shoot = 0;
        }
        if (shoot > 2) shoot = 0;
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        dropItem(Inferno.SKIN, 1 + rand.nextInt(2));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Heat", heat);
        tag.setInteger("Seeking", seeking);
        tag.setInteger("Shoot", shoot);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        heat = tag.getInteger("Heat");
        seeking = tag.getInteger("Seeking");
        shoot = tag.getInteger("Shoot");
        dataWatcher.updateObject(FLAGS, (byte) (heat > 0 ? 1 : 0));
    }
}
