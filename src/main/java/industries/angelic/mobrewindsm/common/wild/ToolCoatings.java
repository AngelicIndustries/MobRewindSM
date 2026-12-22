package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.steel.DeepAlloy;

public final class ToolCoatings {

    public static final Item SACK = new Item().setUnlocalizedName("mobrewindsm.venom_sack")
        .setTextureName("mobrewindsm:venom_sack");
    public static final Item DUST = new Item().setUnlocalizedName("mobrewindsm.bowlder_dust")
        .setTextureName("mobrewindsm:bowlder_dust");
    private static final String COATING = "CoatingApplied";

    private ToolCoatings() {}

    public static void register() {
        GameRegistry.registerItem(SACK, "venom_sack");
        if (Config.viruleons) SACK.setCreativeTab(CreativeTabs.tabMaterials);
        EntityRegistry.registerModEntity(Viruleon.class, "viruleon", 55, MobRewindSM.instance, 96, 3, true);
        Replacements.own("mobrewindsm.viruleon", Viruleon.class, Viruleon.BRAIN);
        WildMobs.egg(
            "viruleon",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "viruleon",
                -12764628,
                -14638768,
                Viruleon::new,
                () -> Config.spawnEggs && Config.viruleons));
        GameRegistry.registerItem(DUST, "bowlder_dust");
        if (Config.bowlders) DUST.setCreativeTab(CreativeTabs.tabMaterials);
        EntityRegistry.registerModEntity(Bowlder.class, "bowlder", 41, MobRewindSM.instance, 64, 3, true);
        Replacements.own("mobrewindsm.bowlder", Bowlder.class, Bowlder.BRAIN);
        WildMobs.egg(
            "bowlder",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "bowlder",
                -10003909,
                -2380164,
                Bowlder::new,
                () -> Config.spawnEggs && Config.bowlders));
        MinecraftForge.EVENT_BUS.register(new ToolCoatings());
    }

    public static boolean canCoat(ItemStack gear) {
        return Config.bowlders && tool(gear);
    }

    public static boolean canVein(ItemStack stack) {
        return Config.deepAlloy && stack.isItemStackDamageable();
    }

    public static void vein(ItemStack stack) {
        apply(stack, "WardenVein");
    }

    public static boolean repairOnKill(ItemStack gear, EntityPlayer player) {
        if (!"WardenVein".equals(coating(gear))) return false;
        consume(gear, player, "WardenVein");
        return true;
    }

    public static boolean canVenom(ItemStack gear) {
        return Config.viruleons && tool(gear);
    }

    public static void venom(ItemStack gear) {
        apply(gear, "VenomSack");
    }

    public static boolean canShred(ItemStack gear) {
        return Config.crimlins && tool(gear);
    }

    private static boolean tool(ItemStack gear) {
        Item item = gear.getItem();
        return (item instanceof ItemTool || item instanceof ItemSword
            || item instanceof ItemHoe
            || !item.getToolClasses(gear)
                .isEmpty());
    }

    public static void coat(ItemStack gear) {
        apply(gear, "BowlderDust");
    }

    public static boolean canMagma(ItemStack gear) {
        return Config.hellamanders && (tool(gear)
            || gear.getItemUseAction() == net.minecraft.item.EnumAction.block && gear.isItemStackDamageable());
    }

    public static void magma(ItemStack gear) {
        apply(gear, "Magmadermis");
    }

    public static void shred(ItemStack gear) {
        apply(gear, "SerratedShred");
    }

    static void apply(ItemStack gear, String name) {
        if (!gear.hasTagCompound()) gear.setTagCompound(new NBTTagCompound());
        gear.getTagCompound()
            .setString(COATING, name);
        gear.getTagCompound()
            .setInteger(
                name + "Coating",
                "AmmoniteShell".equals(name) ? 1000
                    : "WardenVein".equals(name) ? 1500 : "VenomSack".equals(name) ? 250 : 500);
    }

    private static String coating(ItemStack gear) {
        if (!Config.workshop || gear == null || !gear.hasTagCompound()) return null;
        String name = gear.getTagCompound()
            .getString(COATING);
        if ("AmmoniteShell".equals(name) && DeferredContent.RELICS || "WardenVein".equals(name) && Config.deepAlloy
            || "VenomSack".equals(name) && Config.viruleons
            || "Magmadermis".equals(name) && Config.hellamanders
            || "BowlderDust".equals(name) && Config.bowlders
            || "SerratedShred".equals(name) && Config.crimlins) return name;
        return null;
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void tooltip(ItemTooltipEvent event) {
        ItemStack gear = event.itemStack;
        if (DeferredContent.RELICS && gear.getItem() == Relics.SHELL || gear.getItem() == DeepAlloy.VEIN
            || gear.getItem() == SACK
            || gear.getItem() == DUST
            || gear.getItem() == Inferno.SHRED
            || gear.getItem() == Inferno.SKIN)
            event.toolTip.add(
                StatCollector.translateToLocal(
                    gear.getItem()
                        .getUnlocalizedName() + ".desc"));
        String name = coating(gear);
        if (name != null) event.toolTip.add(
            StatCollector.translateToLocalFormatted(
                "mobrewindsm." + name,
                gear.getTagCompound()
                    .getInteger(name + "Coating")));
    }

    @SubscribeEvent
    public void attack(LivingHurtEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (!(victim.worldObj instanceof WorldServer world) || event.ammount <= 0) return;
        if (event.source.getEntity() instanceof Viruleon mob && mob.getRNG()
            .nextBoolean()) victim.addPotionEffect(new PotionEffect(Config.venomPotionId, 200, 1));
        if (victim instanceof EntityPlayer defender && defender.isBlocking()
            && event.source.getEntity() instanceof EntityLivingBase attacker) {
            ItemStack shield = defender.getHeldItem();
            if ("Magmadermis".equals(coating(shield))) {
                if (defender.getRNG()
                    .nextBoolean()) {
                    attacker.setFire(10);
                    shield.damageItem(
                        1 + defender.getRNG()
                            .nextInt(4),
                        defender);
                    world.func_147487_a("flame", victim.posX, victim.posY + 1.4, victim.posZ, 20, 0, 0, 0, .08);
                }
                consume(shield, defender, "Magmadermis");
            }
        }
        if (!(event.source.getSourceOfDamage() instanceof EntityPlayer player)) return;
        ItemStack gear = player.getHeldItem();
        String name = coating(gear);
        if (name == null || "AmmoniteShell".equals(name) || "WardenVein".equals(name) || !tool(gear)) return;
        String key = name + "Coating";
        int left = gear.getTagCompound()
            .getInteger(key);
        if (left <= 0) return;
        if ("VenomSack".equals(name)) {
            if (player.getRNG()
                .nextFloat() < .25F && victim.isPotionApplicable(new PotionEffect(Potion.poison.id, 1)))
                victim.addPotionEffect(new PotionEffect(Config.venomPotionId, 100));
        } else if ("Magmadermis".equals(name)) {
            event.ammount *= victim.isBurning() ? 1.2F : .5F;
            if (victim.isBurning()) {
                world.func_147487_a(
                    "instantSpell",
                    victim.posX,
                    victim.posY + 2,
                    victim.posZ,
                    8 + world.rand.nextInt(9),
                    .3,
                    .2,
                    .3,
                    .02);
                victim.playSound(ModernSound.BURN.id, 1, 1);
            }
        } else if ("SerratedShred".equals(name)) {
            if (player.getRNG()
                .nextBoolean())
                victim.addPotionEffect(new net.minecraft.potion.PotionEffect(Config.hemorrhagePotionId, 200));
        } else if (player.getRNG()
            .nextFloat() < .3F) {
                Bowlder.crumble(victim, 140, 140, 1, false);
                gear.damageItem(2, player);
            }
        world.func_147487_a("crit", victim.posX, victim.posY + 1.6, victim.posZ, 7, .15, .15, .15, .02);
        consume(gear, player, name);
    }

    static void consume(ItemStack gear, EntityPlayer player, String name) {
        String key = name + "Coating";
        int left = gear.getTagCompound()
            .getInteger(key);
        if (left <= 1) {
            gear.getTagCompound()
                .removeTag(key);
            gear.getTagCompound()
                .removeTag(COATING);
            player.addChatMessage(new ChatComponentTranslation("mobrewindsm." + name + ".worn"));
        } else gear.getTagCompound()
            .setInteger(key, left - 1);
    }
}
