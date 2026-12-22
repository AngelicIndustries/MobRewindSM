package industries.angelic.mobrewindsm.common.endorah;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.wild.Voidfire;

public final class DragonHead extends BlockContainer {

    public static final DragonHead BLOCK = new DragonHead();
    public static int renderId;

    private DragonHead() {
        super(Material.circuits);
        setBlockName("mobrewindsm.dragon_head");
        setBlockTextureName("obsidian");
        setHardness(1);
        setStepSound(soundTypeStone);
        setBlockBounds(.125F, 0, .125F, .875F, .75F, .875F);
    }

    static void register() {
        GameRegistry.registerBlock(BLOCK, "dragon_head");
        GameRegistry.registerTileEntity(Skull.class, "mobrewindsm:dragon_head");
        if (!Config.endorah || !Config.voidrakes) return;
        BLOCK.setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.addRecipe(
            new ItemStack(BLOCK),
            "sss",
            "sws",
            "s  ",
            's',
            Voidfire.SCALE,
            'w',
            new ItemStack(Items.skull, 1, 1));
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return renderId;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new Skull();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, MathHelper.floor_double(placer.rotationYaw * 16 / 360 + .5) & 15, 3);
    }

    public static final class Skull extends TileEntity {

        private int ticks;
        private boolean powered;

        @Override
        public void updateEntity() {
            if (!worldObj.isRemote) return;
            powered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
            if (powered) ticks++;
        }

        public float animation(float partial) {
            return ticks + (powered ? partial : 0);
        }
    }

    // Only a scale block below a beacon needs to poll for newly placed heads.
    public static final class Base extends Block {

        public Base() {
            super(Material.rock);
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            schedule(world, x, y, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            schedule(world, x, y, z);
        }

        private void schedule(World world, int x, int y, int z) {
            if (!world.isRemote && Config.endorah && Config.voidrakes && world.getBlock(x, y + 1, z) == Blocks.beacon)
                world.scheduleBlockUpdate(x, y, z, this, 10);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random rand) {
            if (world.isRemote || !Config.endorah
                || !Config.voidrakes
                || world.getBlock(x, y, z) != this
                || world.getBlock(x, y + 1, z) != Blocks.beacon) return;
            if (!summon(world, x, y, z, 1, 0) && !summon(world, x, y, z, 0, 1)) schedule(world, x, y, z);
        }

        private boolean summon(World world, int x, int y, int z, int dx, int dz) {
            for (int i = -1; i <= 1; i++) {
                if (world.getBlock(x + dx * i, y + 2, z + dz * i) != BLOCK) return false;
                if (i != 0 && world.getBlock(x + dx * i, y + 1, z + dz * i) != this) return false;
            }
            Body boss = new Body(world);
            boss.setLocationAndAngles(x + .5, y + 1, z + .5, world.rand.nextFloat() * 360, 0);
            boss.onSpawnWithEgg(null);
            if (!world.spawnEntityInWorld(boss)) return false;
            for (int i = -1; i <= 1; i++) {
                world.setBlockToAir(x + dx * i, y + 2, z + dz * i);
                world.setBlockToAir(x + dx * i, y + 1, z + dz * i);
            }
            world.setBlockToAir(x, y, z);
            return true;
        }
    }
}
