package industries.angelic.mobrewindsm.common.wild;

import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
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
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.client.LivingModels;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Crimlin extends HeavyMob {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    private static final int FLAGS = 23;
    static final Behavior<Crimlin> BRAIN = Behavior.builder(
        Nodes.parallel(
            "crimlin",
            ModernGoals.<Crimlin>targetSelector()
                .add(4, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .add(
                    6,
                    "brute",
                    m -> new TargetGoals.NearestAttackable<>(
                        m,
                        NAV,
                        EntityLivingBase.class,
                        10,
                        false,
                        false,
                        e -> piglin(e) == 2))
                .add(
                    7,
                    "piglin",
                    m -> new TargetGoals.NearestAttackable<>(
                        m,
                        NAV,
                        EntityLivingBase.class,
                        10,
                        false,
                        false,
                        e -> piglin(e) == 1))
                .add(
                    8,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .build(),
            ModernGoals.<Crimlin>goalSelector()
                .add(1, "claws", m -> new MeleeAttackGoal<Crimlin>(m, NAV, 1.4, false) {

                    @Override
                    public boolean canUse() {
                        return mob.claws() && super.canUse();
                    }

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 6.25;
                    }
                })
                .add(2, "sword", m -> new MeleeAttackGoal<Crimlin>(m, NAV, 1.1, false) {

                    @Override
                    public boolean canUse() {
                        return !mob.claws() && super.canUse();
                    }

                    @Override
                    public boolean canContinueToUse() {
                        return !mob.claws() && super.canContinueToUse();
                    }

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 0;
                    }
                })
                .add(3, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(5, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .build(),
            ModernGoals.<Crimlin>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public Crimlin(World world) {
        super(world);
        setSize(.8F, 2.8F);
        experienceValue = 6;
        isImmuneToFire = true;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(FLAGS, (byte) 0);
    }

    @Override
    protected boolean enabled() {
        return Config.crimlins;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    public int getTotalArmorValue() {
        return 4;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(80, .3, 16);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(.25);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.HOGLIN_AMBIENT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.HOGLIN_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.HOGLIN_DEATH.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        sound(ModernSound.HOGLIN_STEP, .15F, 1);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.inFire && super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return Config.crimlins && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), z = MathHelper.floor_double(posZ),
            y = MathHelper.floor_double(boundingBox.minY);
        return Config.crimlins && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && Inferno.unlocked(worldObj)
            && Inferno.crimson(worldObj, x, y, z)
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    private static int piglin(EntityLivingBase e) {
        String name = EntityList.getEntityString(e);
        if (name == null) return 0;
        String path = name.substring(Math.max(name.lastIndexOf('.'), name.lastIndexOf(':')) + 1);
        if (path.equalsIgnoreCase("piglin")) return 1;
        return path.equalsIgnoreCase("piglin_brute") || path.equalsIgnoreCase("piglinbrute") ? 2 : 0;
    }

    @Override
    public void onKillEntity(EntityLivingBase victim) {
        super.onKillEntity(victim);
        if (worldObj.isRemote || piglin(victim) == 0) return;
        addPotionEffect(new PotionEffect(Potion.regeneration.id, 60, 4));
        sound(ModernSound.PIGLIN_ADMIRE, 2, .5F);
        worldObj.setEntityState(this, (byte) 60);
    }

    public boolean claws() {
        return (dataWatcher.getWatchableObjectByte(FLAGS) & 1) != 0;
    }

    public boolean pursuing() {
        return (dataWatcher.getWatchableObjectByte(FLAGS) & 2) != 0;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!claws() || !(target instanceof EntityLivingBase e)) return false;
        if (!e.attackEntityFrom(DamageSource.causeMobDamage(this), 16)) return false;
        if (rand.nextBoolean()) e.addPotionEffect(new PotionEffect(Config.hemorrhagePotionId, 200));
        return true;
    }

    @Override
    protected void combat(EntityLivingBase target) {
        boolean phase = claws();
        if (!phase && getHealth() <= getMaxHealth() * .5F) {
            phase = true;
            sound(ModernSound.PIGLIN_RAGE, 2, .4F);
            if (rand.nextBoolean()) entityDropItem(new net.minecraft.item.ItemStack(Inferno.SHRED), 2);
        }
        dataWatcher.updateObject(FLAGS, (byte) ((phase ? 1 : 0) | (target == null ? 0 : 2)));
        if (++cycle >= 40) {
            cycle = 0;
            if (!phase && action() == Action.IDLE && near(target, 3.5)) begin(Action.STRIKE);
        }
        if (action() != Action.STRIKE) return;
        int tick = elapsed() + 1;
        if (tick >= 20 || target == null) {
            cycle = 0;
            begin(Action.IDLE);
            return;
        }
        faceEntity(target, 180, 180);
        if (tick != 14) return;
        Vec3 dir = aim(target);
        Set<EntityLivingBase> targets = new LinkedHashSet<>();
        for (int i = 0; i < 3; i++) {
            double dist = 1 + i * 1.2;
            for (int shift = 0; shift <= 2; shift += 2) targets.addAll(
                worldObj.getEntitiesWithinAABB(
                    EntityLivingBase.class,
                    box(1.25)
                        .offset(dir.xCoord * dist + shift, dir.yCoord * dist + 1 + shift, dir.zCoord * dist + shift)));
        }
        for (EntityLivingBase victim : targets) {
            if (victim instanceof Crimlin || !victim.isEntityAlive()) continue;
            victim.attackEntityFrom(DamageSource.causeMobDamage(this), 26);
            victim.addPotionEffect(new PotionEffect(Config.hemorrhagePotionId, 200, 1));
        }
        sound(ModernSound.WEB_PULL, 1.5F, .75F);
        sound(ModernSound.NETHER_WART_BREAK, 2, .75F);
        worldObj.setEntityState(this, (byte) 61);
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == 60) LivingModels.splat(this, 2.4, 16);
        else if (state == 61) FloreParticles.shred(this);
        else super.handleHealthUpdate(state);
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        dropItem(Inferno.SHRED, 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Claws", claws());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        dataWatcher.updateObject(FLAGS, (byte) (tag.getBoolean("Claws") ? 1 : 0));
    }
}
