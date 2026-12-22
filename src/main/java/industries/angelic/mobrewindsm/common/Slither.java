package industries.angelic.mobrewindsm.common;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.mobrewindsm.Config;

public class Slither extends EntityMob implements GeoEntity {

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation IDLE = RawAnimation.begin()
        .thenLoop("idle");
    private static final RawAnimation RUN = RawAnimation.begin()
        .thenLoop("run");

    public Slither(World world) {
        super(world);
        setSize(.4F, .4F);
        experienceValue = 3;
        stepHeight = 1.2F;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        boolean large = this instanceof SlitherMatriarch;
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(large ? 40 : 5);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(large ? 24 : 16);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(large ? 5 : 2);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(large ? .25 : .3);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    boolean summoning() {
        return false;
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !Config.slithers) {
            setDead();
            return;
        }
        super.onUpdate();
    }

    @Override
    public boolean getCanSpawnHere() {
        return Config.slithers && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && posY >= 60
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.drown && super.attackEntityFrom(source, amount);
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!isInWater()) {
            super.moveEntityWithHeading(strafe, forward);
            return;
        }
        // Double swim speed and the low water drag of Dolphin's Grace.
        moveFlying(strafe, forward, .04F);
        moveEntity(motionX, motionY, motionZ);
        motionX *= .96;
        motionZ *= .96;
        motionY = motionY * .8 - .02;
        if (isCollidedHorizontally && isOffsetPositionInLiquid(motionX, motionY + .6, motionZ)) motionY = .3;
    }

    @Override
    public boolean attackEntityAsMob(Entity victim) {
        boolean hit = super.attackEntityAsMob(victim);
        if (hit && !worldObj.isRemote) {
            addPotionEffect(new PotionEffect(Potion.regeneration.id, 60, 2));
            onBite(victim);
        }
        return hit;
    }

    protected void onBite(Entity victim) {
        triggerAnim("action", "attack");
    }

    public void formGroup() {
        // The first mob replaces the spawner dummy. The group limit is rolled again for each addition.
        for (int size = 1; size < 3 + rand.nextInt(6); size++) spawnChild(false);
    }

    protected final void spawnChild(boolean summoned) {
        if (worldObj.isRemote || !Config.slithers) return;
        Slither child = new Slither(worldObj);
        for (int attempt = 0; attempt < 8; attempt++) {
            double x = posX + (summoned ? rand.nextDouble() * 4 - 2 : rand.nextInt(3) - 1);
            double y = posY + (summoned ? rand.nextDouble() : 0);
            double z = posZ + (summoned ? rand.nextDouble() * 4 - 2 : rand.nextInt(3) - 1);
            child
                .setLocationAndAngles(Math.floor(x) + .5, Math.floor(y), Math.floor(z) + .5, rand.nextFloat() * 360, 0);
            if (!worldObj.getCollidingBoundingBoxes(child, child.boundingBox)
                .isEmpty()) continue;
            child.onSpawnWithEgg(null);
            worldObj.spawnEntityInWorld(child);
            break;
        }
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        if (Config.slitherFood) dropItem(SlitherItems.RAW, 1);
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
    protected void func_145780_a(int x, int y, int z, Block ground) {
        playSound(ModernSound.SILVERFISH_STEP.id, .15F, 1F);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
            new AnimationController<Slither>("movement", 4, test -> test.setAndContinue(test.isMoving() ? RUN : IDLE)));
        String clip = this instanceof SlitherMatriarch ? "summon" : "attack";
        controllers.add(
            new AnimationController<Slither>("action", 0, test -> PlayState.STOP).triggerableAnim(
                clip,
                RawAnimation.begin()
                    .thenPlay(clip)));
    }
}
