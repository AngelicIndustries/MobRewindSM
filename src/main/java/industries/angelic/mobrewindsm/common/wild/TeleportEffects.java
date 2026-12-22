package industries.angelic.mobrewindsm.common.wild;

import java.util.List;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.brewing.PotionBrewEvent;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.Config;

public final class TeleportEffects {

    private final WeakHashMap<EntityPlayer, Float> heals = new WeakHashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void pearl(EnderTeleportEvent event) {
        if (event.entityLiving instanceof EntityPlayer player && !player.worldObj.isRemote && event.attackDamage > 0)
            teleport(player, true);
    }

    @SubscribeEvent
    public void chorus(PlayerUseItemEvent.Finish event) {
        // Et Futurum fires up to sixteen candidate teleport events for one fruit.
        if (!event.entityPlayer.worldObj.isRemote && event.item != null
            && "etfuturum:chorus_fruit".equals(Item.itemRegistry.getNameForObject(event.item.getItem())))
            teleport(event.entityPlayer, false);
    }

    private void teleport(EntityPlayer player, boolean pearl) {
        PotionEffect unstable = player.getActivePotionEffect(Potion.potionTypes[Config.instabilityPotionId]);
        if (unstable != null) player.attackEntityFrom(DamageSource.magic, 2 + 2 * unstable.getAmplifier());
        PotionEffect vitality = player.getActivePotionEffect(Potion.potionTypes[Config.televitalityPotionId]);
        if (vitality == null) return;
        float gain = 2 + 2 * vitality.getAmplifier();
        if (pearl) heals.merge(player, 5 + gain, Float::sum);
        else player.heal(gain);
    }

    @SubscribeEvent
    public void afterPearl(LivingEvent.LivingUpdateEvent event) {
        if (event.entityLiving instanceof EntityPlayer player && !player.worldObj.isRemote && !heals.isEmpty()) {
            Float gain = heals.remove(player);
            if (gain != null && player.isEntityAlive()) player.heal(gain);
        }
    }

    // Forge copies the inputs for Pre. Apply effects to the live bottles in Post
    // so both vanilla and the Et Futurum stand keep their normal inventory handling.
    private final int[] unchanged = { -1, -1, -1 };
    private final PotionEffect[] batch = new PotionEffect[3];

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void beforeBrew(PotionBrewEvent.Pre event) {
        java.util.Arrays.fill(batch, null);
        java.util.Arrays.fill(unchanged, -1);
        ItemStack reagent = event.getItem(3);
        if (reagent == null) return;
        Item ingredient = reagent.getItem();
        boolean changed = false, protectedSlot = false;
        for (int i = 0; i < 3; i++) {
            ItemStack bottle = event.getItem(i);
            if (bottle == null || bottle.getItem() != Items.potionitem) continue;
            List<?> effects = Items.potionitem.getEffects(bottle);
            PotionEffect effect = effects != null && effects.size() == 1 ? (PotionEffect) effects.get(0) : null;
            if (ingredient == OuterEnd.RAW) {
                if (effect != null && effect.getPotionID() == Potion.heal.id
                    && effect.getAmplifier() == 1
                    && (!bottle.hasTagCompound() || !bottle.getTagCompound()
                        .hasKey("CustomPotionEffects"))) {
                    batch[i] = new PotionEffect(Config.televitalityPotionId, 1800);
                    changed = true;
                    continue;
                }
            } else if (effect != null && effect.getPotionID() == Config.televitalityPotionId) {
                if (ingredient == Items.gunpowder) {
                    if (!net.minecraft.item.ItemPotion.isSplash(bottle.getItemDamage())) changed = true;
                    continue;
                }
                if (effect.getAmplifier() == 0 && effect.getDuration() == 1800
                    && (ingredient == Items.redstone || ingredient == Items.glowstone_dust)) {
                    batch[i] = ingredient == Items.redstone ? new PotionEffect(Config.televitalityPotionId, 3600)
                        : new PotionEffect(Config.televitalityPotionId, 880, 1);
                    changed = true;
                    continue;
                }
            } else {
                String formula = ingredient.getPotionEffect(reagent);
                if (formula != null
                    && net.minecraft.potion.PotionHelper.applyIngredient(bottle.getItemDamage(), formula)
                        != bottle.getItemDamage())
                    changed = true;
                continue;
            }
            unchanged[i] = bottle.getItemDamage();
            protectedSlot = true;
        }
        if (protectedSlot && !changed) event.setCanceled(true);
    }

    @SubscribeEvent
    public void afterBrew(PotionBrewEvent.Post event) {
        for (int i = 0; i < 3; i++) {
            PotionEffect effect = batch[i];
            batch[i] = null;
            ItemStack bottle = event.getItem(i);
            if (bottle == null || bottle.getItem() != Items.potionitem) continue;
            if (unchanged[i] >= 0) bottle.setItemDamage(unchanged[i]);
            unchanged[i] = -1;
            if (effect == null) continue;
            NBTTagList effects = new NBTTagList();
            effects.appendTag(effect.writeCustomPotionEffectToNBT(new NBTTagCompound()));
            bottle.setTagInfo("CustomPotionEffects", effects);
        }
    }
}
