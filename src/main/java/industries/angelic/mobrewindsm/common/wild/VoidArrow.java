package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.client.MobLights;
import industries.angelic.mobrewindsm.common.Hits;

public final class VoidArrow extends EntityArrow {

    @SideOnly(Side.CLIENT)
    private volatile int lightRGB;

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public void angelica$dynamicLightTick() {
        lightRGB = MobLights.sample(this);
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminanceRGB() {
        return MobLights.filtered(this, lightRGB);
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminance() {
        return MobLights.level(angelica$getLuminanceRGB());
    }

    private EntityLivingBase struck;
    private Hits.Before before;

    public VoidArrow(World world) {
        super(world);
    }

    private VoidArrow(EntityPlayer player, float draw) {
        super(player.worldObj, player, draw * 2);
        canBePickedUp = 0;
        setIsCritical(draw == 1);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (struck != null) {
            if (isDead) struck.setArrowCountInEntity(Math.max(0, struck.getArrowCountInEntity() - 1));
            if (before.damaged(struck)) struck.addPotionEffect(new PotionEffect(Config.voidfirePotionId, 80));
            struck = null;
            before = null;
        }
        if (worldObj.isRemote) FloreParticles.arrow(this, false);
        if (arrowShake > 0) {
            if (!worldObj.isRemote) worldObj.setEntityState(this, (byte) 55);
            setDead();
        }
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == 55) FloreParticles.arrow(this, true);
        else super.handleHealthUpdate(state);
    }

    public static final class Bows {

        private Item selected(EntityPlayer player, ItemStack bow) {
            if (bow == null || bow.getItem() != Items.bow) return null;
            for (ItemStack stack : player.inventory.mainInventory) {
                if (stack == null || stack.stackSize <= 0) continue;
                if (stack.getItem() == Items.arrow) return null;
                if (Config.voidrakes && stack.getItem() == Voidfire.ARROW
                    || Config.shrapnelArrows && stack.getItem() == Shrapnel.ARROW) return stack.getItem();
            }
            return null;
        }

        @SubscribeEvent(priority = EventPriority.LOW)
        public void nock(ArrowNockEvent event) {
            if (selected(event.entityPlayer, event.result) == null) return;
            event.entityPlayer.setItemInUse(event.result, event.result.getMaxItemUseDuration());
            event.setCanceled(true);
        }

        @SubscribeEvent(priority = EventPriority.LOW)
        public void release(ArrowLooseEvent event) {
            EntityPlayer player = event.entityPlayer;
            ItemStack bow = event.bow;
            Item ammo = selected(player, bow);
            if (ammo == null) return;
            event.setCanceled(true);
            float seconds = event.charge / 20F;
            float draw = Math.min(1, seconds * (2 + seconds) / 3);
            if (draw < .1F || player.worldObj.isRemote) return;
            EntityArrow arrow = ammo == Shrapnel.ARROW ? new Shrapnel(player, draw) : new VoidArrow(player, draw);
            int power = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, bow);
            if (power > 0) arrow.setDamage(arrow.getDamage() + .5 * (power + 1));
            arrow.setKnockbackStrength(EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, bow));
            if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, bow) > 0) arrow.setFire(100);
            if (!player.worldObj.spawnEntityInWorld(arrow)) return;
            bow.damageItem(1, player);
            if (!player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(ammo);
            player.worldObj.playSoundAtEntity(
                player,
                "random.bow",
                1,
                1 / (player.getRNG()
                    .nextFloat() * .4F + 1.2F) + draw * .5F);
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void strike(LivingAttackEvent event) {
            if (event.entityLiving.worldObj.isRemote) return;
            if (event.source.getSourceOfDamage() instanceof Shrapnel shot) shot.strike(event.entityLiving);
            if (!(event.source.getSourceOfDamage() instanceof VoidArrow arrow)) return;
            arrow.struck = event.entityLiving;
            arrow.before = new Hits.Before(event.entityLiving);
        }
    }
}
