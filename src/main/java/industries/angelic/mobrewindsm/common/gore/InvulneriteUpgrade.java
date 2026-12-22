package industries.angelic.mobrewindsm.common.gore;

import java.util.Arrays;
import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.grave.GraveRitual;

public final class InvulneriteUpgrade extends ShapelessRecipes {

    static final Item TEMPLATE = new Item() {

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("item.mobrewindsm.invulnerite_upgrade_template.desc"));
        }
    }.setCreativeTab(CreativeTabs.tabMaterials);

    private final Item base;

    private InvulneriteUpgrade(Item input, Item result) {
        super(
            Invulnerite.unbreakable(new ItemStack(result)),
            Arrays.asList(
                new ItemStack(TEMPLATE),
                new ItemStack(input, 1, OreDictionary.WILDCARD_VALUE),
                new ItemStack(Invulnerite.CHUNK)));
        base = input;
    }

    public static void registerRecipes() {
        if (!Config.invulnerite) return;
        RecipeSorter.register(
            "mobrewindsm:invulnerite_upgrade",
            InvulneriteUpgrade.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        if (DeferredContent.DECAYERITE && Config.graveConstructs && Config.breachers) GameRegistry
            .addShapelessRecipe(new ItemStack(Decayerite.TEMPLATE), TEMPLATE, GraveRitual.BLANK, Items.nether_star);
        if (Config.graveConstructs && Config.breachers) {
            Item ingot = GameRegistry.findItem("etfuturum", "netherite_ingot");
            Item smithing = GameRegistry.findItem("etfuturum", "netherite_upgrade_smithing_template");
            if (smithing != null && ingot != null) GameRegistry.addRecipe(
                new ItemStack(smithing),
                "nnn",
                "iti",
                " n ",
                'n',
                Blocks.netherrack,
                'i',
                ingot,
                't',
                GraveRitual.BLANK);
            GameRegistry.addShapelessRecipe(
                new ItemStack(TEMPLATE),
                ingot == null ? Items.diamond : ingot,
                GraveRitual.BLANK,
                Invulnerite.NUGGET);
        } else GameRegistry.addRecipe(
            new ItemStack(TEMPLATE),
            "ene",
            "fbf",
            " s ",
            'e',
            Items.fermented_spider_eye,
            'n',
            Invulnerite.NUGGET,
            'f',
            Items.rotten_flesh,
            'b',
            Items.bone,
            's',
            Blocks.stonebrick);
        for (String slot : new String[] { "sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate",
            "leggings", "boots" }) {
            Item input = GameRegistry.findItem("etfuturum", "netherite_" + (slot.equals("shovel") ? "spade" : slot));
            if (input == null) input = GameRegistry.findItem("minecraft", "diamond_" + slot);
            boolean armor = input instanceof net.minecraft.item.ItemArmor;
            if (armor && !Config.invulneriteArmor) continue;
            Item result = GameRegistry.findItem(MobRewindSM.MODID, "invulnerite_" + (armor ? "armor_" : "") + slot);
            GameRegistry.addRecipe(new InvulneriteUpgrade(input, result));
        }
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack out = super.getCraftingResult(grid);
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack gear = grid.getStackInSlot(i);
            if (gear == null || gear.getItem() != base) continue;
            if (gear.hasTagCompound()) out.setTagCompound(
                (NBTTagCompound) gear.getTagCompound()
                    .copy());
            break;
        }
        return Invulnerite.unbreakable(out);
    }
}
