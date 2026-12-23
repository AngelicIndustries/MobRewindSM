package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.AvoidEntityGoal;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Sorcerer extends Raider {

    private static final int CAST = 21;
    private int timer;
    static final Behavior<Sorcerer> BRAIN = Behavior.builder(
        Nodes.parallel(
            "sorcerer",
            ModernGoals.<Sorcerer>targetSelector()
                .add(
                    5,
                    "golem",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityGolem.class, 10, false, false, e -> true))
                .add(
                    6,
                    "villager",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityVillager.class, 10, false, false, e -> true))
                .add(
                    7,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .add(9, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, true))
                .build(),
            ModernGoals.<Sorcerer>goalSelector()
                .add(1, "avoidVillagers", m -> new AvoidEntityGoal<>(m, NAV, EntityVillager.class, 5, 1.1, .8))
                .add(2, "avoidGolems", m -> new AvoidEntityGoal<>(m, NAV, EntityGolem.class, 6, 1.5, .8))
                .add(3, "avoidPlayers", m -> new AvoidEntityGoal<>(m, NAV, EntityPlayer.class, 7, 1.5, 1.4))
                .add(4, "shockwave", m -> new MeleeAttackGoal<Sorcerer>(m, NAV, 1.2, true) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 16;
                    }

                    @Override
                    public boolean canUse() {
                        return mob.castTick() == 0 && super.canUse();
                    }

                    @Override
                    public boolean canContinueToUse() {
                        return mob.castTick() == 0 && super.canContinueToUse();
                    }
                })
                .add(8, "roam", m -> new RandomStrollGoal<>(m, NAV, .6))
                .add(10, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(11, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Sorcerer>controls()))
        .walk(WalkProfile.NATURAL)
        .fullDetail()
        .build();

    public Sorcerer(World world) {
        super(world);
        setSize(.6F, 1.8F);
        stepHeight = .6F;
        experienceValue = 10;
    }

    @Override
    protected boolean canDespawn() {
        return !(ridingEntity instanceof Carnager) && super.canDespawn();
    }

    @Override
    protected boolean enabled() {
        return Config.sorcerers;
    }

    @Override
    protected void stats(double factor, double speed) {
        attributes(20, .35, 2);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.EVOKER.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.EVOKER_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.EVOKER_DEATH.id;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(CAST, 0);
    }

    public int castTick() {
        return dataWatcher.getWatchableObjectInt(CAST);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (worldObj instanceof WorldServer world) {
            Vec3 look = getLookVec();
            target.addVelocity(look.xCoord * 2, look.yCoord * 2.1, look.zCoord * 2);
            target.velocityChanged = true;
            playSound(ModernSound.CAST.id, 1.3F, .6F);
            world.func_147487_a(
                "instantSpell",
                target.posX,
                target.posY + .5,
                target.posZ,
                10 + rand.nextInt(10),
                .3,
                .3,
                .3,
                .2);
            world.func_147487_a("spell", posX, posY + 1.5, posZ, 10 + rand.nextInt(10), .3, .3, .3, .2);
            world.func_147487_a(
                "largeexplode",
                target.posX,
                target.posY + 1.5,
                target.posZ,
                1 + rand.nextInt(2),
                .2,
                .2,
                .2,
                .2);
        }
        return super.attackEntityAsMob(target);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!(worldObj instanceof WorldServer world) || !isEntityAlive()) return;
        AxisAlignedBB range = AxisAlignedBB
            .getBoundingBox(posX - 10, posY - 10, posZ - 10, posX + 10, posY + 10, posZ + 10);
        java.util.List<Entity> group = world.getEntitiesWithinAABBExcludingEntity(
            this,
            range,
            e -> e instanceof EntityLivingBase living && ally(living));
        int casting = castTick();
        if (!group.isEmpty() && ++timer >= 260) {
            timer = 0;
            casting = 1;
            addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 20, 10, false));
            playSound(ModernSound.SUMMON.id, 1.2F, .9F);
        } else if (casting > 0) casting++;
        if (casting == 0) return;
        if (rand.nextFloat() < .85F)
            world.func_147487_a("spell", posX, posY + 1.7, posZ, 1 + rand.nextInt(2), .25, .2, .25, .2);
        if (casting >= 80) {
            int spell = rand.nextBoolean() ? 0 : rand.nextBoolean() ? 1 : 2;
            int effect = spell == 0 ? Potion.regeneration.id : spell == 1 ? Potion.moveSpeed.id : Potion.damageBoost.id;
            String particle = spell == 0 ? "heart" : spell == 1 ? "largesmoke" : "reddust";
            group.add(this);
            for (Entity target : group) {
                ((EntityLivingBase) target)
                    .addPotionEffect(new PotionEffect(effect, spell == 0 ? 40 : 140, spell == 0 ? 5 : 1));
                world.func_147487_a(particle, posX, posY + 1.4, posZ, 10, .3, .3, .3, .2);
            }
            world.func_147487_a("instantSpell", posX, posY + 1.7, posZ, 20, .3, .3, .3, .2);
            world.func_147487_a(particle, posX, posY + .2, posZ, 60, 8, .05, 8, .2);
            playSound(ModernSound.CAST.id, 1.2F, .7F);
            playSound(ModernSound.ENCHANT.id, 1.1F, 1.2F);
            casting = 0;
        }
        dataWatcher.updateObject(CAST, casting);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("SorcererAttackTimer", timer);
        tag.setInteger("SorcererCastTimer", castTick());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        timer = tag.getInteger("SorcererAttackTimer");
        dataWatcher.updateObject(CAST, tag.getInteger("SorcererCastTimer"));
    }
}
