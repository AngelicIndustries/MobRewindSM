package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.LightEntities;

public final class AcidShot extends LightEntities.Projectile {

    public static final DamageSource ACID = new DamageSource("mobrewindsm.acid").setDamageBypassesArmor();
    private int pierced = -1;

    public AcidShot(World world) {
        super(world);
        setSize(.5F, .5F);
    }

    private AcidShot(Burrower shooter, Vec3 look) {
        super(shooter.worldObj, shooter);
        setSize(.5F, .5F);
        setPosition(shooter.posX, shooter.posY + shooter.getEyeHeight() - .1, shooter.posZ);
        setThrowableHeading(look.xCoord, look.yCoord, look.zCoord, 1.4F, 14);
    }

    static void fire(Burrower shooter, Vec3 look) {
        shooter.worldObj.spawnEntityInWorld(new AcidShot(shooter, look));
    }

    @Override
    protected float getGravityVelocity() {
        return .05F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) FloreParticles.acid(this);
        if (ticksExisted > 200) setDead();
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit == null) {
            setDead();
            return;
        }
        if (!(hit.entityHit instanceof EntityLivingBase victim) || victim instanceof Burrower.Gorger
            || victim.getEntityId() == pierced) return;
        // Blocking prevents the impact damage but still coats the player in acid.
        if (victim instanceof EntityPlayer player && player.isBlocking() && !player.capabilities.disableDamage
            || Hits.damage(victim, ACID, 5)) victim.addPotionEffect(new PotionEffect(Config.acidPotionId, 200));
        if (pierced != -1) setDead();
        pierced = victim.getEntityId();
    }
}
