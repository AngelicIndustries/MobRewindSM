package industries.angelic.mobrewindsm.common.gore;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSlab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;

public final class DeepslateShapes {

    private DeepslateShapes() {}

    static void register(Block stone, Block cobble) {
        Block polished = cube("polished", "polished_wrong_deepslate");
        Block bricks = cube("bricks", "wrong_deepslate_bricks");
        Block tiles = cube("tiles", "wrong_deepslate_tiles");
        Block cracked = cube("bricks_cracked", "cracked_wrong_deepslate_bricks");
        Block chiseled = cube("chiseled", "chiseled_wrong_deepslate");
        Block slab = shapes("cobbled", cobble, stone);
        shapes("polished", polished, polished);
        shapes("brick", bricks, bricks);
        shapes("tile", tiles, tiles);
        if (!Config.wrongDeepslate || !Config.deepslateShapes) return;
        GameRegistry.addRecipe(new ItemStack(polished, 4), "xx", "xx", 'x', stone);
        GameRegistry.addRecipe(new ItemStack(bricks, 4), "xx", "xx", 'x', polished);
        GameRegistry.addRecipe(new ItemStack(tiles, 4), "xx", "xx", 'x', bricks);
        GameRegistry.addRecipe(new ItemStack(chiseled), "x", "x", 'x', slab);
        GameRegistry.addSmelting(bricks, new ItemStack(cracked), 1);
    }

    private static Block cube(String suffix, String texture) {
        Block block = new Block(Material.rock) {}.setBlockTextureName("mobrewindsm:" + texture);
        register(block, suffix);
        return block;
    }

    private static void register(Block block, String suffix) {
        String key = "wrong_deepslate_" + suffix;
        block.setBlockName("mobrewindsm." + key)
            .setHardness(2.5F)
            .setResistance(10)
            .setStepSound(Block.soundTypeStone);
        block.setHarvestLevel("pickaxe", 0);
        boolean hidden = block instanceof Slab slab && slab.half != block;
        block.setCreativeTab(
            (Config.wrongDeepslate && Config.deepslateShapes) && !hidden ? CreativeTabs.tabBlock : null);
        if (block instanceof Slab) GameRegistry.registerBlock(block, SlabItem.class, key);
        else GameRegistry.registerBlock(block, key);
    }

    private static Block shapes(String type, Block base, Block slabIngredient) {
        Slab half = new Slab(base, null);
        half.both = new Slab(base, half);
        register(half, type + "_slab");
        register(half.both, type + "_double_slab");
        Block stairs = new BlockStairs(base, 0) {};
        register(stairs, (type.equals("cobbled") ? "cobble" : type) + "_stairs");
        Block wall = new BlockWall(base) {

            @Override
            public boolean canConnectWallTo(net.minecraft.world.IBlockAccess world, int x, int y, int z) {
                return world.getBlock(x, y, z) instanceof BlockWall || super.canConnectWallTo(world, x, y, z);
            }

            @Override
            @SideOnly(Side.CLIENT)
            public IIcon getIcon(int side, int meta) {
                return base.getIcon(side, 0);
            }

            @Override
            @SideOnly(Side.CLIENT)
            public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
                list.add(new ItemStack(item));
            }

            @Override
            public int damageDropped(int meta) {
                return 0;
            }
        };
        register(wall, type + "_wall");
        if ((Config.wrongDeepslate && Config.deepslateShapes)) {
            GameRegistry.addRecipe(new ItemStack(half, 6), "xxx", 'x', slabIngredient);
            GameRegistry.addRecipe(new ItemStack(stairs, 4), "x  ", "xx ", "xxx", 'x', base);
            GameRegistry.addRecipe(new ItemStack(wall, 6), "xxx", "xxx", 'x', base);
        }
        return half;
    }

    private static final class Slab extends BlockSlab {

        final Block base;
        final Slab half;
        Slab both;

        Slab(Block base, Slab half) {
            super(half != null, Material.rock);
            this.base = base;
            this.half = half == null ? this : half;
        }

        @Override
        public String func_150002_b(int meta) {
            return half.getUnlocalizedName();
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister icons) {}

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int meta) {
            return base.getIcon(side, 0);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public Item getItem(World world, int x, int y, int z) {
            return Item.getItemFromBlock(half);
        }

        @Override
        public Item getItemDropped(int meta, Random random, int fortune) {
            return Item.getItemFromBlock(half);
        }

        @Override
        public int damageDropped(int meta) {
            return 0;
        }

        @Override
        protected boolean canSilkHarvest() {
            return false;
        }
    }

    public static final class SlabItem extends ItemSlab {

        public SlabItem(Block block) {
            super(block, ((Slab) block).half, ((Slab) block).half.both, block != ((Slab) block).half);
        }
    }
}
