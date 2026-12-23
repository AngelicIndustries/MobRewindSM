package industries.angelic.mobrewindsm.common.flore;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.LightEntities;

public final class FloreSpit extends LightEntities.Projectile {

    static final DamageSource DAMAGE = new DamageSource("mobrewindsm.flore");
    private int pierced = -1;

    public FloreSpit(World world) {
        super(world);
        setSize(.5F, .5F);
    }

    FloreSpit(FloreHead head, Vec3 dir) {
        super(head.worldObj, head);
        setSize(.5F, .5F);
        setPosition(head.posX, head.posY + .3, head.posZ);
        setThrowableHeading(dir.xCoord, dir.yCoord, dir.zCoord, 1, 10);
    }

    @Override
    protected float getGravityVelocity() {
        return 0;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) FloreParticles.trail(this, 1, .05);
        if (ticksExisted > 200) setDead();
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit == null) {
            setDead();
            return;
        }
        if (!(hit.entityHit instanceof EntityLivingBase victim) || victim instanceof FloreHost
            || victim instanceof FloreHead
            || victim.getEntityId() == pierced) return;
        victim.attackEntityFrom(DAMAGE, 4);
        if (!(victim instanceof EntityPlayer player && player.isBlocking()))
            victim.addPotionEffect(new PotionEffect(Potion.poison.id, 200, 0));
        if (pierced != -1) setDead();
        pierced = victim.getEntityId();
    }
}
