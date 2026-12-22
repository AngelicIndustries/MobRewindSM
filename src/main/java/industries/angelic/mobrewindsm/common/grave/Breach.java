package industries.angelic.mobrewindsm.common.grave;

import net.minecraft.block.Block;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** Short, invisible block-breaking projectiles. Entity hits stop them without dealing extra damage. */
public final class Breach extends EntityThrowable {

    public Breach(World world) {
        super(world);
    }

    Breach(Breacher breacher, Vec3 aim) {
        super(breacher.worldObj, breacher);
        setPosition(breacher.posX, breacher.posY + 1, breacher.posZ);
        setThrowableHeading(aim.xCoord, .05, aim.zCoord, .8F, 30);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (ticksExisted >= 4) setDead();
    }

    @Override
    protected float getGravityVelocity() {
        return .05F;
    }

    @Override
    public boolean isInRangeToRenderDist(double distance) {
        return false;
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        setDead();
        if (hit.entityHit != null || !worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing")) return;
        int x = hit.blockX, y = hit.blockY, z = hit.blockZ;
        Block block = worldObj.getBlock(x, y, z);
        float hardness = block.getBlockHardness(worldObj, x, y, z);
        if (hardness >= 0 && hardness <= 2
            && worldObj.getTileEntity(x, y, z) == null
            && !block.getMaterial()
                .isLiquid()
            && block.canEntityDestroy(worldObj, x, y, z, this)) worldObj.func_147480_a(x, y, z, true);
    }
}
