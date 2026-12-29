package industries.angelic.mobrewindsm.common.wild;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.LightEntities;

public final class FireBreath extends LightEntities.Projectile {

    private final Set<Integer> pierced = new HashSet<>();

    public FireBreath(World world) {
        super(world);
        setSize(.4F, .4F);
        isImmuneToFire = true;
    }

    FireBreath(Hellamander mob, Vec3 dir) {
        super(mob.worldObj, mob);
        setSize(.4F, .4F);
        isImmuneToFire = true;
        setPosition(mob.posX, mob.posY + mob.getEyeHeight() - .1, mob.posZ);
        setThrowableHeading(dir.xCoord, dir.yCoord, dir.zCoord, .7F, 3);
    }

    @Override
    protected float getGravityVelocity() {
        return 0;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) FloreParticles.sear(this, 0);
        if (ticksExisted >= 20 || !Config.hellamanders) setDead();
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit == null) {
            setDead();
            return;
        }
        if (!pierced.add(hit.entityHit.getEntityId())) return;
        if (hit.entityHit instanceof Hellamander mob) mob.ignite();
        else if (Hits.damage(hit.entityHit, DamageSource.inFire, 6)) hit.entityHit.setFire(10);
        if (pierced.size() > 20) setDead();
    }
}
