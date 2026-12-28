package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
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
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.FlightMotor;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.ModernSound;

public class Roe extends AlphaMob {

    private static final NavProfile AIR = NavProfile.of(Free.flyer());
    private static final int PURSUING = 21;
    private boolean summoned;
    static final Behavior<Roe> BRAIN = Behavior.builder(
        Nodes.parallel(
            "roe",
            ModernGoals.<Roe>targetSelector()
                .add(3, "hurt", m -> new TargetGoals.HurtBy<>(m, AIR, false))
                .add(
                    5,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, AIR, EntityPlayer.class, 10, false, false, e -> true))
                .add(
                    6,
                    "endermite",
                    m -> new TargetGoals.NearestAttackable<>(
                        m,
                        AIR,
                        EntityLivingBase.class,
                        10,
                        false,
                        false,
                        Roe::endermite))
                .build(),
            ModernGoals.<Roe>goalSelector()
                .add(1, "bite", m -> new MeleeAttackGoal<Roe>(m, AIR, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return mob instanceof Summon ? 1.44 : 1.69;
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<Roe>(m, AIR, .8, 20) {

                    @Override
                    protected Vec3 getPosition() {
                        return Vec3.createVectorHelper(mob.posX + offset(), mob.posY + offset(), mob.posZ + offset());
                    }

                    private double offset() {
                        return (mob.getRNG()
                            .nextFloat() * 2 - 1) * 16;
                    }
                })
                .add(4, "look", m -> new LookGoals.RandomLookAround<>(m, AIR))

                .build(),
            ModernGoals.<Roe>controls()))
        .motor(FlightMotor.of(FlightMotor.Profile.hovering(.4F, 10)))
        .build();

    public Roe(World world) {
        super(world);
        setSize(.6F, .6F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(PURSUING, (byte) 0);
    }

    public boolean pursuing() {
        return dataWatcher.getWatchableObjectByte(PURSUING) != 0;
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    protected boolean enabled() {
        return Config.roes;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.4);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return enabled() && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        return enabled() && !(this instanceof Summon)
            && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && OuterEnd.outer(worldObj, x, y, z, false)
            && validSpawn(x, y, z)
            && World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    private static boolean endermite(EntityLivingBase e) {
        String id = EntityList.getEntityString(e);
        return id != null && id.substring(Math.max(id.lastIndexOf('.'), id.lastIndexOf(':')) + 1)
            .equalsIgnoreCase("endermite");
    }

    @Override
    protected void dropFewItems(boolean hit, int looting) {
        dropItem(OuterEnd.RAW, 1);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.SILVERFISH_AMBIENT.id;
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
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        FlightMotor.travel(this);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.fall && super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!super.attackEntityAsMob(target)) return false;
        if (target instanceof EntityLivingBase e && rand.nextBoolean())
            e.addPotionEffect(new PotionEffect(Config.instabilityPotionId, 600));
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!isEntityAlive()) return;
        if (worldObj.isRemote) {
            if (rand.nextFloat() < .05F) FloreParticles.roe(this, false);
            return;
        }
        boolean hunting = getAttackTarget() != null;
        dataWatcher.updateObject(PURSUING, (byte) (hunting ? 1 : 0));
        if (hunting && !summoned && !(this instanceof Summon)) {
            summoned = true;
            // The upper bound is rolled again for each reinforcement.
            for (int i = 0; i < 1 + rand.nextInt(4); i++) {
                Summon ally = new Summon(worldObj);
                ally.setLocationAndAngles(
                    Math.floor(posX + rand.nextDouble() * 8 - 4) + .5,
                    Math.floor(posY + rand.nextDouble() * 4 - 2),
                    Math.floor(posZ + rand.nextDouble() * 8 - 4) + .5,
                    rand.nextFloat() * 360,
                    0);
                worldObj.spawnEntityInWorld(ally);
                worldObj.setEntityState(ally, (byte) 52);
            }
            playSound(ModernSound.ENDER_TELEPORT.id, 2, .7F);
        }
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        if (worldObj.getBlock(x, y, z)
            .getCollisionBoundingBoxFromPool(worldObj, x, y, z) != null) setPosition(posX, posY + 1, posZ);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Summoned", summoned);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        summoned = tag.getBoolean("Summoned");
    }

    public static final class Summon extends Roe {

        public Summon(World world) {
            super(world);
        }

        @Override
        public void handleHealthUpdate(byte state) {
            if (state == 52) FloreParticles.roe(this, true);
            else super.handleHealthUpdate(state);
        }
    }
}
