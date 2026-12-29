package industries.angelic.mobrewindsm.common.endorah;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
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
        MinecraftForge.EVENT_BUS.register(BLOCK);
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

    @SubscribeEvent
    public void placeOnBeacon(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.face != 1
            || event.useItem == Event.Result.DENY) return;
        ItemStack held = event.entityPlayer.getHeldItem();
        if (held == null || held.getItem() != Item.getItemFromBlock(this)) return;
        if (event.world.getBlock(event.x, event.y, event.z) == Blocks.beacon
            && event.world.getBlock(event.x, event.y - 1, event.z) == Voidfire.BLOCK) {
            event.useBlock = Event.Result.DENY;
            event.useItem = Event.Result.ALLOW;
        }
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
        private boolean powered, checked;

        @Override
        public void updateEntity() {
            if (!worldObj.isRemote) {
                // A head is two blocks above the base, outside normal neighbor updates.
                // Its first tick also handles structures loaded from older saves.
                if (!checked) {
                    checked = true;
                    Base.checkRow(worldObj, xCoord, yCoord - 2, zCoord);
                }
                return;
            }
            powered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
            if (powered) ticks++;
        }

        public float animation(float partial) {
            return ticks + (powered ? partial : 0);
        }
    }

    public static final class Base extends Block {

        public Base() {
            super(Material.rock);
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            schedule(world, x, y, z);
            checkRow(world, x, y - 1, z);
        }

        private static void checkRow(World world, int x, int y, int z) {
            if (world.isRemote || !Config.endorah || !Config.voidrakes) return;
            schedule(world, x, y, z);
            schedule(world, x - 1, y, z);
            schedule(world, x + 1, y, z);
            schedule(world, x, y, z - 1);
            schedule(world, x, y, z + 1);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            schedule(world, x, y, z);
        }

        private static void schedule(World world, int x, int y, int z) {
            if (!world.isRemote && Config.endorah
                && Config.voidrakes
                && world.getBlock(x, y + 1, z) == Blocks.beacon
                && world.getBlock(x, y, z) == Voidfire.BLOCK) world.scheduleBlockUpdate(x, y, z, Voidfire.BLOCK, 10);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random rand) {
            if (world.isRemote || world.difficultySetting == EnumDifficulty.PEACEFUL
                || !Config.endorah
                || !Config.voidrakes
                || world.getBlock(x, y, z) != this
                || world.getBlock(x, y + 1, z) != Blocks.beacon) return;
            if (!summon(world, x, y, z, 1, 0)) summon(world, x, y, z, 0, 1);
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
