package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;

public final class WretchedGear {

    public static final Claymore CLAYMORE = new Claymore();
    public static final Item BARRIER = new Item() {

        @Override
        public EnumAction getItemUseAction(ItemStack stack) {
            return EnumAction.block;
        }

        @Override
        public int getMaxItemUseDuration(ItemStack stack) {
            return 72000;
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (Config.wretchedGear) player.setItemInUse(stack, getMaxItemUseDuration(stack));
            return stack;
        }

        @Override
        public boolean getIsRepairable(ItemStack stack, ItemStack material) {
            return material.getItem() == WildMobs.FANG;
        }
    }.setFull3D()
        .setUnlocalizedName("mobrewindsm.forlorn_barrier")
        .setTextureName("mobrewindsm:forlorn_barrier")
        .setMaxStackSize(1)
        .setMaxDamage(1008);

    private WretchedGear() {}

    public static void register() {
        GameRegistry.registerItem(CLAYMORE, "wretched_claymore");
        GameRegistry.registerItem(BARRIER, "forlorn_barrier");
        EntityRegistry.registerModEntity(FangShot.class, "wretched_tooth", 29, MobRewindSM.instance, 64, 1, true);
        EntityRegistry.registerModEntity(
            FangShot.Cleaving.class,
            "wretched_tooth_cleaving",
            30,
            MobRewindSM.instance,
            64,
            1,
            true);
        MinecraftForge.EVENT_BUS.register(new WretchedGear());
        if (Config.wretchedGear) {
            CLAYMORE.setCreativeTab(CreativeTabs.tabCombat);
            BARRIER.setCreativeTab(CreativeTabs.tabCombat);
        }
    }

    public static void recipes() {
        if (!Config.wretchedGear || !Config.wretches) return;
        Item darkness = GameRegistry.findItem("alexscaves", "pure_darkness");
        Item shield = GameRegistry.findItem("battlegear2", "shield.iron");
        GameRegistry.addRecipe(
            new ItemStack(CLAYMORE),
            " ff",
            "fdf",
            "bf ",
            'f',
            WildMobs.FANG,
            'b',
            Items.bone,
            'd',
            darkness != null ? new ItemStack(darkness) : new ItemStack(Items.skull, 1, 1));
        GameRegistry.addRecipe(
            new ItemStack(BARRIER),
            "bfb",
            "fsf",
            "bfb",
            'f',
            WildMobs.FANG,
            'b',
            Items.bone,
            's',
            shield != null ? new ItemStack(shield) : new ItemStack(Blocks.iron_block));
    }

    public static boolean canCoat(ItemStack gear) {
        return Config.wretches && Config.wretchedGear
            && (gear.getItem() instanceof ItemSword || gear.getItem() instanceof ItemTool);
    }

    public static void coat(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString("CoatingApplied", "WretchedFang");
        stack.getTagCompound()
            .setInteger("WretchedFangCoating", 500);
    }

    private static int charges(ItemStack stack) {
        if (!Config.workshop || !Config.wretches
            || stack == null
            || !stack.hasTagCompound()
            || !"WretchedFang".equals(
                stack.getTagCompound()
                    .getString("CoatingApplied")))
            return 0;
        return stack.getTagCompound()
            .getInteger("WretchedFangCoating");
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void tooltip(ItemTooltipEvent event) {
        Item item = event.itemStack.getItem();
        if (item == CLAYMORE || item == BARRIER || item == WildMobs.FANG || item == WildMobs.SCALE)
            event.toolTip.add(StatCollector.translateToLocal(item.getUnlocalizedName() + ".desc"));
        int count = charges(event.itemStack);
        if (count > 0) event.toolTip.add(StatCollector.translateToLocalFormatted("mobrewindsm.fangs", count));
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void coating(LivingHurtEvent event) {
        EntityLivingBase target = event.entityLiving;
        if (!Config.wretchedGear || target.worldObj.isRemote
            || event.ammount <= 0
            || !(event.source.getSourceOfDamage() instanceof EntityLivingBase attacker)) return;
        ItemStack gear = attacker.getHeldItem();
        int left = charges(gear);
        if (left == 0 || !canCoat(gear)) return;
        if (attacker.getRNG()
            .nextFloat() < .25F
            && target.worldObj.getSavedLightValue(
                EnumSkyBlock.Block,
                MathHelper.floor_double(target.posX),
                MathHelper.floor_double(target.posY),
                MathHelper.floor_double(target.posZ)) <= 4) {
            event.ammount *= 2;
            attacker.addPotionEffect(new PotionEffect(Potion.regeneration.id, 80, 0));
            target.playSound(ModernSound.VINE_FALL.id, 1, .6F);
        }
        NBTTagCompound tag = gear.getTagCompound();
        tag.setInteger("WretchedFangCoating", left - 1);
        if (left == 1) {
            tag.removeTag("CoatingApplied");
            tag.removeTag("WretchedFangCoating");
            attacker.playSound(ModernSound.SHELL_BREAK.id, 1.5F, .6F);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void guard(LivingHurtEvent event) {
        if (!Config.wretchedGear || !(event.entityLiving instanceof EntityPlayer player)
            || player.worldObj.isRemote
            || event.source.isUnblockable()
            || event.ammount <= 0) return;
        ItemStack held = player.getHeldItem();
        if (held == null) return;
        if (held.getItem() == CLAYMORE && Claymore.guarding(player)) {
            event.ammount *= .4F;
            Claymore.charge(player);
        }
    }

    public static void block(EntityPlayer player, ItemStack held, float amount, boolean protect) {
        BlockCooldown.interrupt(player, 120);
        FangShot.volley(player, true);
        if (amount >= 3) held.damageItem(protect ? 1 : 1 + (int) amount, player);
    }
}
