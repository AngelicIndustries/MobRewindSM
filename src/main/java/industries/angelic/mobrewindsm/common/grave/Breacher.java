package industries.angelic.mobrewindsm.common.grave;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary;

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
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;

public final class Breacher extends AlphaMob {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    public static final Behavior<Breacher> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "breacher",
            ModernGoals.<Breacher>targetSelector()
                .add(4, "hurt", p -> new TargetGoals.HurtBy<>(p, NAV, false))
                .add(6, "player", p -> new TargetGoals.NearestAttackable<>(p, NAV, EntityPlayer.class, false))
                .build(),
            ModernGoals.<Breacher>goalSelector()
                .add(1, "break", p -> new MeleeAttackGoal<Breacher>(p, NAV, 1.2, true) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return mob.cooldown == 0 ? 16 : 0;
                    }
                })
                .add(3, "roam", p -> new RandomStrollGoal<>(p, NAV, 1))
                .add(5, "look", p -> new LookGoals.RandomLookAround<>(p, NAV))
                .build(),
            ModernGoals.<Breacher>controls()))
        .walk(WalkProfile.NATURAL)
        .fullDetail()
        .build();

    private int cooldown;
    private boolean rider;

    public Breacher(World world) {
        super(world);
        setSize(1.2F, 1.8F);
        stepHeight = .6F;
    }

    @Override
    protected boolean enabled() {
        return Config.breachers;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40 * multiplier);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.26 * speed);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5 * multiplier);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        rider = rand.nextFloat() < (alpha() ? .075F : .025F);
        return data;
    }

    private void mountSkeleton() {
        rider = false;
        boolean cold = BiomeDictionary.isBiomeOfType(
            worldObj.getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ)),
            BiomeDictionary.Type.COLD);
        Entity stray = cold && EntityList.stringToClassMapping.containsKey("etfuturum.stray")
            ? EntityList.createEntityByName("etfuturum.stray", worldObj)
            : null;
        EntityLiving skeleton = stray instanceof EntityLiving living ? living : new EntitySkeleton(worldObj);
        skeleton.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
        skeleton.onSpawnWithEgg(null);
        if (worldObj.spawnEntityInWorld(skeleton)) skeleton.mountEntity(this);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(21, (byte) 0);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!isEntityAlive()) return;
        if (worldObj.isRemote) {
            if (dataWatcher.getWatchableObjectByte(21) != 0) worldObj.spawnParticle(
                "explode",
                posX + rand.nextGaussian() * .4,
                posY + rand.nextGaussian() * .4,
                posZ + rand.nextGaussian() * .4,
                0,
                0,
                0);
            return;
        }
        if (rider) mountSkeleton();
        if (cooldown > 0 && --cooldown == 0) dataWatcher.updateObject(21, (byte) 0);
    }

    @Override
    public boolean attackEntityAsMob(Entity victim) {
        if (cooldown > 0 || worldObj.isRemote) return false;
        cooldown = 60;
        dataWatcher.updateObject(21, (byte) 1);
        Vec3 dir = Vec3.createVectorHelper(victim.posX - posX, victim.posY - posY - getEyeHeight(), victim.posZ - posZ)
            .normalize();
        if (worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing"))
            for (int i = 0; i < 6; i++) worldObj.spawnEntityInWorld(new Breach(this, dir));
        EntityPlayer blocking = victim instanceof EntityPlayer player && player.isBlocking() ? player : null;
        boolean hit = super.attackEntityAsMob(victim);
        if (hit && blocking != null) {
            BlockCooldown.interrupt(blocking, 80);
            blocking.playSound(ModernSound.ANVIL.id, .6F, .5F);
        }
        if (hit) {
            double push = (alpha() ? 2.25 : 1.5) * .5;
            double yaw = Math.atan2(victim.posZ - posZ, victim.posX - posX);
            victim.addVelocity(Math.cos(yaw) * push, .1, Math.sin(yaw) * push);
        }
        return hit;
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        dropItem(Items.rotten_flesh, 1 + rand.nextInt(3));
        if (rand.nextInt(9) == 0) dropItem(Item.getItemFromBlock(BreacherSkull.BLOCK), 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("BreacherCooldown", cooldown);
        tag.setBoolean("BreacherRider", rider);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cooldown = MathHelper.clamp_int(tag.getInteger("BreacherCooldown"), 0, 60);
        rider = tag.getBoolean("BreacherRider");
        dataWatcher.updateObject(21, (byte) (cooldown > 0 ? 1 : 0));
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
        playSound(ModernSound.HOGLIN_STEP.id, .15F, 1);
    }
}
