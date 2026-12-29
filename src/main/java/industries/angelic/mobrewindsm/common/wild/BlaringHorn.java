package industries.angelic.mobrewindsm.common.wild;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.living.LivingEffects;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class BlaringHorn extends Item {

    public static final Item HORN = new BlaringHorn().setUnlocalizedName("mobrewindsm.blaring_horn")
        .setTextureName("mobrewindsm:blare_horn")
        .setMaxStackSize(1)
        .setMaxDamage(64);
    static Block pointed;

    private BlaringHorn() {}

    public static void register() {
        new ShellEffects.Effect(Config.dazePotionId, "daze_effect", 0xffffff, false);
        EntityRegistry.registerModEntity(Blare.class, "blare", 44, MobRewindSM.instance, 64, 3, true);
        EntityRegistry
            .registerModEntity(Dripstone.class, "falling_dripstone_projectile", 45, MobRewindSM.instance, 96, 1, true);
        Replacements.own("mobrewindsm.blare", Blare.class, Blare.BRAIN);
        WildMobs.egg(
            "blare",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "blare",
                -9152445,
                -12767192,
                Blare::new,
                () -> Config.spawnEggs && Config.blares));
        GameRegistry.registerItem(HORN, "blaring_horn");
        if (Config.blares) HORN.setCreativeTab(CreativeTabs.tabCombat);
    }

    public static void findDripstone() {
        pointed = GameRegistry.findBlock("etfuturum", "pointed_dripstone");
        if (pointed == null) pointed = GameRegistry.findBlock("minecraft", "pointed_dripstone");
    }

    static void blast(WorldServer world, EntityLivingBase source, int count, int spread, double speed) {
        world.func_147487_a(
            "explode",
            source.posX,
            source.posY + 1.75,
            source.posZ,
            count,
            spread,
            spread,
            spread,
            speed);
        source.playSound(ModernSound.PHANTOM_DEATH.id, 2, .35F);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 16;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (Config.blares && !BlockCooldown.active(player, stack)) player.setItemInUse(stack, 16);
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!(world instanceof WorldServer server) || !Config.blares || BlockCooldown.active(player, stack))
            return stack;
        BlockCooldown.interrupt(player, 260);
        stack.damageItem(1, player);
        AxisAlignedBB box = AxisAlignedBB
            .getBoundingBox(player.posX, player.posY, player.posZ, player.posX, player.posY, player.posZ)
            .expand(6, 6, 6);
        for (EntityLivingBase e : world.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
            if (LivingEffects.friendly(player, e)) continue;
            String key = EntityList.getEntityString(e);
            boolean warden = key != null && key.substring(Math.max(key.lastIndexOf('.'), key.lastIndexOf(':')) + 1)
                .equalsIgnoreCase("warden");
            if (!Hits.damage(e, DamageSource.causePlayerDamage(player), warden ? 20 : 2)) continue;
            e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 160, 6, true));
            PotionEffect daze = new PotionEffect(Config.dazePotionId, warden ? 160 : 100, 0, true);
            daze.setCurativeItems(new ArrayList<>());
            e.addPotionEffect(daze);
        }
        blast(server, player, 16, 2, .07);
        return stack;
    }
}
