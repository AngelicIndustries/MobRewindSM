package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Dangle extends AlphaMob {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    static final Behavior<Dangle> BRAIN = Behavior.builder(
        Nodes.parallel(
            "dangle",
            ModernGoals.<Dangle>targetSelector()
                .add(2, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .add(
                    3,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .build(),
            ModernGoals.<Dangle>goalSelector()
                .add(1, "ambush", m -> new MeleeAttackGoal<Dangle>(m, NAV, 1.1, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 9;
                    }
                })
                .build(),
            ModernGoals.<Dangle>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    private static final int BAMBOO = 21;
    private boolean waiting = true;

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(BAMBOO, "");
    }

    public BambooKind variant() {
        String id = dataWatcher.getWatchableObjectString(BAMBOO);
        return id.isEmpty() ? null : BambooKind.byId(id);
    }

    void variant(BambooKind kind) {
        dataWatcher.updateObject(BAMBOO, kind == null ? "" : kind.id);
    }

    @Override
    public String getCommandSenderName() {
        BambooKind kind = variant();
        return kind == null || hasCustomNameTag() ? super.getCommandSenderName() : kind.displayName();
    }

    public Dangle(World world) {
        super(world);
        setSize(1, 6);
        experienceValue = 0;
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    protected boolean enabled() {
        return Config.dangles;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.25);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
    }

    @Override
    protected boolean validSpawn(int x, int y, int z) {
        return WildMobs.modernHeight(worldObj, y) >= 64 && Forests.bamboo(worldObj, x, y, z);
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.BAMBOO_BREAK.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.SPIDER_DEATH.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound(ModernSound.BAMBOO_PLACE.id, .15F, 1);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        EntityLivingBase target = getAttackTarget();
        if (target == null || !target.isEntityAlive()
            || !target.boundingBox.intersectsWith(boundingBox.expand(15.5, 10, 15.5))) waiting = true;
        else if (target.boundingBox.intersectsWith(
            net.minecraft.util.AxisAlignedBB
                .getBoundingBox(posX - 4, posY - 4, posZ - 4, posX + 4, posY + 4, posZ + 4)))
            waiting = false;
        // It only moves for a target. Without one the effect would just keep it from resting.
        if (waiting && target != null) addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 10, true));
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!super.attackEntityAsMob(target)) return false;
        if (target instanceof EntityLivingBase e && rand.nextBoolean())
            e.addPotionEffect(new PotionEffect(Potion.poison.id, 80));
        return true;
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        dropItem(Forests.FANG, 1 + rand.nextInt(4));
        int eyes = rand.nextInt(3);
        if (eyes > 0) dropItem(Items.spider_eye, eyes);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Ambushing", waiting);
        if (variant() != null) tag.setString("BambooSpecies", variant().id);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        variant(BambooKind.byId(tag.getString("BambooSpecies")));
        waiting = !tag.hasKey("Ambushing") || tag.getBoolean("Ambushing");
    }
}
