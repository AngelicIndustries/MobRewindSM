package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Istukan extends LightEntities.Creature {

    private static final int CAST = 20;
    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    private static final Behavior<Istukan> BRAIN = Behavior
        .builder(
            Nodes.parallel(
                "istukan",
                ModernGoals.<Istukan>goalSelector()
                    .add(1, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                    .add(2, "watch", m -> new LookGoals.LookAtPlayer<>(m, NAV, EntityPlayer.class, 32))
                    .build(),
                ModernGoals.<Istukan>controls()))
        .walk(WalkProfile.NATURAL)
        .fullDetail()
        .build();
    private int windup, cycle;

    public static void register() {
        EntityRegistry.registerModEntity(Istukan.class, "istukan", 63, MobRewindSM.instance, 128, 3, true);
        Replacements.own("mobrewindsm.istukan", Istukan.class, BRAIN);
        WildMobs.egg(
            "istukan",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "istukan",
                -12369085,
                -9870512,
                Istukan::new,
                () -> Config.spawnEggs && Config.istukans));
        IstukanEffects.register();
        HeartSocket.register();
    }

    public Istukan(World world) {
        super(world);
        setSize(2.8F, 9);
        stepHeight = .6F;
        isImmuneToFire = true;
        experienceValue = 0;
        func_110163_bv();
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(160);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.12);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(5);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.STONE_PLACE.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.LODESTONE_FALL.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.LODESTONE_BREAK.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound(ModernSound.LODESTONE_STEP.id, .15F, 1);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.isFireDamage() || source == DamageSource.cactus
            || source == DamageSource.drown
            || source == DamageSource.wither
            || source.getSourceOfDamage() instanceof EntityPotion
            || source.getSourceOfDamage() instanceof EntityWitherSkull) return false;
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(CAST, 0);
    }

    public int castTick() {
        return Math.abs(dataWatcher.getWatchableObjectInt(CAST));
    }

    public boolean blessing() {
        return dataWatcher.getWatchableObjectInt(CAST) > 0;
    }

    private AxisAlignedBB range() {
        return AxisAlignedBB.getBoundingBox(posX - 16, posY - 16, posZ - 16, posX + 16, posY + 16, posZ + 16);
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !Config.istukans) {
            setDead();
            return;
        }
        super.onUpdate();
        if (!(worldObj instanceof WorldServer world) || !isEntityAlive()) return;
        if (ridingEntity instanceof EntityMinecart || ridingEntity instanceof EntityBoat) mountEntity(null);
        if (windup >= 0) {
            if (++windup < 120) return;
            windup = -1;
            cycle = 1;
        }
        if (cycle > 1) {
            if (++cycle >= 9000) cycle = 1;
        } else if (cycle == 1 && !world.getEntitiesWithinAABB(EntityPlayer.class, range())
            .isEmpty()) {
                cycle = 2;
                dataWatcher.updateObject(CAST, rand.nextBoolean() ? 1 : -1);
                playSound(ModernSound.ENCHANT.id, 2, .1F);
                return;
            }
        if (castTick() == 0) return;
        int tick = castTick() + 1;
        boolean positive = blessing();
        addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 10, 10));
        if (tick == 110) {
            if (positive) playSound(ModernSound.ALLAY_ITEM.id, 2.3F, .15F);
            else playSound(ModernSound.WITHER_DEATH.id, 2, .1F);
            for (EntityPlayer player : world.getEntitiesWithinAABB(EntityPlayer.class, range()))
                IstukanEffects.grant(player, positive);
        }
        dataWatcher.updateObject(CAST, tick >= 139 ? 0 : positive ? tick : -tick);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("IstukanWindupTimer", windup);
        tag.setInteger("IstukanAttackTimer", cycle);
        tag.setInteger("IstukanCast", dataWatcher.getWatchableObjectInt(CAST));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        windup = tag.getInteger("IstukanWindupTimer");
        cycle = tag.getInteger("IstukanAttackTimer");
        dataWatcher.updateObject(CAST, tag.getInteger("IstukanCast"));
    }
}
