package industries.angelic.mobrewindsm.common.wild;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class Tranquility {

    public static final Item HEART = new Heart().setMaxStackSize(1)
        .setUnlocalizedName("mobrewindsm.heart_of_tranquility")
        .setTextureName("mobrewindsm:heart_of_tranquility");
    private static final List<ItemStack> INPUTS = new ArrayList<>();
    private static final String UNTIL = "mobrewindsm.pacifiedUntil";
    private static final AttributeModifier RANGE = new AttributeModifier(
        UUID.fromString("8a24a4d0-50ca-3797-aa9a-cb7ae5cbb8c0"),
        "Pacification",
        -.6,
        2).setSaved(false);

    private Tranquility() {}

    public static void register() {
        new ShellEffects.Effect(Config.tranquilityPotionId, "tranquility", 0xffe186, false);
        EntityRegistry.registerModEntity(Serene.class, "serene", 43, MobRewindSM.instance, 80, 3, true);
        Replacements.own("mobrewindsm.serene", Serene.class, Serene.BRAIN);
        WildMobs.egg(
            "serene",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "serene",
                -675,
                -65578,
                Serene::new,
                () -> Config.spawnEggs && Config.serenes));
        GameRegistry.registerItem(HEART, "heart_of_tranquility");
        if (Config.serenes) HEART.setCreativeTab(CreativeTabs.tabMisc);
        MinecraftForge.EVENT_BUS.register(new Tranquility());
    }

    public static void ingredients() {
        ingredients(
            GameRegistry.findItem("etfuturum", "prismarine_shard"),
            GameRegistry.findItem("etfuturum", "prismarine_crystals"));
    }

    static void ingredients(Item shard, Item crystals) {
        INPUTS.clear();
        if (!Config.serenes) return;
        List<ItemStack> hearts = new ArrayList<>();
        // Preserve ore subtypes. A wildcard can be offered but is never a recipe output.
        for (ItemStack stack : OreDictionary.getOres("heartOfTheSea")) {
            if (stack.getItem() == HEART || INPUTS.stream()
                .anyMatch(s -> OreDictionary.itemMatches(s, stack, true))) continue;
            ItemStack heart = stack.copy();
            heart.stackSize = 1;
            INPUTS.add(heart);
            if (heart.getItemDamage() != OreDictionary.WILDCARD_VALUE) hearts.add(heart);
        }
        for (String key : Config.sereneIngredients) {
            int split = key.indexOf(':');
            if (split < 1) continue;
            Item item = GameRegistry.findItem(key.substring(0, split), key.substring(split + 1));
            if (item == null || item == HEART
                || INPUTS.stream()
                    .anyMatch(s -> s.getItem() == item))
                continue;
            ItemStack stack = new ItemStack(item);
            INPUTS.add(stack);
            // Other configured items are ritual substitutes only.
            if ("etfuturum:heart_of_the_sea".equals(key) || "minecraft:heart_of_the_sea".equals(key)) hearts.add(stack);
        }
        if (shard == null || crystals == null) return;
        for (ItemStack heart : hearts) {
            ItemStack result = heart.copy();
            result.stackSize = 2;
            GameRegistry.addRecipe(
                result,
                "sds",
                "chc",
                "sls",
                's',
                shard,
                'd',
                Blocks.diamond_block,
                'c',
                crystals,
                'h',
                heart.copy(),
                'l',
                Blocks.lapis_block);
        }
    }

    static boolean hasIngredients() {
        return !INPUTS.isEmpty();
    }

    static boolean accepts(ItemStack stack) {
        if (stack == null) return false;
        for (ItemStack input : INPUTS) if (OreDictionary.itemMatches(input, stack, false)) return true;
        return false;
    }

    // Pacification is hidden and uncurable. A transient modifier avoids synchronizing a new potion
    // every tick for every living entity in a 200-block cube.
    static void aura(EntityLivingBase source, double radius, int duration, boolean monsters) {
        World world = source.worldObj;
        long expiry = world.getTotalWorldTime() + duration;
        AxisAlignedBB box = AxisAlignedBB
            .getBoundingBox(source.posX, source.posY, source.posZ, source.posX, source.posY, source.posZ)
            .expand(radius, radius, radius);
        for (EntityLivingBase mob : world.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
            if (mob instanceof EntityPlayer || monsters && !(mob instanceof EntityMob)) continue;
            IAttributeInstance range = mob.getEntityAttribute(SharedMonsterAttributes.followRange);
            if (range == null) continue;
            if (range.getModifier(RANGE.getID()) == null) range.applyModifier(RANGE);
            if (mob.getEntityData()
                .getLong(UNTIL) < expiry)
                mob.getEntityData()
                    .setLong(UNTIL, expiry);
        }
    }

    static boolean pacified(EntityLivingBase mob) {
        return mob.getEntityData()
            .getLong(UNTIL) > mob.worldObj.getTotalWorldTime();
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (e.worldObj.isRemote) return;
        if ((Config.serenes || Config.istukans) && (e.ticksExisted + e.getEntityId()) % 10 == 0
            && e.isPotionActive(Config.tranquilityPotionId)) aura(e, 100, 40, false);
        if (!e.getEntityData()
            .hasKey(UNTIL)) return;
        IAttributeInstance range = e.getEntityAttribute(SharedMonsterAttributes.followRange);
        if ((Config.serenes || Config.istukans) && pacified(e)) {
            if (range != null && range.getModifier(RANGE.getID()) == null) range.applyModifier(RANGE);
            return;
        }
        if (range != null) range.removeModifier(RANGE);
        e.getEntityData()
            .removeTag(UNTIL);
    }

    private static final class Heart extends Item {

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.uncommon;
        }

        @Override
        public boolean hasEffect(ItemStack stack, int pass) {
            return true;
        }

        @Override
        public EnumAction getItemUseAction(ItemStack stack) {
            return EnumAction.bow;
        }

        @Override
        public int getMaxItemUseDuration(ItemStack stack) {
            return 20;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, java.util.List text, boolean advanced) {
            text.add(StatCollector.translateToLocal("item.mobrewindsm.heart_of_tranquility.desc"));
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!Config.serenes || BlockCooldown.active(player, stack)) return stack;
            player.setItemInUse(stack, 20);
            if (world instanceof WorldServer server) server.func_147487_a(
                "spell",
                player.posX,
                player.posY + 1.7,
                player.posZ,
                4 + world.rand.nextInt(5),
                .1,
                .1,
                .1,
                .05);
            return stack;
        }

        @Override
        public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
            if (!Config.serenes || BlockCooldown.active(player, stack)) return stack;
            if (world.isRemote) FloreParticles.tranquil(player, 2.2);
            else {
                player.addPotionEffect(new PotionEffect(Config.tranquilityPotionId, 2400));
                player.playSound(ModernSound.CAST.id, 1.6F, 2);
                BlockCooldown.interrupt(player, 6000);
            }
            return stack;
        }
    }
}
