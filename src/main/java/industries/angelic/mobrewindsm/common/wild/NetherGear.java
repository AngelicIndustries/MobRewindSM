package industries.angelic.mobrewindsm.common.wild;

import java.util.List;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.client.CrownModel;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.gore.Invulnerite;
import industries.angelic.mobrewindsm.common.gore.TunnelGore;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class NetherGear {

    public static final Serraxe SERRAXE = new Serraxe();
    public static final BehemothBlade BLADE = new BehemothBlade();
    public static final Item CROWN = new Crown();
    public static final Item REPULSION = totem("repulsion"), SEETHING = totem("seething");
    private static final String COOLDOWN = "mobrewindsm.repulsionUntil";

    private static Item totem(String key) {
        return new Item() {

            @Override
            public boolean hasCustomEntity(ItemStack stack) {
                return key.equals("seething");
            }

            @Override
            public Entity createEntity(World world, Entity original, ItemStack stack) {
                return new Invulnerite.FireproofDrop(world, original);
            }

            @Override
            public EnumRarity getRarity(ItemStack stack) {
                return EnumRarity.uncommon;
            }
        }.setUnlocalizedName("mobrewindsm.totem_of_" + key)
            .setTextureName("mobrewindsm:totem_of_" + key)
            .setMaxStackSize(1)
            .setMaxDamage(128);
    }

    static boolean totem(Item item) {
        return DeferredContent.TOTEMS && (item == SEETHING || item == REPULSION);
    }

    public static void register() {
        GameRegistry.registerItem(SERRAXE, "serraxe");
        if (Config.serraxe) {
            SERRAXE.setCreativeTab(CreativeTabs.tabCombat);
            MinecraftForge.EVENT_BUS.register(SERRAXE);
        }
        GameRegistry.registerItem(BLADE, "behemoth_blade");
        GameRegistry.registerItem(CROWN, "infernal_crown_helmet");
        if (DeferredContent.TOTEMS) {
            GameRegistry.registerItem(SEETHING, "totem_of_seething");
            GameRegistry.registerItem(REPULSION, "totem_of_repulsion");
            SEETHING.setCreativeTab(CreativeTabs.tabCombat);
            REPULSION.setCreativeTab(CreativeTabs.tabCombat);
            MinecraftForge.EVENT_BUS.register(new TotemEffects());
        }
        if (Config.behemothBlade) BLADE.setCreativeTab(CreativeTabs.tabCombat);
        if (Config.infernalCrown) CROWN.setCreativeTab(CreativeTabs.tabCombat);
        new ShellEffects.Effect(Config.infernalCrownPotionId, "infernal_crown_damage_bonus", 0xffffff, false)
            .func_111184_a(SharedMonsterAttributes.attackDamage, "72ff06ed-4bb9-395e-afac-fe93386ac2f7", .2, 2);
        MinecraftForge.EVENT_BUS.register(new NetherGear());
    }

    public static void recipes() {

        Item ingot = GameRegistry.findItem("etfuturum", "netherite_ingot");
        Item scrap = GameRegistry.findItem("etfuturum", "netherite_scrap");
        if (Config.serraxe && Config.crimlins) GameRegistry.addRecipe(
            new ItemStack(SERRAXE),
            "aa",
            "ab",
            " c",
            'a',
            Inferno.SHRED,
            'b',
            scrap == null ? Items.diamond : scrap,
            'c',
            ingot == null ? Items.diamond : ingot);
        if (!Config.hellamanders) return;
        if (Config.behemothBlade && Config.crimlins) GameRegistry.addRecipe(
            new ItemStack(BLADE),
            "ms",
            "mi",
            "sr",
            'm',
            Inferno.SKIN,
            's',
            Inferno.SHRED,
            'i',
            ingot == null ? Items.diamond : ingot,
            'r',
            Items.blaze_rod);
        if (Config.infernalCrown) GameRegistry.addRecipe(
            new ItemStack(CROWN),
            "rrr",
            "mmm",
            " ss",
            'r',
            Items.blaze_rod,
            'm',
            Inferno.SKIN,
            's',
            scrap == null ? Items.diamond : scrap);
        if (DeferredContent.TOTEMS && Config.graveConstructs) GameRegistry.addRecipe(
            new ItemStack(SEETHING),
            "cmm",
            "mtm",
            "mmc",
            'c',
            Items.magma_cream,
            'm',
            Inferno.SKIN,
            't',
            Cold.BLANK);
    }

    private static boolean crowned(EntityLivingBase e) {
        ItemStack head = e.getEquipmentInSlot(4);
        return Config.infernalCrown && head != null && head.getItem() == CROWN;
    }

    @SubscribeEvent
    public void heat(LivingHurtEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (!e.worldObj.isRemote && crowned(e)
            && (event.source == DamageSource.inFire || event.source == DamageSource.onFire
                || event.source == DamageSource.lava))
            e.addPotionEffect(
                new PotionEffect(Config.infernalCrownPotionId, 40, event.source == DamageSource.lava ? 1 : 0));
    }

    public static final class TotemEffects {

        @SubscribeEvent
        public void aura(LivingEvent.LivingUpdateEvent event) {
            if (!(event.entityLiving instanceof EntityPlayer player) || player.ticksExisted % 20 != 0
                || player.worldObj.isRemote) return;
            ItemStack item = Cold.equipped(player);
            if (item == null || item.getItem() != SEETHING) return;
            double x = player.posX, y = player.posY, z = player.posZ;
            AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x - 10, y - 10, z - 10, x + 10, y + 10, z + 10);
            boolean ignite = crowned(player) && player.isBurning();
            for (EntityLivingBase victim : player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
                if (victim == player || BehemothBlade.pet(victim, player)) continue;
                victim.addPotionEffect(new PotionEffect(Config.fireHexPotionId, 20, Cold.coated(item) ? 3 : 1));
                if (ignite && victim.boundingBox.intersectsWith(area.contract(7.5, 7.5, 7.5))) victim.setFire(2);
            }
        }

        @SubscribeEvent
        public void repel(LivingAttackEvent event) {
            EntityLivingBase target = event.entityLiving;
            if (!(target.worldObj instanceof WorldServer world)
                || !(event.source.getEntity() instanceof EntityPlayer player)
                || target == player
                || target instanceof TunnelGore
                || player.getEntityData()
                    .getLong(COOLDOWN) > world.getTotalWorldTime())
                return;
            ItemStack stack = Cold.equipped(player);
            if (stack == null || stack.getItem() != REPULSION) return;
            boolean boosted = Cold.coated(stack);
            float health = target.getMaxHealth();
            double force = (health <= 60 ? 2 : health <= 120 ? 1.5 : .6) * (boosted ? 2 : 1);
            double vertical = health <= 60 ? (boosted ? 4.2 : 2.2) : health <= 120 ? (boosted ? 3.2 : 1.6) : force;
            Vec3 look = player.getLookVec();
            target.addVelocity(look.xCoord * force, look.yCoord * vertical, look.zCoord * force);
            target.velocityChanged = true;
            player.getEntityData()
                .setLong(COOLDOWN, world.getTotalWorldTime() + 100);
            Cold.wear(player, stack);
            target.playSound(ModernSound.CAST.id, 1.3F, .6F);
            world.func_147487_a("instantSpell", target.posX, target.posY + .5, target.posZ, 14, .3, .3, .3, .2);
        }

    }

    private static final class Crown extends ItemArmor {

        Crown() {
            super(EnumHelper.addArmorMaterial("MOBREWINDSM_CROWN", 37, new int[] { 1, 0, 0, 0 }, 25), 0, 0);
            setUnlocalizedName("mobrewindsm.infernal_crown_helmet");
            setTextureName("mobrewindsm:infernal_crown");
            setCreativeTab(null);
        }

        @Override
        public boolean getIsRepairable(ItemStack stack, ItemStack ingredient) {
            return ingredient.getItem() == Inferno.SKIN;
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity wearer, int slot, String type) {
            return "mobrewindsm:textures/models/armor/infernal_crown_layer_1.png";
        }

        @Override
        @SideOnly(Side.CLIENT)
        public ModelBiped getArmorModel(EntityLivingBase wearer, ItemStack stack, int slot) {
            return CrownModel.worn(wearer);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("item.mobrewindsm.infernal_crown.desc"));
        }
    }
}
