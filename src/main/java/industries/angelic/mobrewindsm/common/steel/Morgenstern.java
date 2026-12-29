package industries.angelic.mobrewindsm.common.steel;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.util.EnumHelper;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.living.Impact;
import industries.angelic.mobrewindsm.common.living.LivingEffects;

public final class Morgenstern extends ItemAxe {

    private static final String NEXT = "mobrewindsm.morgensternReady";

    private final Map<EntityPlayer, Hits.Before> swings = new WeakHashMap<>();

    Morgenstern(Item repair) {
        super(
            EnumHelper.addToolMaterial("MOBREWINDSM_MORGENSTERN", 2, 1261, 4, 2, 14)
                .setRepairItem(new ItemStack(repair)));
    }

    static void enchantments() {
        if (!Config.morgenstern) return;
        int[] ids = { Config.massEnchantmentId, Config.bluntnessEnchantmentId, Config.mobilityEnchantmentId };
        Set<Integer> used = new HashSet<>();
        for (int id : ids) if (id >= 0
            && (id >= Enchantment.enchantmentsList.length || Enchantment.enchantmentsList[id] != null || !used.add(id)))
            throw new IllegalStateException(
                "Morgenstern enchantment ID " + id + " is already in use. Check the saved IDs in mobrewindsm.cfg.");
        boolean changed = false;
        int next = Math.min(255, Enchantment.enchantmentsList.length - 1);
        for (int i = 0; i < ids.length; i++) if (ids[i] < 0) {
            while (next >= 64 && (Enchantment.enchantmentsList[next] != null || used.contains(next))) next--;
            if (next < 64) throw new IllegalStateException(
                "No free Morgenstern enchantment IDs. Assign free slots in mobrewindsm.cfg.");
            ids[i] = next--;
            changed = true;
        }
        Config.massEnchantmentId = ids[0];
        Config.bluntnessEnchantmentId = ids[1];
        Config.mobilityEnchantmentId = ids[2];
        if (changed) ConfigurationManager.save(Config.class);
        new Upgrade(ids[0], "mass", 5, true);
        new Upgrade(ids[1], "bluntness", 5, false);
        new Upgrade(ids[2], "mobility", 4, true);
    }

    static void weigh(EntityLivingBase holder, ItemStack stack) {
        int level = EnchantmentHelper.getEnchantmentLevel(Config.mobilityEnchantmentId, stack);
        if (level < 4) holder.addPotionEffect(new PotionEffect(Config.morgensternSlowPotionId, 32, 3 - level, true));
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity target) {
        if (Config.morgenstern && !player.worldObj.isRemote) {
            // A rejected attack can skip hitEntity, so discard any previous swing.
            swings.remove(player);
            if (target instanceof EntityLivingBase living) swings.put(player, new Hits.Before(living));
        }
        return super.onLeftClickEntity(stack, player, target);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase victim, EntityLivingBase user) {
        if (Config.morgenstern && !user.worldObj.isRemote && user instanceof EntityPlayer player) {
            Hits.Before swing = swings.remove(player);
            if (swing != null && !swing.damaged(victim)) return super.hitEntity(stack, victim, user);
            long now = user.worldObj.getTotalWorldTime();
            int blunt = EnchantmentHelper.getEnchantmentLevel(Config.bluntnessEnchantmentId, stack);
            if (now >= user.getEntityData()
                .getLong(NEXT)) {
                double x = victim.posX, y = victim.posY, z = victim.posZ;
                float damage = 6 + .5F * EnchantmentHelper.getEnchantmentLevel(Config.massEnchantmentId, stack);
                AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - 1.5, y - 1.5, z - 1.5, x + 1.5, y + 1.5, z + 1.5);
                for (EntityLivingBase e : user.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
                    if (LivingEffects.friendly(player, e)
                        || !Hits.damage(e, DamageSource.causePlayerDamage(player), damage)) continue;
                    if (blunt > 0 && player.getRNG()
                        .nextDouble() < blunt * .6) e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, 3));
                }
                Impact.shockwave(victim);
                victim.playSound(ModernSound.SHIELD_BLOCK.id, 1, .2F);
            }
            user.getEntityData()
                .setLong(NEXT, now + 40);
            if (blunt > 0 && !LivingEffects.friendly(player, victim)
                && player.getRNG()
                    .nextDouble() < blunt * .1)
                victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 3));
        }
        return super.hitEntity(stack, victim, user);
    }

    private static final class Upgrade extends Enchantment {

        private final int levels;
        private final boolean discoverable;

        Upgrade(int id, String key, int max, boolean available) {
            super(id, 5, EnumEnchantmentType.all);
            setName("mobrewindsm." + key);
            levels = max;
            discoverable = available;
            if (available) Enchantment.addToBookList(this);
        }

        @Override
        public int getMaxLevel() {
            return levels;
        }

        @Override
        public int getMinEnchantability(int level) {
            return 1 + 10 * level;
        }

        @Override
        public int getMaxEnchantability(int level) {
            return 6 + 10 * level;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return stack != null && stack.getItem() == Steel.MACE;
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            return discoverable && canApply(stack);
        }

        @Override
        public boolean isAllowedOnBooks() {
            return discoverable;
        }
    }
}
