package industries.angelic.mobrewindsm.common.wild;

import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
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
import industries.angelic.mobrewindsm.common.grave.GraveRitual;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;
import xonin.backhand.api.core.BackhandUtils;

public final class Cold {

    public static final Item CRYSTAL = material("frost_crystal"), ESSENCE = material("freezing_essence"),
        BLANK = material("blank_totem");
    public static final Item TOTEM = new Item() {

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.uncommon;
        }
    }.setMaxStackSize(1)
        .setMaxDamage(256)
        .setTextureName("mobrewindsm:totem_of_freezing")
        .setUnlocalizedName("mobrewindsm.totem_of_freezing");

    private static final String CHILL = "mobrewindsm.frozenTicks", BASE = "mobrewindsm.beforeFrostbite";
    private static final UUID SLOW = UUID.fromString("044298ea-5eb0-4932-ac3a-fbb3880392fa");
    private static final UUID FLESH = UUID.fromString("67143747-db94-416c-aa9b-06bf08015ced");
    private static final DamageSource FREEZING = new DamageSource("mobrewindsm.freeze").setDamageBypassesArmor();
    private static final boolean BACKHAND = Loader.isModLoaded("backhand");

    private final Potion frostbite = new ShellEffects.Effect(Config.frostbitePotionId, "frostbite", 0x4a98ff, true);
    private final Potion loss = new ShellEffects.Effect(
        Config.frostbiteLossPotionId,
        "frostbite_health_reduction",
        0x98caff,
        true).func_111184_a(SharedMonsterAttributes.maxHealth, "4fbb0c98-72a3-36d2-b925-7b98f46f5c18", -1, 0);

    private Cold() {}

    private static Item material(String name) {
        return new Item().setTextureName("mobrewindsm:" + name)
            .setUnlocalizedName("mobrewindsm." + name);
    }

    public static void register() {
        EntityRegistry.registerModEntity(IceMob.Frost.class, "frost", 34, MobRewindSM.instance, 64, 3, true);
        EntityRegistry.registerModEntity(IceMob.Freeze.class, "freeze", 35, MobRewindSM.instance, 96, 3, true);
        EntityRegistry
            .registerModEntity(FreezingShot.class, "freezing_projectile", 36, MobRewindSM.instance, 64, 1, true);
        Replacements.own("mobrewindsm.frost", IceMob.Frost.class, IceMob.BRAIN);
        Replacements.own("mobrewindsm.freeze", IceMob.Freeze.class, IceMob.BRAIN);
        WildMobs.egg(
            "frost",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "frost",
                -9658959,
                -1,
                IceMob.Frost::new,
                () -> Config.spawnEggs && Config.frosts));
        WildMobs.egg(
            "freeze",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "freeze",
                -12092247,
                -1575169,
                IceMob.Freeze::new,
                () -> Config.spawnEggs && Config.freezes));
        if (DeferredContent.TOTEMS) {
            GameRegistry.registerItem(CRYSTAL, "frost_crystal");
            GameRegistry.registerItem(ESSENCE, "freezing_essence");
            GameRegistry.registerItem(BLANK, "blank_totem");
            GameRegistry.registerItem(TOTEM, "totem_of_freezing");
            if (Config.frosts) CRYSTAL.setCreativeTab(CreativeTabs.tabMaterials);
            if (Config.freezes) ESSENCE.setCreativeTab(CreativeTabs.tabMaterials);
            TOTEM.setCreativeTab(CreativeTabs.tabCombat);
            BLANK.setCreativeTab(CreativeTabs.tabMaterials);
        }
        MinecraftForge.EVENT_BUS.register(new Cold());
    }

    public static void recipes() {
        if (!Config.graveConstructs) return;
        Block stone = GameRegistry.findBlock("etfuturum", "chiseled_deepslate");
        GameRegistry.addRecipe(
            new ItemStack(BLANK),
            "fsf",
            "rfr",
            " b ",
            'f',
            GraveRitual.FLESH,
            's',
            stone == null ? new ItemStack(Blocks.stonebrick, 1, 3) : new ItemStack(stone),
            'r',
            Items.rotten_flesh,
            'b',
            GraveRitual.boneBlock());
        if (Config.frosts && Config.freezes)
            GameRegistry.addRecipe(new ItemStack(TOTEM), "eee", "cbc", " c ", 'e', ESSENCE, 'b', BLANK, 'c', CRYSTAL);
    }

    private static boolean supportedTotem(ItemStack item) {
        return DeferredContent.TOTEMS && item != null
            && (item.getItem() == TOTEM || NetherGear.totem(item.getItem()) || Relics.totem(item.getItem()));
    }

    public static boolean canCoat(ItemStack item) {
        return Config.graveConstructs && supportedTotem(item) && !coated(item);
    }

    public static void coat(ItemStack item) {
        if (!item.hasTagCompound()) item.setTagCompound(new NBTTagCompound());
        item.getTagCompound()
            .setString("CoatingApplied", "SLFlesh");
    }

    static boolean coated(ItemStack item) {
        return item.hasTagCompound() && "SLFlesh".equals(
            item.getTagCompound()
                .getString("CoatingApplied"));
    }

    @Optional.Method(modid = "backhand")
    private static ItemStack offhand(EntityPlayer player) {
        return BackhandUtils.getOffhandItem(player);
    }

    @Optional.Method(modid = "backhand")
    private static void clearOffhand(EntityPlayer player) {
        BackhandUtils.setPlayerOffhandItem(player, null);
    }

    static boolean freeHand(EntityPlayer player) {
        return !BACKHAND || offhand(player) == null;
    }

    public static ItemStack otherHand(EntityPlayer player) {
        return BACKHAND ? offhand(player) : null;
    }

    static ItemStack equipped(EntityPlayer player) {
        return BACKHAND ? offhand(player) : player.inventory.mainInventory[8];
    }

    static void wear(EntityPlayer player, ItemStack stack) {
        stack.damageItem(1, player);
        if (stack.stackSize <= 0) {
            if (BACKHAND) clearOffhand(player);
            else player.inventory.setInventorySlotContents(8, null);
        }
    }

    private static ItemStack totem(EntityPlayer player) {
        if (!DeferredContent.TOTEMS) return null;
        ItemStack held = equipped(player);
        return held != null && held.getItem() == TOTEM && held.stackSize > 0 ? held : null;
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void tooltip(ItemTooltipEvent event) {
        if (!DeferredContent.TOTEMS) return;
        if (Relics.totem(event.itemStack.getItem())) {
            if (!coated(event.itemStack)) return;
            if (event.itemStack.getItem() == Relics.undying)
                event.toolTip.add(StatCollector.translateToLocal("mobrewindsm.totem.reusable"));
        } else if (NetherGear.totem(event.itemStack.getItem())) {
            event.toolTip.add(
                StatCollector
                    .translateToLocal(BACKHAND ? "mobrewindsm.totem.offhand.extra" : "mobrewindsm.totem.hotbar.extra"));
            event.toolTip.add(
                StatCollector.translateToLocal(
                    event.itemStack.getItem() == NetherGear.SEETHING ? "mobrewindsm.totem.seething"
                        : "mobrewindsm.totem.repulsion"));
        } else if (event.itemStack.getItem() != TOTEM) return;
        else event.toolTip
            .add(StatCollector.translateToLocal(BACKHAND ? "mobrewindsm.totem.offhand" : "mobrewindsm.totem.hotbar"));
        if (coated(event.itemStack)) event.toolTip.add(StatCollector.translateToLocal("mobrewindsm.totem.flesh"));
    }

    static void chill(EntityLivingBase e, int count, int threshold) {
        if (e.worldObj.isRemote || e instanceof IceMob.Frost) return;
        NBTTagCompound data = e.getEntityData();
        int current = data.getInteger(CHILL);
        if (current < threshold) data.setInteger(CHILL, current + count);
    }

    @SubscribeEvent
    public void hit(LivingHurtEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (e.worldObj.isRemote || event.ammount <= 0) return;
        if (event.source.getEntity() instanceof IceMob.Freeze && e.getRNG()
            .nextBoolean()) chill(e, 100, 400);
        if (!DeferredContent.TOTEMS || !(event.source.getEntity() instanceof EntityPlayer player) || e == player)
            return;
        ItemStack stack = totem(player);
        if (stack == null) return;
        e.addPotionEffect(new PotionEffect(frostbite.id, 200, coated(stack) ? 1 : 0));
        wear(player, stack);
    }

    @SubscribeEvent
    public void update(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (!(e.worldObj instanceof WorldServer world)) return;
        NBTTagCompound data = e.getEntityData();
        int frozen = data.getInteger(CHILL);
        if (DeferredContent.TOTEMS && e instanceof EntityPlayer player && e.ticksExisted % 10 == 0) {
            ItemStack stack = totem(player);
            ItemStack active = equipped(player);
            boolean boosted = Config.graveConstructs && supportedTotem(active) && coated(active);
            IAttributeInstance max = e.getEntityAttribute(SharedMonsterAttributes.maxHealth);
            AttributeModifier penalty = max.getModifier(FLESH);
            if (boosted && penalty == null) {
                max.applyModifier(new AttributeModifier(FLESH, "Semi-Living totem", -1, 0).setSaved(false));
                if (e.getHealth() > e.getMaxHealth()) e.setHealth(e.getMaxHealth());
            }
            if (!boosted && penalty != null) max.removeModifier(penalty);
            if (stack != null && e.ticksExisted % 20 == 0) {
                if (boosted && frozen > 0) e.addPotionEffect(new PotionEffect(Potion.regeneration.id, 100));
                if (boosted) e.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 100));
                if (frozen > 0) frozen = 1;
                e.removePotionEffect(frostbite.id);
                e.removePotionEffect(loss.id);
            }
        }
        if (frozen > 0) {
            frozen = e.isBurning() ? 0 : Math.max(0, frozen - 2);
            IAttributeInstance speed = e.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            if (speed != null) {
                AttributeModifier old = speed.getModifier(SLOW);
                double amount = -.05 * Math.min(140, frozen) / 140.0;
                if (old != null && old.getAmount() != amount) speed.removeModifier(old);
                if (frozen > 0 && speed.getModifier(SLOW) == null)
                    speed.applyModifier(new AttributeModifier(SLOW, "Freezing", amount, 0).setSaved(false));
            }
            if (frozen > 0) {
                data.setInteger(CHILL, frozen);
                if (e.ticksExisted % 5 == 0)
                    world.func_147487_a("snowshovel", e.posX, e.posY + e.height * .5, e.posZ, 2, .22, .3, .22, .02);
                if (frozen >= 140 && e.ticksExisted % 40 == 0) e.attackEntityFrom(FREEZING, 1);
            } else data.removeTag(CHILL);
        }
        PotionEffect active = e.getActivePotionEffect(frostbite);
        if (active == null) {
            if (data.hasKey(BASE)) {
                data.removeTag(BASE);
                e.removePotionEffect(loss.id);
            }
            return;
        }
        if (!data.hasKey(BASE)) data.setFloat(BASE, e.getMaxHealth());
        if (e.ticksExisted % 40 != 0) return;
        int level = active.getAmplifier() + 1;
        e.attackEntityFrom(FREEZING, level);
        if (e.getMaxHealth() > data.getFloat(BASE) / (1 + .2 * level) && e.getMaxHealth() > 1) {
            PotionEffect old = e.getActivePotionEffect(loss);
            e.addPotionEffect(
                new PotionEffect(loss.id, active.getDuration(), old == null ? 0 : old.getAmplifier() + 1, true));
            if (e.getHealth() > e.getMaxHealth()) e.setHealth(e.getMaxHealth());
        }
    }
}
