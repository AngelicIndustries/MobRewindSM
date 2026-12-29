package industries.angelic.mobrewindsm.common.trawler;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.dragger.SilkBlock;
import industries.angelic.mobrewindsm.common.grave.GraveRitual;
import industries.angelic.mobrewindsm.common.steel.DeepAlloy;
import industries.angelic.mobrewindsm.common.wild.Cold;
import industries.angelic.mobrewindsm.common.wild.Inferno;
import industries.angelic.mobrewindsm.common.wild.Relics;
import industries.angelic.mobrewindsm.common.wild.ToolCoatings;
import industries.angelic.mobrewindsm.common.wild.WildMobs;
import industries.angelic.mobrewindsm.common.wild.WretchedGear;

public final class Workshop extends BlockContainer {

    public static final Workshop BLOCK = new Workshop();
    @SideOnly(Side.CLIENT)
    private IIcon top;
    @SideOnly(Side.CLIENT)
    private IIcon bottom;

    private Workshop() {
        super(Material.wood);
        setBlockName("mobrewindsm.workshop");
        if (Config.workshop) setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(2.5F);
        setResistance(5);
        setStepSound(soundTypeWood);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icons) {
        top = icons.registerIcon("mobrewindsm:workshop_top");
        bottom = icons.registerIcon("mobrewindsm:workshop_bottom");
        blockIcon = icons.registerIcon("mobrewindsm:workshop_side");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == 0 ? bottom : side == 1 ? top : blockIcon;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new Inventory();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float a, float b,
        float c) {
        if (!Config.workshop) return false;
        if (!world.isRemote) player.openGui(MobRewindSM.instance, 0, world, x, y, z);
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote && world.getTileEntity(x, y, z) instanceof Inventory inv) {
            for (int i = 0; i < inv.getSizeInventory(); i++) {
                ItemStack stack = inv.getStackInSlotOnClosing(i);
                if (stack != null) world.spawnEntityInWorld(new EntityItem(world, x + .5, y + .5, z + .5, stack));
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    public static final class Inventory extends TileEntity implements IInventory {

        private final ItemStack[] items = new ItemStack[2];

        @Override
        public int getSizeInventory() {
            return items.length;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items[slot];
        }

        @Override
        public ItemStack getStackInSlotOnClosing(int slot) {
            ItemStack stack = items[slot];
            setInventorySlotContents(slot, null);
            return stack;
        }

        @Override
        public ItemStack decrStackSize(int slot, int count) {
            ItemStack stack = items[slot];
            if (stack == null || stack.stackSize <= count) return getStackInSlotOnClosing(slot);
            ItemStack result = stack.splitStack(count);
            markDirty();
            return result;
        }

        @Override
        public void setInventorySlotContents(int slot, ItemStack stack) {
            items[slot] = stack;
            markDirty();
        }

        @Override
        public boolean isUseableByPlayer(EntityPlayer player) {
            return Config.workshop && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
                && player.getDistanceSq(xCoord + .5, yCoord + .5, zCoord + .5) <= 64;
        }

        @Override
        public boolean isItemValidForSlot(int slot, ItemStack stack) {
            return Config.workshop && stack != null
                && (slot == 0
                    ? Config.trawlerShells && stack.getItem() == TrawlerItems.SHELL
                        || Config.draggerSilk && stack.getItem() == TrawlerItems.SILK
                        || Config.wroughts && stack.getItem() == WildMobs.SCALE
                        || Config.hellamanders && stack.getItem() == Inferno.SKIN
                        || Config.crimlins && stack.getItem() == Inferno.SHRED
                        || Config.deepAlloy && stack.getItem() == DeepAlloy.VEIN
                        || DeferredContent.RELICS && stack.getItem() == Relics.SHELL
                        || Config.viruleons && stack.getItem() == ToolCoatings.SACK
                        || Config.bowlders && stack.getItem() == ToolCoatings.DUST
                        || Config.wretches && Config.wretchedGear && stack.getItem() == WildMobs.FANG
                        || DeferredContent.TOTEMS && stack.getItem() == GraveRitual.FLESH
                    : slot == 1 && (Config.trawlerShells && stack.getItem() instanceof ItemArmor
                        || Config.draggerSilk && SilkBlock.repairs(stack)
                        || ShellEffects.canScale(stack)
                        || ToolCoatings.canCoat(stack)
                        || ToolCoatings.canVein(stack)
                        || DeferredContent.RELICS && Relics.brush(stack)
                        || ToolCoatings.canVenom(stack)
                        || ToolCoatings.canShred(stack)
                        || ToolCoatings.canMagma(stack)
                        || WretchedGear.canCoat(stack)
                        || Cold.canCoat(stack)));
        }

        @Override
        public String getInventoryName() {
            return "tile.mobrewindsm.workshop.name";
        }

        @Override
        public boolean hasCustomInventoryName() {
            return false;
        }

        @Override
        public int getInventoryStackLimit() {
            return 64;
        }

        @Override
        public void openInventory() {}

        @Override
        public void closeInventory() {}

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            for (int i = 0; i < items.length; i++)
                if (items[i] != null) tag.setTag("Item" + i, items[i].writeToNBT(new NBTTagCompound()));
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            for (int i = 0; i < items.length; i++)
                items[i] = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Item" + i));
        }
    }

    public static final class Menu extends Container {

        private final Inventory tile;

        public Menu(EntityPlayer player, Inventory tile) {
            this.tile = tile;
            for (int i = 0; i < 2; i++) {
                addSlotToContainer(new Slot(tile, i, 43 + i * 59, 35) {

                    @Override
                    public boolean isItemValid(ItemStack stack) {
                        return tile.isItemValidForSlot(getSlotIndex(), stack);
                    }
                });
            }
            for (int i = 0; i < 36; i++) {
                addSlotToContainer(
                    new Slot(player.inventory, (i + 9) % 36, 8 + 18 * (i % 9), i < 27 ? 84 + 18 * (i / 9) : 142));
            }
        }

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return tile.isUseableByPlayer(player);
        }

        @Override
        public boolean enchantItem(EntityPlayer player, int button) {
            if (button != 0 || player.worldObj.isRemote || !canInteractWith(player)) return false;
            ItemStack material = tile.getStackInSlot(0), gear = tile.getStackInSlot(1);
            if (!tile.isItemValidForSlot(0, material) || material.stackSize <= 0
                || !tile.isItemValidForSlot(1, gear)
                || gear.stackSize != 1) return false;
            ItemStack original = gear.copy();
            boolean silk = material.getItem() == TrawlerItems.SILK;
            if (material.getItem() == GraveRitual.FLESH) {
                if (!Cold.canCoat(gear)) return false;
                Cold.coat(gear);
            } else if (material.getItem() == DeepAlloy.VEIN) {
                if (!ToolCoatings.canVein(gear)) return false;
                ToolCoatings.vein(gear);
            } else if (DeferredContent.RELICS && material.getItem() == Relics.SHELL) {
                if (!Relics.brush(gear)) return false;
                Relics.coat(gear);
            } else if (material.getItem() == ToolCoatings.SACK) {
                if (!ToolCoatings.canVenom(gear)) return false;
                ToolCoatings.venom(gear);
            } else if (material.getItem() == Inferno.SKIN) {
                if (!ToolCoatings.canMagma(gear)) return false;
                ToolCoatings.magma(gear);
            } else if (material.getItem() == Inferno.SHRED) {
                if (!ToolCoatings.canShred(gear)) return false;
                ToolCoatings.shred(gear);
            } else if (material.getItem() == ToolCoatings.DUST) {
                if (!ToolCoatings.canCoat(gear)) return false;
                ToolCoatings.coat(gear);
            } else if (material.getItem() == WildMobs.FANG) {
                if (!WretchedGear.canCoat(gear)) return false;
                WretchedGear.coat(gear);
            } else if (material.getItem() == WildMobs.SCALE) {
                if (!ShellEffects.canScale(gear)) return false;
                ShellEffects.scale(gear);
            } else if (silk) {
                if (!SilkBlock.repairs(gear) || !gear.isItemDamaged()) return false;
                gear.setItemDamage(
                    Math.max(
                        0,
                        gear.getItemDamage() - 8
                            - player.getRNG()
                                .nextInt(13)));
            } else {
                if (!(gear.getItem() instanceof ItemArmor)) return false;
                ShellEffects.coat(gear);
            }
            if (ItemStack.areItemStacksEqual(original, gear)) return false;
            tile.decrStackSize(0, 1);
            player.worldObj.playSoundEffect(
                tile.xCoord + .5,
                tile.yCoord + .5,
                tile.zCoord + .5,
                silk ? ModernSound.APPLY_SILK.id : ModernSound.APPLY_SHELL.id,
                silk ? 2 : 1,
                silk ? .5F : .75F);
            detectAndSendChanges();
            return true;
        }

        @Override
        public ItemStack transferStackInSlot(EntityPlayer player, int index) {
            Slot slot = getSlot(index);
            if (!slot.getHasStack()) return null;
            ItemStack stack = slot.getStack(), original = stack.copy();
            if (index < 2) {
                if (!mergeItemStack(stack, 2, 38, true)) return null;
            } else {
                int dest = tile.isItemValidForSlot(0, stack) ? 0 : 1;
                if (!tile.isItemValidForSlot(dest, stack) || !mergeItemStack(stack, dest, dest + 1, false)) return null;
            }
            if (stack.stackSize == 0) slot.putStack(null);
            else slot.onSlotChanged();
            slot.onPickupFromSlot(player, stack);
            return original;
        }
    }
}
