package industries.angelic.mobrewindsm.common.wild;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class HeartSocket extends Block {

    public static final HeartSocket EMPTY = new HeartSocket(false), ACTIVE = new HeartSocket(true);
    private static final String NAME = "heart_socketed_stone";
    private static final int[][] BODY = { { -1, -3 }, { 1, -3 }, { -1, -2 }, { 1, -2 }, { -1, -1 }, { 0, -1 },
        { 1, -1 }, { -2, 0 }, { -1, 0 }, { 1, 0 }, { 2, 0 }, { -2, 1 }, { -1, 1 }, { 0, 1 }, { 1, 1 }, { 2, 1 },
        { 0, 2 } };

    private HeartSocket(boolean active) {
        super(Material.rock);
        setBlockName("mobrewindsm." + NAME + (active ? "_activated" : ""));
        setBlockTextureName("mobrewindsm:" + NAME + (active ? "_active" : ""));
        setHardness(3);
        setResistance(12);
        setStepSound(soundTypeStone);
        if (active) setLightLevel(1);
    }

    static void register() {
        GameRegistry.registerBlock(EMPTY, NAME);
        GameRegistry.registerBlock(ACTIVE, NAME + "_activated");
        if (Config.istukans && Config.serenes) EMPTY.setCreativeTab(CreativeTabs.tabBlock);
    }

    public static void recipe() {
        if (!Config.istukans || !Config.serenes) return;
        Block smooth = GameRegistry.findBlock("etfuturum", "smooth_stone");
        GameRegistry.addRecipe(
            new ItemStack(EMPTY),
            "sss",
            "scs",
            "sss",
            's',
            smooth == null ? Blocks.stone : smooth,
            'c',
            new ItemStack(Blocks.stonebrick, 1, 3));
    }

    @Override
    public Item getItemDropped(int meta, Random rng, int fortune) {
        return Item.getItemFromBlock(EMPTY);
    }

    @Override
    public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int meta) {
        if (!world.isRemote && this == ACTIVE) dropBlockAsItem(world, x, y, z, new ItemStack(Tranquility.HEART));
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getCurrentEquippedItem();
        if (this != EMPTY || !Config.istukans || !Config.serenes || held == null || held.getItem() != Tranquility.HEART)
            return false;
        if (!(world instanceof WorldServer server)) return true;
        if (!world.setBlock(x, y, z, ACTIVE)) return false;
        if (--held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        world.playSoundEffect(x + .5, y + .5, z + .5, ModernSound.MEDIUM_BUD.id, 1.2F, .75F);
        if (!complete(world, x, y, z)) {
            server.func_147487_a("angryVillager", x + .5, y + .5, z + .5, 16, .6, .6, .6, 1);
            return true;
        }
        Istukan giant = new Istukan(world);
        giant.setLocationAndAngles(x + .5, y - 3, z + .5, world.rand.nextFloat() * 360, 0);
        giant.onSpawnWithEgg(null);
        if (!world.spawnEntityInWorld(giant)) return true;
        // Only consume the matched statue. Other stone in the vicinity may belong to a build.
        world.setBlockToAir(x, y, z);
        for (int[] cell : BODY) world.setBlockToAir(x + cell[0], y + cell[1], z);
        for (int dx = -1; dx <= 1; dx++) for (int dy = 3; dy <= 5; dy++)
            for (int dz = -1; dz <= 1; dz++) world.setBlockToAir(x + dx, y + dy, z + dz);
        return true;
    }

    private static boolean complete(World world, int x, int y, int z) {
        for (int[] cell : BODY) if (world.getBlock(x + cell[0], y + cell[1], z) != Blocks.stone) return false;
        for (int dx = -1; dx <= 1; dx++) for (int dy = 3; dy <= 5; dy++) for (int dz = -1; dz <= 1; dz++) {
            Block block = world.getBlock(x + dx, y + dy, z + dz);
            int meta = world.getBlockMetadata(x + dx, y + dy, z + dz);
            if (dz == 1 && dy == 5 && dx != 0) {
                if (block != Blocks.stonebrick || meta != 3) return false;
            } else if (dz == 1 && dy == 3 && dx == 0) {
                if (block != Blocks.stone_slab || (meta & 7) != 0) return false;
            } else if (block != Blocks.stone) return false;
        }
        return true;
    }
}
