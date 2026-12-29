package industries.angelic.mobrewindsm.common.wild;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.gore.WrongDeepslate;

final class AcidicBile extends Item {

    AcidicBile() {
        setUnlocalizedName("mobrewindsm.acidic_bile");
        setTextureName("mobrewindsm:acidic_bile");
        if (Config.gorgers) setCreativeTab(CreativeTabs.tabMaterials);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("item.mobrewindsm.acidic_bile.desc"));
    }

    private static boolean ore(ItemStack stack) {
        for (int id : OreDictionary.getOreIDs(stack)) if (OreDictionary.getOreName(id)
            .startsWith("ore")) return true;
        return false;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float a,
        float b, float c) {
        if (!Config.gorgers || stack.stackSize <= 0
            || !world.canMineBlock(player, x, y, z)
            || !player.canPlayerEdit(x, y, z, side, stack)) return false;
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (block.getBlockHardness(world, x, y, z) < 0 || world.getTileEntity(x, y, z) != null) return false;
        boolean invulnerite = Config.invulnerite
            && block == GameRegistry.findBlock("mobrewindsm", "wrong_deepslate_ore_invulnerite");
        if (block instanceof WrongDeepslate && !invulnerite) return false;
        // Right-clicking lights redstone before item use. Only the unlit ore has an item form.
        ItemStack input = new ItemStack(block == Blocks.lit_redstone_ore ? Blocks.redstone_ore : block, 1, meta);
        if (input.getItem() == null || (!invulnerite && !ore(input))) return false;
        ItemStack product = invulnerite ? GameRegistry.findItemStack("mobrewindsm", "invulnerite_nugget", 1)
            : FurnaceRecipes.smelting()
                .getSmeltingResult(input);
        if (product == null) return false;
        if (world.isRemote) return true;
        if (MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y, z, world, block, meta, player))) return false;
        if (world.getBlock(x, y, z) != block || world.getBlockMetadata(x, y, z) != meta
            || !world.setBlockToAir(x, y, z)) return false;
        boolean debris = block == GameRegistry.findBlock("etfuturum", "ancient_debris");
        int count = debris ? 1 + world.rand.nextInt(2) : 2 + world.rand.nextInt(4);
        if (invulnerite || block == Blocks.redstone_ore
            || block == Blocks.lit_redstone_ore
            || block == Blocks.lapis_ore
            || block == GameRegistry.findBlock("etfuturum", "nether_gold_ore")) count += 10 + world.rand.nextInt(7);
        ItemStack output = product.copy();
        output.stackSize *= count;
        while (output.stackSize > 0) {
            ItemStack part = output.splitStack(Math.min(output.stackSize, Math.max(1, output.getMaxStackSize())));
            world.spawnEntityInWorld(new EntityItem(world, x + .5, y + .5, z + .5, part));
        }
        if (!player.capabilities.isCreativeMode) stack.stackSize--;
        world.playSoundEffect(x + .5, y + .5, z + .5, ModernSound.EXTINGUISH.id, 1, .65F);
        if (world instanceof WorldServer server)
            server.func_147487_a("largesmoke", x + .5, y + .5, z + .5, 10, .3, .3, .3, .04);
        return true;
    }
}
