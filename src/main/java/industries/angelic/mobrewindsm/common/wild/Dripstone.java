package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Dripstone extends EntityThrowable {

    private int pierced = -1;

    public Dripstone(World world) {
        super(world);
        setSize(.5F, .4F);
    }

    Dripstone(Blare owner, double x, double y, double z) {
        super(owner.worldObj, owner);
        setSize(.5F, .4F);
        setPosition(x, y, z);
        setThrowableHeading(0, -1, 0, .1F, 0);
    }

    @Override
    protected float getGravityVelocity() {
        return .05F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!Config.blares || ticksExisted > 200) setDead();
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (!(worldObj instanceof WorldServer world)) return;
        if (hit.entityHit != null && hit.entityHit.getEntityId() == pierced) return;
        world.func_147487_a("explode", posX, posY, posZ, 2, .15, .15, .15, .07);
        playSound(ModernSound.DRIPSTONE_HIT.id, .7F, 1);
        if (hit.entityHit != null) {
            if (!(hit.entityHit instanceof Blare))
                hit.entityHit.attackEntityFrom(new DamageSource("mobrewindsm.stalactite"), 12);
            if (pierced == -1) {
                pierced = hit.entityHit.getEntityId();
                return;
            }
        }
        setDead();
    }
}
