package industries.angelic.mobrewindsm.common.gore;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;

import industries.angelic.mobrewindsm.Config;

final class GoreTerrain {

    private GoreTerrain() {}

    private static boolean protectedBlock(Block block) {
        return block == Blocks.bedrock || block instanceof WrongDeepslate slate && slate.tangled;
    }

    // A 4.8-wide body centered in a five-block bore has a tenth of a block of clearance
    // at either side and two tenths above its head. Only block collision shapes count.
    static boolean supported(TunnelGore mob) {
        AxisAlignedBB box = mob.boundingBox.expand(.12, 0, .12);
        box.minY -= .001;
        box.maxY += .21;
        return !mob.worldObj.func_147461_a(box)
            .isEmpty();
    }

    private static boolean wall(World world, AxisAlignedBB box) {
        return !world.func_147461_a(box.expand(.12, -.02, .12))
            .isEmpty();
    }

    static boolean canClimb(TunnelGore mob) {
        AxisAlignedBB box = mob.boundingBox;
        return wall(mob.worldObj, box) || !mob.worldObj.func_147461_a(box.getOffsetBoundingBox(0, .22, 0))
            .isEmpty();
    }

    static boolean sheltered(TunnelGore mob, ForgeDirection travel, int ahead) {
        AxisAlignedBB box = mob.boundingBox
            .getOffsetBoundingBox(travel.offsetX * ahead, travel.offsetY * ahead, travel.offsetZ * ahead);
        World world = mob.worldObj;
        // Check outside the bore so solid rock in the path is not mistaken for a roof or side.
        int faces = 0;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (side == travel || side == travel.getOpposite()) continue;
            double x = (box.minX + box.maxX) / 2 + 3 * side.offsetX;
            double y = (box.minY + box.maxY) / 2 + 3 * side.offsetY;
            double z = (box.minZ + box.maxZ) / 2 + 3 * side.offsetZ;
            if (!world.func_147461_a(AxisAlignedBB.getBoundingBox(x - .2, y - .2, z - .2, x + .2, y + .2, z + .2))
                .isEmpty()) faces++;
        }
        return faces >= 3;
    }

    // Check the entire swept volume before removing anything. A blocked turn must not
    // leave a half-dug shaft or cut the surface the Gore is hanging from.
    static boolean bore(TunnelGore mob, ForgeDirection dir, double distance, boolean dig) {
        World world = mob.worldObj;
        boolean grief = world.getGameRules()
            .getGameRuleBooleanValue("mobGriefing");
        AxisAlignedBB path = mob.boundingBox
            .addCoord(dir.offsetX * distance, dir.offsetY * distance, dir.offsetZ * distance)
            .expand(-.001, -.001, -.001);
        int x0 = MathHelper.floor_double(path.minX), x1 = MathHelper.floor_double(path.maxX);
        int y0 = MathHelper.floor_double(path.minY), y1 = MathHelper.floor_double(path.maxY);
        int z0 = MathHelper.floor_double(path.minZ), z1 = MathHelper.floor_double(path.maxZ);
        if (y0 < 0 || y1 >= world.getHeight() || !world.checkChunksExist(x0, y0, z0, x1, y1, z1)) return false;
        for (int pass = 0; pass <= (dig && grief ? 1 : 0); pass++) {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = y0; y <= y1; y++) {
                Block block = world.getBlock(x, y, z);
                if (block == Blocks.air || block.getMaterial()
                    .isLiquid()) continue;
                if (pass == 0) {
                    if (!grief || protectedBlock(block)
                        || block.hasTileEntity(world.getBlockMetadata(x, y, z))
                        || block.getBlockHardness(world, x, y, z) < 0) {
                        AxisAlignedBB collision = block.getCollisionBoundingBoxFromPool(world, x, y, z);
                        if (collision != null && collision.intersectsWith(path)) return false;
                    }
                } else if (remove(world, x, y, z, block) && world.rand.nextInt(6) == 0) {
                    ((WorldServer) world).func_147487_a("smoke", x + .5, y + .5, z + .5, 1, .3, .3, .3, .02);
                }
            }
        }
        return true;
    }

    static boolean tangledFloor(TunnelGore mob) {
        return mob.worldObj.getBlock(mob.x(), mob.y() - 1, mob.z()) == WrongDeepslate.BOUND;
    }

    static void align(TunnelGore mob) {
        for (int i = 0; i < 4; i++) {
            ForgeDirection dir = TunnelGore.direction(i);
            World world = mob.worldObj;
            if (protectedBlock(world.getBlock(mob.x() - 3 * dir.offsetX, mob.y() + 2, mob.z() - 3 * dir.offsetZ))
                && !protectedBlock(world.getBlock(mob.x() + 5 * dir.offsetX, mob.y() + 2, mob.z() + 5 * dir.offsetZ))) {
                mob.face(i);
                return;
            }
        }
    }

    private static boolean netherite(Block block, int meta) {
        if (block == Blocks.air || block == Blocks.stone || block instanceof WrongDeepslate) return false;
        ItemStack stack = new ItemStack(block, 1, meta);
        if (stack.getItem() == null) return false;
        for (int id : OreDictionary.getOreIDs(stack)) if (OreDictionary.getOreName(id)
            .equals("blockNetherite")) return true;
        return false;
    }

    private static boolean remove(World world, int x, int y, int z, Block block) {
        int meta = world.getBlockMetadata(x, y, z);
        if (protectedBlock(block) || block.hasTileEntity(meta) || block.getBlockHardness(world, x, y, z) < 0)
            return false;
        boolean drops = !block.getMaterial()
            .isLiquid();
        return world.func_147480_a(x, y, z, drops);
    }

    static boolean excavate(TunnelGore mob, boolean attack) {
        WorldServer world = (WorldServer) mob.worldObj;
        boolean dig = world.getGameRules()
            .getGameRuleBooleanValue("mobGriefing");
        boolean alongX = mob.forward().offsetX != 0;
        int extent = attack ? (alongX ? 4 : 5) : 3;
        for (int i = -extent; i < (attack ? extent : extent + 1); i++)
            for (int j = -2; j <= 2; j++) for (int k = 0; k < 5; k++) {
                int x = mob.x() + (alongX ? i : j), y = mob.y() + k, z = mob.z() + (alongX ? j : i);
                if (!world.blockExists(x, y, z)) continue;
                Block block = world.getBlock(x, y, z);
                if (block == Blocks.air || protectedBlock(block)) continue;
                if (attack && netherite(block, world.getBlockMetadata(x, y, z))) return true;
                if (dig && remove(world, x, y, z, block) && world.rand.nextBoolean())
                    world.func_147487_a("smoke", x + .5, y + .5, z + .5, 1, .5, .5, .5, .02);
            }
        return false;
    }

    static void clearObstructions(TunnelGore mob) {
        World world = mob.worldObj;
        if (!world.getGameRules()
            .getGameRuleBooleanValue("mobGriefing")) return;
        for (int x = mob.x() - 7; x < mob.x() + 7; x++) for (int z = mob.z() - 7; z < mob.z() + 7; z++) {
            if (!world.blockExists(x, mob.y(), z)) continue;
            for (int y = mob.y() - 7; y < mob.y() + 7; y++) {
                Block block = world.getBlock(x, y, z);
                if (block == Blocks.sticky_piston || WrongDeepslate.obstruction(block)) remove(world, x, y, z, block);
            }
        }
    }

    static boolean guarded(World world, int x, int y, int z) {
        int range = Config.tunnelGoreProtectionRange;
        if (!Config.tunnelGores || range == 0) return false;
        // Search only on a mining attempt. A guardian from another chamber cannot keep this one locked.
        int reach = range + 11;
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1)
            .expand(reach, reach, reach);
        for (TunnelGore gore : world.getEntitiesWithinAABB(TunnelGore.class, area)) {
            ChunkCoordinates home = gore.home;
            if (!gore.isEntityAlive() || home == null) continue;
            if (Math.abs(home.posX - x) <= 11 && Math.abs(home.posZ - z) <= 11
                && Math.abs(home.posY - y) <= 8
                && gore.getDistanceSq(home.posX + .5, home.posY, home.posZ + .5) <= range * range) return true;
        }
        return false;
    }

    static void releaseLoaded(World world, int x, int y, int z) {
        release(world, x, y, z, false);
    }

    static void release(TunnelGore mob) {
        World world = mob.worldObj;
        // Recoil can stop on the first floor tile, eleven blocks from the rear wall.
        int cx = mob.home == null ? mob.x() : mob.home.posX;
        int cy = mob.home == null ? mob.y() : mob.home.posY;
        int cz = mob.home == null ? mob.z() : mob.home.posZ;
        release(world, cx, cy, cz, mob.home != null);
    }

    private static void release(World world, int cx, int cy, int cz, boolean load) {
        // A saved chamber can span several unloaded chunks after a chase. Read all of it
        // before the guardian disappears. Unbound mobs only affect already loaded terrain.
        for (int x = cx - 11; x <= cx + 11; x++) for (int z = cz - 11; z <= cz + 11; z++) {
            if (!load && !world.blockExists(x, cy, z)) continue;
            for (int y = cy - 9; y < cy + 9; y++) {
                if (world.getBlock(x, y, z) == WrongDeepslate.BOUND)
                    GoreRewards.release(world, x, y, z, world.getBlockMetadata(x, y, z));
            }
        }
    }
}
