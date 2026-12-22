package industries.angelic.mobrewindsm.common.steel;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;
import industries.angelic.mobrewindsm.common.wild.Quakes;
import industries.angelic.mobrewindsm.common.wild.WildMobs;

public final class Steel {

    public static final Alloy SET = new Alloy(
        "resisteel",
        "resisteel",
        "Modelresisteel_armor_1",
        2,
        1261,
        6,
        6,
        6,
        4,
        5,
        3,
        8,
        3,
        1,
        9,
        new int[] { 3, 7, 4, 3 },
        .05);
    public static final Block BLOCK = new Block(Material.iron) {}.setBlockName("mobrewindsm.resisteel_block")
        .setBlockTextureName("mobrewindsm:resisteel_block")
        .setHardness(7)
        .setResistance(10)
        .setStepSound(Block.soundTypeMetal);
    public static final Morgenstern MACE = new Morgenstern(SET.ingot);

    public static void register() {
        SET.register(Config.resisteel);
        GameRegistry.registerBlock(BLOCK, "resisteel_block");
        if (Config.resisteel) BLOCK.setCreativeTab(CreativeTabs.tabBlock);
        Alloy.register(MACE, "morgenstern", Config.morgenstern ? CreativeTabs.tabCombat : null);
        new ShellEffects.Effect(Config.resisteelSlowPotionId, "resisteel_slowness_effect", 0x607585, true)
            .func_111184_a(SharedMonsterAttributes.movementSpeed, "042408d4-eff1-3f41-a3a1-fdd62ede31a5", -.06, 2);
        new ShellEffects.Effect(Config.resisteelDamagePotionId, "resisteel_damage_boost", 0xa0bac4, false)
            .func_111184_a(SharedMonsterAttributes.attackDamage, "0f4cf802-4cb7-357f-b0d5-4cfa4d063434", 1, 0);
        new ShellEffects.Effect(Config.morgensternSlowPotionId, "morgenstern_slowness_effect", 0x545459, true)
            .func_111184_a(SharedMonsterAttributes.movementSpeed, "ccd4cc8c-3197-3b8e-9179-4548ad66873f", -.05, 2);
        MinecraftForge.EVENT_BUS.register(new Steel());
    }

    public static void recipes() {
        Morgenstern.enchantments();
        if (!Config.resisteel) return;
        Item i = SET.ingot;
        if (Config.wroughts) GameRegistry.addRecipe(
            new ItemStack(i, 2),
            "is",
            "so",
            'i',
            Items.iron_ingot,
            's',
            WildMobs.SCALE,
            'o',
            Blocks.obsidian);
        GameRegistry.addRecipe(new ItemStack(BLOCK), "iii", "iii", "iii", 'i', i);
        GameRegistry.addShapelessRecipe(new ItemStack(i, 9), BLOCK);
        SET.tools(new ItemStack(Items.stick));
        GameRegistry.addRecipe(new ItemStack(SET.armor[0]), "iii", "i i", 'i', i);
        GameRegistry.addRecipe(new ItemStack(SET.armor[1]), "i i", "iii", "iii", 'i', i);
        GameRegistry.addRecipe(new ItemStack(SET.armor[2]), "iii", "i i", "i i", 'i', i);
        GameRegistry.addRecipe(new ItemStack(SET.armor[3]), "i i", "i i", 'i', i);
        if (Config.morgenstern && Config.quakes && Config.wroughts) GameRegistry
            .addRecipe(new ItemStack(MACE), "sss", "sbs", " q ", 's', WildMobs.SCALE, 'b', BLOCK, 'q', Quakes.BONE);
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (e.worldObj.isRemote || e.ticksExisted % 10 != 0) return;
        ItemStack held = e.getHeldItem();
        Item item = held == null ? null : held.getItem();
        boolean refresh = e.ticksExisted % 30 == 0;
        if (Config.morgenstern && item == MACE && refresh) Morgenstern.weigh(e, held);
        if (!Config.resisteel) return;
        int count = SET.count(e);
        if (count > 0) {
            e.addPotionEffect(new PotionEffect(Config.defenceBoostPotionId, 11, count - 1, true));
            e.addPotionEffect(new PotionEffect(Config.resisteelSlowPotionId, 11, count - 1, true));
        }
        if (e.isSneaking() && SET.tool(item) && ShellEffects.effectiveArmor(e) >= 25) {
            e.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 11, 2, true));
            e.addPotionEffect(new PotionEffect(Config.resisteelSlowPotionId, 11, 8, true));
        }
        if (!refresh) return;
        int bonus = item == SET.sword ? ((int) ShellEffects.effectiveArmor(e) - 20) / 2 : 0;
        if (bonus > 0) e.addPotionEffect(new PotionEffect(Config.resisteelDamagePotionId, 60, bonus - 1, true));
        else if (e.isPotionActive(Config.resisteelDamagePotionId)) e.removePotionEffect(Config.resisteelDamagePotionId);
    }

    @SubscribeEvent
    public void describe(ItemTooltipEvent event) {
        Item item = event.itemStack.getItem();
        String key = item == MACE ? "morgenstern.desc"
            : item == SET.sword ? "resisteel.sword" : SET.tool(item) ? "resisteel.tool" : null;
        for (Item piece : SET.armor) if (piece == item) key = "resisteel.worn";
        if (key != null) event.toolTip.add(StatCollector.translateToLocal("item.mobrewindsm." + key));
    }
}
