package industries.angelic.mobrewindsm.common.gore;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;

public final class WrongDeepslate extends Block {

    private static final String[] ORES = { "", "diamond", "emerald", "gold", "invulnerite" };
    static final WrongDeepslate[] BOUND = new WrongDeepslate[5], FREE = new WrongDeepslate[5];

    private static final class Obstacles {

        static final Block SLIME = GameRegistry.findBlock("etfuturum", "slime");
        static final Block HONEY = GameRegistry.findBlock("etfuturum", "honey_block");
    }

    static boolean obstruction(Block block) {
        return block == Obstacles.SLIME || block == Obstacles.HONEY;
    }

    private static Block COBBLE;
    final int kind;
    final boolean tangled;
    @SideOnly(Side.CLIENT)
    private IIcon top;

    public static void register() {
        COBBLE = new WrongDeepslate(5, false);
        for (int i = 0; i < 5; i++) {
            FREE[i] = new WrongDeepslate(i, false);
            BOUND[i] = new WrongDeepslate(i, true);
        }
        DeepslateShapes.register(FREE[0], COBBLE);
        if (!Config.wrongDeepslate) return;
        GameRegistry.addSmelting(COBBLE, new ItemStack(FREE[0]), 1);
        GameRegistry.addSmelting(FREE[1], new ItemStack(Items.diamond), 1);
        GameRegistry.addSmelting(FREE[2], new ItemStack(Items.emerald), 1);
        GameRegistry.addSmelting(FREE[3], new ItemStack(Items.gold_ingot), 1);
    }

    private WrongDeepslate(int kind, boolean tangled) {
        super(Material.rock);
        this.kind = kind;
        this.tangled = tangled;
        setStepSound(soundTypeStone);
        setHardness(tangled ? -1 : kind == 4 ? 7 : kind == 0 ? 2.5F : 3);
        setResistance(tangled ? 3600000 : 10);
        setHarvestLevel("pickaxe", kind == 4 ? 3 : kind == 0 || kind == 5 ? 0 : 2);
        String name = kind == 5 ? "wrong_deepslate_cobbled"
            : kind == 0 ? (tangled ? "wrong_deepslate_tangled" : "wrong_deepslate")
                : (tangled ? "tangled_" : "") + "wrong_deepslate_ore_" + ORES[kind];
        String texture = kind == 5 ? "cobbled_wrong_deepslate"
            : (tangled ? "tangled_" : "") + "wrong_deepslate" + (kind == 0 ? "" : "_" + ORES[kind] + "_ore");
        setBlockName("mobrewindsm." + name);
        setBlockTextureName("mobrewindsm:" + texture);
        if (Config.wrongDeepslate && (kind != 4 || Config.invulnerite)) setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(this, name);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        if (kind == 0) top = register.registerIcon(getTextureName() + "_top");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        return kind == 0 && side <= 1 ? top : blockIcon;
    }

    @Override
    public int getMobilityFlag() {
        return tangled ? 2 : 0;
    }

    @Override
    protected boolean canSilkHarvest() {
        return !tangled && kind != 4;
    }

    @Override
    public void onBlockClicked(World world, int x, int y, int z, EntityPlayer player) {
        if (!Config.invulnerite || tangled || kind != 4 || world.isRemote) return;
        ItemStack stack = player.getHeldItem();
        if (stack == null || stack.getItem() == Items.golden_pickaxe
            || stack.getItem()
                .getDigSpeed(stack, this, 0) < 8)
            player.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 200, 1));
    }

    @Override
    public int getExpDrop(IBlockAccess world, int meta, int fortune) {
        return tangled || kind == 0 || kind == 5 ? 0
            : 6 + ((world instanceof World w) ? w.rand : new Random()).nextInt(9);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        if (tangled) return drops;
        ItemStack stack;
        switch (kind == 4 && !Config.invulnerite ? 0 : kind) {
            case 1 -> stack = new ItemStack(Items.diamond, 2 + world.rand.nextInt(2));
            case 2 -> stack = new ItemStack(Items.emerald, 3 + world.rand.nextInt(2));
            case 3 -> {
                Item raw = GameRegistry.findItem("etfuturum", "raw_ore");
                stack = raw == null ? new ItemStack(Blocks.gold_ore) : new ItemStack(raw, 1, 2);
                stack.stackSize = 2 + world.rand.nextInt(2);
            }
            case 4 -> stack = new ItemStack(
                Invulnerite.NUGGET,
                (7 + world.rand.nextInt(5)) * Math.max(1, world.rand.nextInt(fortune + 2)));
            default -> stack = new ItemStack(COBBLE);
        }
        drops.add(stack);
        return drops;
    }
}
