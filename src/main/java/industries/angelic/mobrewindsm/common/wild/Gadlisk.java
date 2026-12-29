package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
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
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.WingSpace;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public final class Gadlisk extends AlphaMob {

    private static final NavProfile AIR = NavProfile.of(Free.flyer());
    private static final int PURSUING = 21;
    private int cloudTimer;
    static final Behavior<Gadlisk> BRAIN = Behavior.builder(
        Nodes.parallel(
            "gadlisk",
            ModernGoals.<Gadlisk>targetSelector()
                .add(2, "hurt", m -> new TargetGoals.HurtBy<>(m, AIR, false))
                .add(
                    6,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, AIR, EntityPlayer.class, 10, false, false, e -> true))
                .add(
                    7,
                    "villager",
                    m -> new TargetGoals.NearestAttackable<>(m, AIR, EntityVillager.class, 10, false, false, e -> true))
                .build(),
            ModernGoals.<Gadlisk>goalSelector()
                .add(1, "bite", m -> new MeleeAttackGoal<Gadlisk>(m, AIR, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 1.44;
                    }
                })
                .add(3, "roam", m -> new RandomStrollGoal<Gadlisk>(m, AIR, .7, 20) {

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
                .add(5, "float", m -> new FloatGoal<>(m, AIR))
                .build(),
            ModernGoals.<Gadlisk>controls()))
        .motor(FlightMotor.of(FlightMotor.Profile.hovering(.4F, 10)))
        .build();

    public Gadlisk(World world) {
        super(world);
        setSize(.6F, 1);
        experienceValue = 0;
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
        return Config.gadlisks;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    public int getTotalArmorValue() {
        return 2;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.4);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6);
    }

    @Override
    protected boolean validSpawn(int x, int y, int z) {
        return eligible(worldObj, x, y, z);
    }

    static boolean eligible(World world, int x, int y, int z) {
        return WildMobs.modernHeight(world, y) >= 64 && TrawlerWorld.unlocked(world)
            && swamp(Habitats.at(world, x, y, z), WildMobs.biome(world, x, y, z));
    }

    static boolean swamp(BiomeGenBase biome, String key) {
        return biome == BiomeGenBase.swampland || "Murky Marshlands".equals(biome.biomeName)
            || key.equals("minecraft:swamp")
            || key.endsWith("/murky_marshlands");
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.BEE_LOOP.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.BEE_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.BEE_DEATH.id;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        WingSpace.travel(this);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.fall && super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!super.attackEntityAsMob(target)) return false;
        if (target instanceof EntityLivingBase e && rand.nextBoolean())
            e.addPotionEffect(new PotionEffect(Config.contagionPotionId, 300));
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        dataWatcher.updateObject(PURSUING, (byte) (getAttackTarget() == null ? 0 : 1));
        if (ticksExisted % 5 == 0) {
            removePotionEffect(Config.contagionPotionId);
            removePotionEffect(Potion.poison.id);
        }
        if (++cloudTimer >= 200) {
            cloudTimer = 0;
            if (rand.nextFloat() < .25F) {
                GadCloud cloud = new GadCloud(worldObj);
                cloud.setLocationAndAngles(posX, posY, posZ, 0, 0);
                worldObj.spawnEntityInWorld(cloud);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("CloudTimer", cloudTimer);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cloudTimer = tag.getInteger("CloudTimer");
    }
}
