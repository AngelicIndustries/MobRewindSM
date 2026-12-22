package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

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
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public final class Bowlder extends HeavyMob implements GeoEntity {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    private static final int PURSUING = 23;
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private int cooldown;

    static final Behavior<Bowlder> BRAIN = Behavior.builder(
        Nodes.parallel(
            "bowlder",
            ModernGoals.<Bowlder>targetSelector()
                .add(1, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .add(
                    6,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .build(),
            ModernGoals.<Bowlder>goalSelector()
                .add(2, "melee", m -> new MeleeAttackGoal<Bowlder>(m, NAV, 1.2, false) {

                    @Override
                    public boolean canUse() {
                        return mob.cooldown == 0 && super.canUse();
                    }

                    @Override
                    public boolean canContinueToUse() {
                        return mob.cooldown == 0 && super.canContinueToUse();
                    }

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 4.84;
                    }
                })
                .add(3, "roam", m -> new RandomStrollGoal<>(m, NAV, .6))
                .add(4, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(5, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Bowlder>controls()))
        .walk(WalkProfile.NATURAL)
        .fullDetail()
        .build();

    public Bowlder(World world) {
        super(world);
        setSize(1.8F, 2.4F);
        experienceValue = 20;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(PURSUING, (byte) 0);
    }

    @Override
    protected boolean enabled() {
        return Config.bowlders;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    protected double range() {
        return 16;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(60, .25, 5);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    protected boolean validSpawn(int x, int y, int z) {
        if (!super.validSpawn(x, y, z) || WildMobs.modernHeight(worldObj, y) >= 40 || !TrawlerWorld.unlocked(worldObj))
            return false;
        String key = WildMobs.biome(worldObj, x, y, z);
        return !WildMobs.deepDark(key) && !key.startsWith("alexscaves:")
            && worldObj.getEntitiesWithinAABBExcludingEntity(this, box(50), e -> e instanceof Bowlder)
                .isEmpty();
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.DEEPSLATE_BREAK.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.GOLEM_DEATH.id;
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        dropItem(ToolCoatings.DUST, 1 + rand.nextInt(2));
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.inFire || source == DamageSource.fall
            || source == DamageSource.drown
            || source.getSourceOfDamage() instanceof EntityArrow) return false;
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void damageEntity(DamageSource source, float amount) {
        if (source.getEntity() != null) {
            ItemStack tool = source.getEntity() instanceof EntityLivingBase attacker ? attacker.getHeldItem() : null;
            boolean pick = tool != null && (tool.getItem() instanceof ItemPickaxe || tool.getItem()
                .getToolClasses(tool)
                .contains("pickaxe"));
            amount *= pick ? 1.5F : .3F;
            sound(pick ? ModernSound.EGG_CRACK : ModernSound.ANVIL_FALL, 1, pick ? .3F : 1.8F);
            if (worldObj instanceof WorldServer world) world.func_147487_a(
                pick ? "crit" : "instantSpell",
                posX,
                posY + 2,
                posZ,
                8 + rand.nextInt(9),
                .3,
                .2,
                .3,
                .02);
        }
        super.damageEntity(source, amount);
    }

    @Override
    public boolean attackEntityAsMob(Entity other) {
        if (!(other instanceof EntityLivingBase victim) || cooldown > 0) return false;
        boolean hurt = strike(victim, 5, 0);
        if (hurt) {
            double yaw = Math.toRadians(rotationYaw);
            double force = Tranquility.pacified(this) ? .125 : .25;
            victim.addVelocity(-Math.sin(yaw) * force, .1, Math.cos(yaw) * force);
        }
        return hurt;
    }

    private boolean strike(EntityLivingBase victim, float power, int duration) {
        if (cooldown == 0) cooldown = 40;
        boolean hit = victim.attackEntityFrom(DamageSource.causeMobDamage(this), power);
        if (rand.nextBoolean()) crumble(victim, 120, 140, 5, true);
        if (duration > 0) crumble(victim, duration, duration, 5, true);
        return hit;
    }

    static void crumble(EntityLivingBase victim, int time, int strongerTime, int limit, boolean roll) {
        PotionEffect old = victim.getActivePotionEffect(Potion.potionTypes[Config.armorCrumblingPotionId]);
        int level = old == null ? 0 : old.getAmplifier();
        boolean increase = old != null && level < limit
            && (!roll || victim.getRNG()
                .nextBoolean());
        victim.addPotionEffect(
            new PotionEffect(
                Config.armorCrumblingPotionId,
                increase ? strongerTime : time,
                increase ? level + 1 : level));
    }

    @Override
    protected void combat(EntityLivingBase target) {
        dataWatcher.updateObject(PURSUING, (byte) (target == null ? 0 : 1));
        if (cooldown > 0) cooldown--;
        if (++cycle >= 100) cycle = 0;
        if (action() == Action.IDLE && target != null) {
            if (cycle == 60 && near(target, 3) && rand.nextFloat() < .65F) {
                begin(Action.DOUBLE_STRIKE);
                cycle = 0;
            } else if (cycle == 90 && rand.nextFloat() < .4F) begin(Action.SPIN);
        }
        if (action() == Action.IDLE) return;
        boolean spin = action() == Action.SPIN;
        int tick = elapsed() + 1;
        if (tick >= (spin ? 40 : 60) || !spin && target == null) {
            begin(Action.IDLE);
            cycle = 0;
            return;
        }
        if (target != null) faceEntity(target, 180, 180);
        if (spin) {
            if (tick == 20 || tick == 25 || tick == 30) {
                for (Object obj : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box(2.5))) {
                    EntityLivingBase victim = (EntityLivingBase) obj;
                    if (victim != this && victim.isEntityAlive()) strike(victim, 5, 140);
                }
                sound(ModernSound.NETHER_WART_BREAK, 1.4F, 1.5F);
                sound(ModernSound.BASALT, 1.4F, 1);
                sound(ModernSound.WEB_PULL, 1.5F, .4F);
            }
        } else {
            addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 1, true));
            if (tick == 35 || tick == 48) {
                for (EntityLivingBase victim : victims(aim(target), 1.75, 1, 1, 2, 3, 4)) {
                    strike(victim, 10, 240);
                    sound(ModernSound.NETHER_WART_BREAK, 2, .75F);
                    sound(ModernSound.BASALT, 2, .5F);
                }
                sound(ModernSound.WEB_PULL, 2.3F, .2F);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Cooldown", cooldown);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cooldown = tag.getInteger("Cooldown");
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle"),
            walk = RawAnimation.begin()
                .thenLoop("walk"),
            run = RawAnimation.begin()
                .thenLoop("run"),
            basic = RawAnimation.begin()
                .thenPlay("attack"),
            spin = RawAnimation.begin()
                .thenPlay("attack_spin"),
            strike = RawAnimation.begin()
                .thenPlay("attack_double");
        controllers.add(new AnimationController<Bowlder>("body", 3, state -> state.setAndContinue(switch (action()) {
            case DOUBLE_STRIKE -> strike;
            case SPIN -> spin;
            default -> isSwingInProgress ? basic
                : !state.isMoving() ? idle : dataWatcher.getWatchableObjectByte(PURSUING) == 0 ? walk : run;
        })));
    }
}
