package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.living.LivingEffects;

public class FangShot extends EntityThrowable {

    private int pierced = -1;

    public FangShot(World world) {
        super(world);
    }

    private FangShot(EntityPlayer owner) {
        super(owner.worldObj, owner);
    }

    public static final class Cleaving extends FangShot {

        public Cleaving(World world) {
            super(world);
        }

        private Cleaving(EntityPlayer owner) {
            super(owner);
        }
    }

    static void volley(EntityPlayer player, boolean cleaving) {
        Vec3 look = player.getLookVec();
        for (int i = 0; i < 6; i++) {
            FangShot shot = cleaving ? new Cleaving(player) : new FangShot(player);
            shot.setPosition(player.posX, player.posY + player.getEyeHeight() - .1, player.posZ);
            shot.setThrowableHeading(look.xCoord, look.yCoord, look.zCoord, cleaving ? .6F : 1, 30);
            player.worldObj.spawnEntityInWorld(shot);
        }
        player.worldObj.playSoundAtEntity(player, ModernSound.GRIND.id, 1.2F, .9F);
        player.worldObj.playSoundAtEntity(player, cleaving ? ModernSound.SHEAR.id : ModernSound.WEB_PULL.id, 1, .75F);
    }

    @Override
    protected float getGravityVelocity() {
        return .05F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote && rand.nextBoolean()) worldObj.spawnParticle("smoke", posX, posY + .2, posZ, 0, 0, 0);
        if (ticksExisted > (this instanceof Cleaving ? 20 : 30)) setDead();
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit == null || !(getThrower() instanceof EntityPlayer owner)) {
            setDead();
            return;
        }
        if (!(hit.entityHit instanceof EntityLivingBase victim) || LivingEffects.friendly(owner, victim)
            || victim.getEntityId() == pierced) return;
        boolean cleaving = this instanceof Cleaving;
        if (Hits.damage(victim, DamageSource.causeThrownDamage(this, owner), cleaving ? 2 : 4)) {
            if (cleaving) victim.addPotionEffect(new PotionEffect(Config.armorCrumblingPotionId, 100, 2));
            else {
                victim.hurtResistantTime = 0;
                victim.addPotionEffect(new PotionEffect(Config.hemorrhagePotionId, 100, 1));
                owner.addPotionEffect(new PotionEffect(Potion.regeneration.id, 100, 0));
            }
        }
        if (!cleaving || pierced != -1) setDead();
        pierced = victim.getEntityId();
    }
}
