package industries.angelic.mobrewindsm.common.wild;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.common.gore.Invulnerite;
import industries.angelic.mobrewindsm.common.grave.GraveRitual;

public final class Relics {

    public static final Item SHELL = material(EnumRarity.uncommon, false),
        REMAINS = material(EnumRarity.uncommon, false), ROD = material(EnumRarity.uncommon, false);
    public static final Item MELDING = material(EnumRarity.uncommon, false).setMaxStackSize(1),
        EXTINCTION = material(EnumRarity.uncommon, false).setMaxStackSize(1);
    static Item undying;
    private static final String READY = "mobrewindsm.brushReady";
    private static final Set<Item> BRUSHES = new HashSet<>();
    private static final List<ItemStack> PYRAMID = new ArrayList<>(), TRAIL = new ArrayList<>();
    private final Set<LivingHurtEvent> uses = Collections.newSetFromMap(new WeakHashMap<>());

    private static Item material(EnumRarity rarity, boolean fireproof) {
        return new Item() {

            @Override
            public EnumRarity getRarity(ItemStack stack) {
                return rarity;
            }

            @Override
            public boolean hasCustomEntity(ItemStack stack) {
                return fireproof;
            }

            @Override
            public Entity createEntity(World world, Entity original, ItemStack stack) {
                return new Invulnerite.FireproofDrop(world, original);
            }
        };
    }

    private static void register(Item item, String key, CreativeTabs tab) {
        item.setUnlocalizedName("mobrewindsm." + key)
            .setTextureName("mobrewindsm:" + key)
            .setCreativeTab(tab);
        GameRegistry.registerItem(item, key);
    }

    public static void register() {
        if (DeferredContent.TOTEMS) {
            register(MELDING, "totem_of_melding", CreativeTabs.tabCombat);
            register(EXTINCTION, "totem_of_extinction", CreativeTabs.tabCombat);
        }
        if (DeferredContent.RELICS) {
            CreativeTabs materials = CreativeTabs.tabMaterials;
            register(REMAINS, "ancient_remains", materials);
            register(ROD, "blitz_rod", materials);
            register(material(EnumRarity.rare, true), "pristinium_ingot", materials);
            register(material(EnumRarity.epic, true), "ascendant_ingot", materials);
            register(material(EnumRarity.uncommon, false), "contagium_ingot", materials);
            register(material(EnumRarity.rare, false), "eldritch_plate", materials);
            for (String name : new String[] { "undead_cortex", "enormous_ooze", "snowy_fur" })
                register(material(EnumRarity.common, false), name, materials);
            register(SHELL, "ammonite_shell", materials);
            register(
                new ItemSword(
                    EnumHelper.addToolMaterial("MOBREWINDSM_BLITZ", 3, 1561, 8, 2, 2)
                        .setRepairItem(new ItemStack(ROD))),
                "blitzblade",
                CreativeTabs.tabCombat);
            register(
                new ItemSword(
                    EnumHelper.addToolMaterial("MOBREWINDSM_VORACIOUS", 3, 1161, 8, 1, 10)
                        .setRepairItem(new ItemStack(REMAINS))),
                "voracious_blade",
                CreativeTabs.tabCombat);
        }
        if (DeferredContent.TOTEMS || DeferredContent.RELICS) MinecraftForge.EVENT_BUS.register(new Relics());
    }

    static boolean totem(Item item) {
        return DeferredContent.TOTEMS && item != null && (item == EXTINCTION || item == MELDING || item == undying);
    }

    private static Set<Item> resolve(String[] names, String ore) {
        Set<Item> values = new HashSet<>();
        for (String name : names) {
            int split = name.indexOf(':');
            if (split > 0) {
                Item item = GameRegistry.findItem(name.substring(0, split), name.substring(split + 1));
                if (item != null) values.add(item);
            }
        }
        for (ItemStack stack : OreDictionary.getOres(ore)) values.add(stack.getItem());
        return values;
    }

