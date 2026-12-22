package industries.angelic.mobrewindsm.common.trawler;

import java.util.List;
import java.util.UUID;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.AchievementPage;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.google.common.collect.Multimap;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.client.PauldronModel;

public final class TrawlerItems {

    public static final Item SHELL = new Item() {

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("item.mobrewindsm.trawler_shell.desc"));
        }
    };
    public static final Item SILK = new Item() {

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("item.mobrewindsm.dragger_silk.desc"));
        }
    };
    public static final Item PAULDRON = new Pauldron();
    public static final Achievement GRAB = new Achievement(
        "achievement.mobrewindsm.grab_that",
        "mobrewindsm.grab_that",
        0,
        0,
        Blocks.tnt,
        null);

    private TrawlerItems() {}

    public static void register() {
        register(SHELL, "trawler_shell");
        register(SILK, "dragger_silk");
        register(PAULDRON, "crushing_pauldron_chestplate");
        ItemMobSpawnEgg egg = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "trawler",
            -10264018,
            -11586546,
            Trawler::new,
            () -> Config.trawlers);
        GameRegistry.registerItem(egg, "trawler_spawn_egg");
        egg.registerDispenserBehavior();
        GameRegistry.addRecipe(new ItemStack(PAULDRON), "ss ", "ssl", " ld", 's', SHELL, 'l', Items.leather, 'd', SILK);
        GameRegistry.registerBlock(Workshop.BLOCK, "workshop");
        GameRegistry.registerTileEntity(Workshop.Inventory.class, "mobrewindsm.workshop");
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                Workshop.BLOCK,
                "lll",
                "pcp",
                "iii",
                'l',
                Items.leather,
                'p',
                "plankWood",
                'c',
                Blocks.crafting_table,
                'i',
                Items.iron_ingot));
        GRAB.registerStat();
        AchievementPage.registerAchievementPage(new AchievementPage(MobRewindSM.MODNAME, GRAB));
    }

    private static void register(Item item, String name) {
        item.setUnlocalizedName("mobrewindsm." + name);
        item.setTextureName("mobrewindsm:" + name);
        if (!(item instanceof ItemArmor)) item.setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(item, name);
    }

    private static final class Pauldron extends ItemArmor {

        private static final UUID RESIST = UUID.fromString("61bb6950-6577-4c23-bf06-8ffcc05f5311");

        Pauldron() {
            super(EnumHelper.addArmorMaterial("MOBREWINDSM_PAULDRON", 33, new int[] { 0, 4, 0, 0 }, 9), 0, 1);
            setMaxDamage(528);
        }

        @Override
        public Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack stack) {
            Multimap<String, AttributeModifier> map = super.getAttributeModifiers(stack);
            map.put(
                SharedMonsterAttributes.knockbackResistance.getAttributeUnlocalizedName(),
                new AttributeModifier(RESIST, "Pauldron", .3, 0));
            return map;
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity wearer, int slot, String type) {
            return "mobrewindsm:textures/models/armor/crushing_pauldron_layer_1.png";
        }

        @Override
        @SideOnly(Side.CLIENT)
        public ModelBiped getArmorModel(EntityLivingBase wearer, ItemStack stack, int slot) {
            return PauldronModel.worn(wearer);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("item.mobrewindsm.crushing_pauldron_chestplate.desc"));
        }
    }
}
