package industries.angelic.mobrewindsm.common.dragger;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.trawler.TrawlerItems;

public final class SilkBlock extends Block {

    private SilkBlock() {
        super(Material.cloth);
        setBlockTextureName("mobrewindsm:silk_block");
        setBlockName("mobrewindsm.silk_block");
        if (Config.draggerSilk) setCreativeTab(CreativeTabs.tabBlock);
        setStepSound(soundTypeCloth);
        setHardness(1);
    }

    public static void register() {
        SilkBlock block = new SilkBlock();
        GameRegistry.registerBlock(block, "silk_block");
        if (!Config.draggerSilk) return;
        GameRegistry.addRecipe(new ItemStack(block), "sss", "sss", "sss", 's', TrawlerItems.SILK);
        GameRegistry.addShapelessRecipe(new ItemStack(TrawlerItems.SILK, 9), block);
        MinecraftForge.EVENT_BUS.register(block);
    }

    public static boolean repairs(ItemStack stack) {
        if (!Config.draggerSilk) return false;
        Item item = stack.getItem();
        return item == Items.shears || item == Items.fishing_rod
            || item == Items.iron_helmet
            || item == Items.iron_chestplate
            || item == Items.iron_leggings
            || item == Items.iron_boots
            || item == Items.wooden_shovel
            || item == Items.wooden_axe
            || item == Items.wooden_pickaxe
            || item == Items.wooden_hoe
            || item == Items.wooden_sword
            || item == Items.stone_shovel
            || item == Items.stone_axe
            || item == Items.stone_pickaxe
            || item == Items.stone_hoe
            || item == Items.stone_sword
            || item == Items.iron_shovel
            || item == Items.iron_axe
            || item == Items.iron_pickaxe
            || item == Items.iron_hoe
            || item == Items.iron_sword;
    }

    private boolean under(EntityLivingBase mob) {
        return mob.worldObj.getBlock(
            MathHelper.floor_double(mob.posX),
            MathHelper.floor_double(mob.boundingBox.minY - .01),
            MathHelper.floor_double(mob.posZ)) == this;
    }

    @SubscribeEvent
    public void slow(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase mob = event.entityLiving;
        if (mob.onGround && under(mob)) {
            mob.motionX *= .3;
            mob.motionZ *= .3;
        }
    }

    @SubscribeEvent
    public void jump(LivingEvent.LivingJumpEvent event) {
        if (under(event.entityLiving)) event.entityLiving.motionY *= .3;
    }
}
