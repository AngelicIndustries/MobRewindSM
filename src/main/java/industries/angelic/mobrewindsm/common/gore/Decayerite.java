package industries.angelic.mobrewindsm.common.gore;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.common.living.Impact;
import industries.angelic.mobrewindsm.common.steel.DeepAlloy;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class Decayerite {

    private static final int DECAY = 88;
    public static final Item SWORD = new Invulnerite.Sword(true);
    public static final Item TEMPLATE = new Item() {

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.uncommon;
        }
    };

    static void register() {
        register("ingot", new Invulnerite.Material(true), CreativeTabs.tabMaterials);
        register("upgrade_template", TEMPLATE, CreativeTabs.tabMaterials);
        register("sword", SWORD, CreativeTabs.tabCombat);
        register("pickaxe", new Invulnerite.Pick(true), CreativeTabs.tabTools);
        register("shovel", new Invulnerite.Shovel(true), CreativeTabs.tabTools);
        register("axe", new Invulnerite.Axe(true), CreativeTabs.tabTools);
        register("hoe", new Invulnerite.Hoe(true), CreativeTabs.tabTools);
        new ShellEffects.Effect(DECAY, "decay", 0x092d18, true);
        MinecraftForge.EVENT_BUS.register(new Decayerite());
    }

    private static void register(String part, Item item, CreativeTabs tab) {
        String key = "decayerite_" + part;
        item.setTextureName("mobrewindsm:" + key)
            .setUnlocalizedName("mobrewindsm." + key)
            .setCreativeTab(tab);
        GameRegistry.registerItem(item, key);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void critical(AttackEntityEvent event) {
        EntityPlayer p = event.entityPlayer;
        ItemStack held = p.getHeldItem();
        if (p.worldObj.isRemote || held == null
            || held.getItem() != SWORD
            || !(event.target instanceof EntityLivingBase target)
            || !DeepAlloy.critical(p)) return;
        if (target instanceof EntityPlayer other && !p.canAttackPlayer(other)) return;
        int level = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, held);
        if (level > 0) target.addPotionEffect(new PotionEffect(DECAY, 60 * (1 + level), level - 1));
    }

    @SubscribeEvent
    public void weaken(LivingHurtEvent event) {
        EntityLivingBase target = event.entityLiving;
        PotionEffect effect = target.getActivePotionEffect(Potion.potionTypes[DECAY]);
        if (effect == null || target.worldObj.isRemote) return;
        event.ammount *= 1.1F + .1F * effect.getAmplifier();
        if (target.isPotionActive(Potion.resistance)) target.removePotionEffect(Potion.resistance.id);
    }

    @SubscribeEvent
    public void particles(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase target = event.entityLiving;
        if (!(target.worldObj instanceof WorldServer world) || !target.isPotionActive(DECAY)) return;
        if (world.rand.nextDouble() < .06) Impact.decay(target);
        if (world.rand.nextDouble() < .25) world.func_147487_a(
            "largesmoke",
            target.posX,
            target.posY + .8 * target.height,
            target.posZ,
            1 + world.rand.nextInt(2),
            target.width * .1,
            .2,
            target.width * .1,
            .1);
    }

    @SubscribeEvent
    public void tooltip(ItemTooltipEvent event) {
        if (event.itemStack.getItem() == SWORD)
            event.toolTip.add(StatCollector.translateToLocal("item.mobrewindsm.decayerite_sword.desc"));
    }
}