    public static void recipes() {
        if (DeferredContent.TOTEMS) {
            undying = GameRegistry.findItem("etfuturum", "totem_of_undying");
            if (undying != null && Config.graveConstructs && Config.serenes) GameRegistry.addRecipe(
                new ItemStack(undying),
                "ehe",
                "gbg",
                " g ",
                'e',
                Items.emerald,
                'h',
                Tranquility.HEART,
                'g',
                Items.gold_ingot,
                'b',
                Cold.BLANK);
        }
        if (!DeferredContent.RELICS) return;
        BRUSHES.addAll(resolve(new String[] { "etfuturum:brush", "minecraft:brush" }, "toolBrush"));
        for (Item shell : resolve(
            new String[] { "etfuturum:nautilus_shell", "minecraft:nautilus_shell" },
            "nautilusShell"))
            GameRegistry.addRecipe(new ItemStack(SHELL), " r ", "rsr", " r ", 'r', REMAINS, 's', shell);
        if (Config.graveConstructs && DeferredContent.TOTEMS) GameRegistry.addRecipe(
            new ItemStack(EXTINCTION),
            "bbb",
            "rtr",
            " s ",
            'b',
            GraveRitual.boneBlock(),
            'r',
            REMAINS,
            't',
            Cold.BLANK,
            's',
            SHELL);
        // Keep the two archaeology pools separate. Omit entries without an installed equivalent.
        Collections.addAll(
            PYRAMID,
            new ItemStack(Items.diamond),
            new ItemStack(Blocks.tnt),
            new ItemStack(Items.gunpowder),
            new ItemStack(Items.emerald));
        for (String sherd : new String[] { "archer", "miner", "prize", "skull" })
            optional(PYRAMID, sherd + "_pottery_sherd", 1);
        for (int n = 0; n < 2; n++) {
            Collections.addAll(
                TRAIL,
                new ItemStack(Items.emerald),
                new ItemStack(Items.wheat),
                new ItemStack(Items.wooden_hoe),
                new ItemStack(Blocks.clay),
                new ItemStack(Items.brick));
            for (int color : new int[] { 11, 4, 12, 15, 14 }) TRAIL.add(new ItemStack(Items.dye, 1, color));
        }
        for (String color : new String[] { "red", "green", "purple", "brown" }) optional(TRAIL, color + "_candle", 2);
        for (int color : new int[] { 2, 6, 11, 3, 14, 4, 10 })
            TRAIL.add(new ItemStack(Blocks.stained_glass_pane, 1, color));
        for (String key : new String[] { "spruce_hanging_sign", "oak_hanging_sign", "beetroot_seeds" })
            optional(TRAIL, key, 1);
        Collections.addAll(
            TRAIL,
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.coal),
            new ItemStack(Items.wheat_seeds),
            new ItemStack(Blocks.deadbush),
            new ItemStack(Items.flower_pot),
            new ItemStack(Items.string),
            new ItemStack(Items.lead));
    }

    private static void optional(List<ItemStack> pool, String key, int count) {
        Item item = GameRegistry.findItem("etfuturum", key);
        if (item != null) for (int i = 0; i < count; i++) pool.add(new ItemStack(item));
    }

    public static boolean brush(ItemStack stack) {
        return DeferredContent.RELICS && stack != null && BRUSHES.contains(stack.getItem());
    }

    public static void coat(ItemStack gear) {
        ToolCoatings.apply(gear, "AmmoniteShell");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void dig(PlayerInteractEvent event) {
        EntityPlayer p = event.entityPlayer;
        ItemStack held = p.getHeldItem();
        int x = event.x, y = event.y, z = event.z;
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || !brush(held)
            || !held.hasTagCompound()
            || !"AmmoniteShell".equals(
                held.getTagCompound()
                    .getString("CoatingApplied"))
            || held.getTagCompound()
                .getInteger("AmmoniteShellCoating") < 1
            || event.world.getBlock(x, y, z) != Blocks.gravel) return;
        event.setCanceled(true);
        if (!(event.world instanceof WorldServer world) || world.getTotalWorldTime() < p.getEntityData()
            .getLong(READY) || !world.canMineBlock(p, x, y, z) || !p.canPlayerEdit(x, y, z, event.face, held)) return;
        BlockEvent.BreakEvent harvest = new BlockEvent.BreakEvent(
            x,
            y,
            z,
            world,
            Blocks.gravel,
            world.getBlockMetadata(x, y, z),
            p);
        if (MinecraftForge.EVENT_BUS.post(harvest) || world.getBlock(x, y, z) != Blocks.gravel
            || !world.setBlockToAir(x, y, z)) return;
        p.getEntityData()
            .setLong(READY, world.getTotalWorldTime() + 60);
        ToolCoatings.consume(held, p, "AmmoniteShell");
        List<ItemStack> pool = p.getRNG()
            .nextBoolean() ? TRAIL : PYRAMID;
        EntityItem loot = new EntityItem(
            world,
            x + .5,
            y + .5,
            z + .5,
            pool.get(
                p.getRNG()
                    .nextInt(pool.size()))
                .copy());
        loot.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(loot);
        world.playAuxSFX(2001, x, y, z, net.minecraft.block.Block.getIdFromBlock(Blocks.gravel));
        world.func_147487_a("cloud", x + .5, y + .5, z + .5, 10, .15, .15, .15, .02);
    }

    // Et Futurum consumes its held totem during LivingHurtEvent. Return one only on confirmed consumption.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void before(LivingHurtEvent event) {
        if (undying == null || event.entityLiving.worldObj.isRemote) return;
        ItemStack stack = event.entityLiving.getHeldItem();
        if (stack != null && stack.getItem() == undying && Cold.coated(stack)) uses.add(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void after(LivingHurtEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (!(e.worldObj instanceof WorldServer world) || !uses.remove(event)
            || event.ammount != 0
            || e.getHeldItem() != null
            || !e.isPotionActive(net.minecraft.potion.Potion.regeneration)) return;
        EntityItem spent = new EntityItem(world, e.posX, e.posY, e.posZ, new ItemStack(undying));
        spent.delayBeforeCanPickup = 0;
        world.spawnEntityInWorld(spent);
        world.func_147487_a("instantSpell", e.posX + .5, e.posY + .5, e.posZ + .5, 10, .15, .15, .15, .02);
    }
}
