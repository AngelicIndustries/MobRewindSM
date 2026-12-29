package industries.angelic.mobrewindsm.common.steel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.living.Impact;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;
import industries.angelic.mobrewindsm.common.wild.BehemothBlade;
import industries.angelic.mobrewindsm.common.wild.Burrowers;
import industries.angelic.mobrewindsm.common.wild.Cold;
import industries.angelic.mobrewindsm.common.wild.ToolCoatings;

public final class DeepAlloy {

    public static final Alloy SET = new Alloy(
        "deep_alloy",
        "deep_alloy_armor",
        "Modeldeep_alloy_armor",
        4,
        2031,
        15,
        9,
        4,
        9,
        9,
        4,
        10,
        3,
        2,
        5,
        new int[] { 5, 10, 8, 5 },
        0);
    public static final Item VEIN = new Item() {

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.uncommon;
        }
    };

    public static void register() {
        SET.register(Config.deepAlloy);
        Alloy.register(VEIN, "warden_vein", Config.deepAlloy ? CreativeTabs.tabMaterials : null);
        new ShellEffects.Effect(Config.wardensMightPotionId, "wardens_might", 0x228a94, false)
            .func_111184_a(SharedMonsterAttributes.attackDamage, "cfe192c1-8773-3eca-9460-a720edb3c7a7", .2, 2)
            .func_111184_a(SharedMonsterAttributes.maxHealth, "25c0a76b-18a6-3acf-8346-24efbefacea0", 3, 0);
        if (Config.deepAlloy) MinecraftForge.EVENT_BUS.register(new DeepAlloy());
    }

    private static Item findItem(String key) {
        int split = key.indexOf(':');
        if (split < 1 || split == key.length() - 1) return null;
        return GameRegistry.findItem(key.substring(0, split), key.substring(split + 1));
    }

    private static List<ItemStack> ingredients(String[] keys, String... ores) {
        List<ItemStack> stacks = new ArrayList<>();
        for (String key : keys) {
            Item item = findItem(key);
            if (item != null) stacks.add(new ItemStack(item));
        }
        for (String ore : ores) for (ItemStack stack : OreDictionary.getOres(ore)) if (stacks.stream()
            .noneMatch(stack::isItemEqual)) stacks.add(stack.copy());
        return stacks;
    }

    private static ItemStack echoShardOutput() {
        String key = Config.echoShardOutput.trim();
        if ("off".equalsIgnoreCase(key)) return null;
        if ("auto".equalsIgnoreCase(key)) {
            // An ore entry can be a pack substitute. Only auto-craft items registered as Echo Shards.
            for (ItemStack stack : ingredients(
                new String[] { "etfuturum:echo_shard", "minecraft:echo_shard" },
                "shardEcho",
                "echoShard")) {
                if (stack.getItemDamage() == OreDictionary.WILDCARD_VALUE || stack.getMaxStackSize() < 8) continue;
                String name = Item.itemRegistry.getNameForObject(stack.getItem());
                if (name != null && (name.endsWith(":echo_shard") || name.endsWith(":echoShard"))) return stack;
            }
            return null;
        }
        Item item = findItem(key);
        if (item != null) {
            ItemStack output = new ItemStack(item);
            if (output.getMaxStackSize() >= 8) return output;
        }
        MobRewindSM.LOG.warn("Cannot craft eight of echoShardOutput '{}'. Skipping the Echo Shard recipe.", key);
        return null;
    }

    private static void echoShardRecipe() {
        ItemStack output = echoShardOutput();
        if (output == null) return;
        output.stackSize = 8;
        for (ItemStack amethyst : ingredients(
            new String[] { "etfuturum:amethyst_shard", "minecraft:amethyst_shard" },
            "shardAmethyst"))
            if (amethyst.getItem() != output.getItem())
                GameRegistry.addRecipe(output.copy(), "aaa", "ava", "aaa", 'a', amethyst, 'v', VEIN);
    }

    public static void recipes() {
        if (!Config.deepAlloy) return;
        echoShardRecipe();
        Item ingot = SET.ingot;
        for (ItemStack shard : ingredients(Config.echoShards, "shardEcho", "echoShard")) {
            SET.tools(shard);
            if (Config.resisteel && Config.gorgers)
                GameRegistry.addShapelessRecipe(new ItemStack(ingot, 2), Steel.SET.ingot, VEIN, shard, Burrowers.BILE);
        }
        for (ItemStack catalyst : ingredients(Config.sculkCatalysts, "sculkCatalyst")) {
            GameRegistry.addRecipe(new ItemStack(SET.armor[0]), "cic", "i i", 'i', ingot, 'c', catalyst);
            GameRegistry.addRecipe(new ItemStack(SET.armor[1]), "i i", "ici", "cic", 'i', ingot, 'c', catalyst);
            GameRegistry.addRecipe(new ItemStack(SET.armor[2]), "iii", "i i", "c c", 'i', ingot, 'c', catalyst);
            GameRegistry.addRecipe(new ItemStack(SET.armor[3]), "i i", "c c", 'i', ingot, 'c', catalyst);
        }
    }

    @SubscribeEvent
    public void drop(LivingDropsEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (e.worldObj.isRemote || e instanceof EntityPlayer) return;
        String name = EntityList.getEntityString(e);
        for (String source : Config.wardenSources) if (source.equalsIgnoreCase(name)) {
            event.drops.add(
                new EntityItem(
                    e.worldObj,
                    e.posX,
                    e.posY,
                    e.posZ,
                    new ItemStack(
                        VEIN,
                        1 + e.getRNG()
                            .nextInt(3))));
            break;
        }
    }

    @SubscribeEvent
    public void might(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (e.worldObj.isRemote || e.ticksExisted % 20 != 0) return;
        int n = e.isPotionActive(Potion.blindness) ? SET.count(e) : 0;
        int id = Config.wardensMightPotionId;
        PotionEffect active = e.getActivePotionEffect(Potion.potionTypes[id]);
        // PotionEffect.combine keeps the higher amplifier when pieces come off.
        if (active != null && active.getAmplifier() >= n) e.removePotionEffect(id);
        if (n > 0) e.addPotionEffect(new PotionEffect(id, 200, n - 1, true));
        if (active != null && e.getHealth() > e.getMaxHealth()) e.setHealth(e.getMaxHealth());
    }

    private static boolean tool(Item item) {
        return item == SET.sword || SET.tool(item);
    }

    private static boolean piece(Item item) {
        for (Item armor : SET.armor) if (item == armor) return true;
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void restore(LivingDeathEvent event) {
        if (!(event.source.getEntity() instanceof EntityLivingBase killer)
            || !(killer.worldObj instanceof WorldServer world)) return;
        for (int slot = 0; slot <= 5; slot++) {
            ItemStack gear = slot < 5 ? killer.getEquipmentInSlot(slot)
                : killer instanceof EntityPlayer p ? Cold.otherHand(p) : null;
            if (gear == null) continue;
            int repairs = slot == 0 && tool(gear.getItem())
                || slot > 0 && slot < 5 && gear.getItem() == SET.armor[4 - slot] ? 1 : 0;
            if (killer instanceof EntityPlayer p && ToolCoatings.repairOnKill(gear, p)) repairs++;
            if (repairs == 0) continue;
            for (int i = 0; i < repairs; i++) gear.setItemDamage(
                Math.max(
                    0,
                    gear.getItemDamage() - 3
                        - killer.getRNG()
                            .nextInt(2)));
            Impact.soul(killer, slot);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void mine(BlockEvent.BreakEvent event) {
        EntityPlayer p = event.getPlayer();
        if (p == null || event.world.isRemote) return;
        ItemStack held = p.getHeldItem();
        if (held != null && tool(held.getItem())) experience(p, held, 0);
    }

    static void experience(EntityPlayer p, ItemStack stack, int minimum) {
        if (!Config.deepAlloy || p.capabilities.isCreativeMode) return;
        int bonus = EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune.effectId, stack);
        p.addExperience(
            minimum + p.getRNG()
                .nextInt(2) + bonus);
        p.playSound(
            ModernSound.EXPERIENCE.id,
            .05F,
            .8F + p.getRNG()
                .nextFloat() * .2F);
    }

    public static boolean critical(EntityPlayer p) {
        return p.fallDistance > 0 && !p.onGround
            && !p.isOnLadder()
            && !p.isInWater()
            && !p.isPotionActive(Potion.blindness)
            && p.ridingEntity == null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void swing(AttackEntityEvent event) {
        EntityPlayer p = event.entityPlayer;
        if (!(p.worldObj instanceof WorldServer world) || !(event.target instanceof EntityLivingBase)
            || p.getHeldItem() == null
            || p.getHeldItem()
                .getItem() != SET.sword
            || !critical(p)
            || p.getRNG()
                .nextDouble() >= .33)
            return;
        p.playSound(ModernSound.SONIC.id, 2, 1);
        Impact.sonic(p);
        Vec3 look = p.getLookVec();
        float damage = 1 + (float) p.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .getAttributeValue();
        Set<EntityLivingBase> struck = new HashSet<>();
        for (int i = 1; i <= 6 && p.isEntityAlive(); i++) {
            double x = p.posX + i * look.xCoord, y = p.posY + 1.65 + i * look.yCoord, z = p.posZ + i * look.zCoord;
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1);
            for (EntityLivingBase target : world.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
                if (target == p || !struck.add(target)
                    || BehemothBlade.pet(target, p)
                    || target instanceof EntityPlayer other && !p.canAttackPlayer(other)) continue;
                target
                    .attackEntityFrom(new EntityDamageSource("mobrewindsm.sonic", p).setDamageBypassesArmor(), damage);
            }

        }
    }

    @SubscribeEvent
    public void describe(ItemTooltipEvent event) {
        Item item = event.itemStack.getItem();
        if (piece(item)) event.toolTip.add(StatCollector.translateToLocal("item.mobrewindsm.deep_alloy.armor"));
        if (tool(item)) event.toolTip.add(StatCollector.translateToLocal("item.mobrewindsm.deep_alloy.tool"));
        if (item == SET.hoe) event.toolTip.add(StatCollector.translateToLocal("item.mobrewindsm.deep_alloy.till"));
        if (item == SET.sword) event.toolTip.add(StatCollector.translateToLocal("item.mobrewindsm.deep_alloy.crit"));
    }
}
