package industries.angelic.mobrewindsm.common.living;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

/** The visible bite moves independently. Damage follows the wearer's aim on the seventh tick. */
public final class MawBite extends EntityLiving implements GeoEntity {

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    public MawBite(World world) {
        super(world);
        setSize(.1F, .1F);
        isImmuneToFire = true;
        renderDistanceWeight = 10;
    }

    static void launch(EntityPlayer player) {
        MawBite jaw = new MawBite(player.worldObj);
        jaw.setLocationAndAngles(player.posX, player.posY + 1.8, player.posZ, player.rotationYaw, player.rotationPitch);
        jaw.renderYawOffset = jaw.rotationYawHead = player.rotationYaw;
        Vec3 look = player.getLookVec();
        jaw.motionX = look.xCoord * .3;
        jaw.motionY = look.yCoord * .3;
        jaw.motionZ = look.zCoord * .3;
        player.worldObj.spawnEntityInWorld(jaw);
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public void applyEntityCollision(Entity other) {}

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void updateEntityActionState() {}

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!worldObj.isRemote) {
            moveEntity(motionX, motionY, motionZ);
            motionX *= .91;
            motionZ *= .91;
            motionY *= .98;
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (ticksExisted >= 20) setDead();
    }

    @Override
    public boolean writeToNBTOptional(net.minecraft.nbt.NBTTagCompound tag) {
        return false;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation bite = RawAnimation.begin()
            .thenLoop("idle");
        controllers.add(new AnimationController<MawBite>("bite", 0, test -> test.setAndContinue(bite)));
    }
}
