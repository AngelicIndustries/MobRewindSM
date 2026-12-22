package industries.angelic.mobrewindsm.common.snap;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class SnapEgg extends Item {

    static final SnapEgg ITEM = new SnapEgg();

    private SnapEgg() {
        setUnlocalizedName(MobRewindSM.MODID + ".snap_egg");
        setTextureName(MobRewindSM.MODID + ":snap_egg");
        if (Config.snaps && Config.snapTraps) setCreativeTab(CreativeTabs.tabMisc);
    }

    public static void register() {
        GameRegistry.registerItem(ITEM, "snap_egg");
        registerEgg(
            "snap",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "snap",
                -5462166,
                -10267331,
                Snap::new,
                () -> Config.spawnEggs && Config.snaps));
        // The separate raw trap egg exists for commands only. Survival uses the owner-binding drop.
        ItemMobSpawnEgg trap = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "snap_trap",
            -5462166,
            -10267331,
            SnapTrap::new,
            () -> Config.spawnEggs && Config.snaps && Config.snapTraps);
        trap.setCreativeTab(null);
        registerEgg("snap_trap", trap);
    }

    private static void registerEgg(String name, ItemMobSpawnEgg egg) {
        GameRegistry.registerItem(egg, name + "_spawn_egg");
        egg.registerDispenserBehavior();
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        if (!Config.snaps || !Config.snapTraps
            || stack.stackSize <= 0
            || !player.canPlayerEdit(x, y, z, side, stack)
            || !player.canPlayerEdit(x, y + 1, z, 1, stack)) return false;
        AxisAlignedBB surface = world.getBlock(x, y, z)
            .getCollisionBoundingBoxFromPool(world, x, y, z);
        if (surface == null || surface.maxY >= world.getHeight()) return false;
        if (world.isRemote) return true;
        SnapTrap trap = new SnapTrap(world);
        trap.setLocationAndAngles(x + .5, surface.maxY, z + .5, world.rand.nextFloat() * 360, 0);
        if (!world.getCollidingBoundingBoxes(trap, trap.boundingBox)
            .isEmpty()
            || !world.getEntitiesWithinAABB(SnapTrap.class, trap.boundingBox)
                .isEmpty())
            return false;
        trap.onSpawnWithEgg(null);
        trap.bind(player);
        if (!world.spawnEntityInWorld(trap)) return false;
        if (!player.capabilities.isCreativeMode) --stack.stackSize;
        ((WorldServer) world).func_147487_a("explode", trap.posX, trap.posY + .1, trap.posZ, 6, .15, 0, .15, .01);
        world.playSoundAtEntity(trap, ModernSound.PLACE_TRAP.id, 1, .8F);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List items) {
        if (Config.snaps) super.getSubItems(item, tab, items);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("item.mobrewindsm.snap_egg.desc"));
    }
}
