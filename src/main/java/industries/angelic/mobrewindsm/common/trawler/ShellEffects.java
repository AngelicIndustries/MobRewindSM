package industries.angelic.mobrewindsm.common.trawler;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.living.LivingArmor;
import industries.angelic.mobrewindsm.common.wild.AcidShot;
import industries.angelic.mobrewindsm.common.wild.WretchedGear;

public final class ShellEffects {

    private static final String LEFT = "TrawlerShellCoating";
    private static final String COATING = "CoatingApplied";
    private static final int MAX = 1000;
    private final Set<EntityLivingBase> equipped = Collections.newSetFromMap(new WeakHashMap<>());
    private final Potion acid = new Effect(Config.acidPotionId, "acid", 0x9ac432, true);
    private final Potion crumbling = new Effect(Config.armorCrumblingPotionId, "armor_crumbling", 0x3c2811, true);
    private final Potion hemorrhage = new Effect(Config.hemorrhagePotionId, "hemorrhage", 0x931420, true);

    @SubscribeEvent
    public void heal(LivingHealEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (e.worldObj.isRemote) return;
        PotionEffect effect = e.getActivePotionEffect(hemorrhage);
        if (effect != null) e.attackEntityFrom(DamageSource.generic, event.amount * (effect.getAmplifier() + 1) * .5F);
    }

    private final Potion defence = new Effect(Config.defenceBoostPotionId, "defence_boost", 0xb09464);
    private final Potion immunity = new Effect(Config.crumblingImmunityPotionId, "armor_crumbling_immunity", 0xffffff);
    private final Potion sprint = new Effect(Config.pauldronPotionId, "pauldron_armor_boost", 0xffffff);

    private static final String SCALES = "WroughtScaleCoating";

    static boolean canScale(ItemStack gear) {
        return Config.wroughts && gear.getItem() != WretchedGear.CLAYMORE
            && gear.getItemUseAction() == EnumAction.block
            && gear.isItemStackDamageable();
    }

    static void scale(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString(COATING, "WroughtScale");
        stack.getTagCompound()
            .setInteger(SCALES, 100);
    }

    private static int scales(ItemStack stack) {
        if (!Config.workshop || !Config.wroughts
            || stack == null
            || !stack.hasTagCompound()
            || !"WroughtScale".equals(
                stack.getTagCompound()
                    .getString(COATING)))
            return 0;
        return stack.getTagCompound()
            .getInteger(SCALES);
    }

    static void coat(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString(COATING, "TrawlerShell");
        stack.getTagCompound()
            .setInteger(LEFT, MAX);
    }

    static int remaining(ItemStack stack) {
        if (!Config.workshop || !Config.trawlerShells
            || stack == null
            || !stack.hasTagCompound()
            || !"TrawlerShell".equals(
                stack.getTagCompound()
                    .getString(COATING)))
            return 0;
        return stack.getTagCompound()
            .getInteger(LEFT);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void tooltip(ItemTooltipEvent event) {
        int charges = scales(event.itemStack);
        if (charges > 0) event.toolTip.add(StatCollector.translateToLocalFormatted("mobrewindsm.scale", charges));
        int remaining = remaining(event.itemStack);
        if (remaining > 0)
            event.toolTip.add(StatCollector.translateToLocalFormatted("mobrewindsm.coating", remaining, MAX));
    }

    private static final String SHELL_PENDING = "mobrewindsm.shellPending";

    // LivingAttackEvent can fire twice for one player hit. Only spend charges at the hurt stage.
    private boolean coating(EntityLivingBase victim, WorldServer world) {
        boolean coated = false;
        for (int slot = 1; slot <= 4; slot++) {
            ItemStack piece = victim.getEquipmentInSlot(slot);
            int n = remaining(piece);
            if (n <= 0) continue;
            coated = true;
            piece.getTagCompound()
                .setInteger(LEFT, n - 1);
            if (n == 1) {
                piece.getTagCompound()
                    .removeTag(COATING);
                piece.getTagCompound()
                    .removeTag(LEFT);
                if (victim instanceof EntityPlayer player)
                    player.addChatMessage(new ChatComponentTranslation("mobrewindsm.worn"));
                world.func_147487_a("crit", victim.posX, victim.posY + 1.6, victim.posZ, 7, .15, .15, .15, .02);
                victim.playSound(ModernSound.SHELL_BREAK.id, 1.5F, .6F);
            }
        }
        // Poison and Wither can cause damage while vanilla iterates the active potion map.
        if (coated) victim.getEntityData()
            .setBoolean(SHELL_PENDING, true);
        return coated;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void damage(LivingHurtEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (!(victim.worldObj instanceof WorldServer world) || event.ammount <= 0) return;
        if (!event.source.isUnblockable() && victim instanceof EntityPlayer player && player.isBlocking()) {
            ItemStack held = player.getHeldItem();
            int charges = scales(held);
            boolean protect = charges > 0 && player.getRNG()
                .nextFloat() < .6F;
            if (held != null && held.getItem() == WretchedGear.BARRIER && Config.wretchedGear) {
                WretchedGear.block(player, held, event.ammount, protect);
                event.ammount = 0;
            } else if (protect) {
                held.setItemDamage(Math.max(0, (int) (held.getItemDamage() - event.ammount)));
            }
            if (charges > 0) {
                NBTTagCompound tag = held.getTagCompound();
                tag.setInteger(SCALES, charges - 1);
                if (charges == 1) {
                    tag.removeTag(COATING);
                    tag.removeTag(SCALES);
                    player.playSound(ModernSound.SHELL_BREAK.id, 1, 1);
                }
            }
        }
        if (event.ammount <= 0) return;
        boolean shell = coating(victim, world) || victim.getEntityData()
            .getBoolean(SHELL_PENDING);
        if (event.source.isUnblockable()) return;
        int pieces = victim instanceof EntityPlayer ? LivingArmor.count(victim) : 0;
        PotionEffect penalty = shell || victim.isPotionActive(immunity) ? null
            : victim.getActivePotionEffect(crumbling);
        if (!shell && pieces == 0
            && penalty == null
            && !victim.isPotionActive(sprint)
            && !victim.isPotionActive(defence)) return;
        // 1.7.10 reads armor from equipment. Fold the set penalty into the same adjustment as the buffs.
        int base = Math.min(20, victim.getTotalArmorValue());
        double armor = adjustedArmor(victim, base, pieces, penalty, shell);
        if (armor != base) event.ammount *= (25 - Math.min(20, armor)) / (25 - base);
    }

    // Equipment checks use the uncapped score, even when vanilla damage reduction has reached its limit.
    public static double effectiveArmor(EntityLivingBase victim) {
        int pieces = victim instanceof EntityPlayer ? LivingArmor.count(victim) : 0;
        boolean shell = victim.getEntityData()
            .getBoolean(SHELL_PENDING);
        PotionEffect penalty = shell || victim.isPotionActive(Config.crumblingImmunityPotionId) ? null
            : victim.getActivePotionEffect(Potion.potionTypes[Config.armorCrumblingPotionId]);
        return adjustedArmor(victim, victim.getTotalArmorValue(), pieces, penalty, shell);
    }

    private static double adjustedArmor(EntityLivingBase victim, int base, int pieces, PotionEffect penalty,
        boolean shell) {
        double armor = Math.max(0, base + (victim.isPotionActive(Config.pauldronPotionId) ? 8 : 0) - 3 * pieces);
        if (penalty != null) armor = Math.max(0, armor - 3 * (penalty.getAmplifier() + 1));
        PotionEffect boost = victim.getActivePotionEffect(Potion.potionTypes[Config.defenceBoostPotionId]);
        int level = boost == null ? 0 : boost.getAmplifier() + 1;
        if (shell) level = Math.max(2, level);
        armor *= 1 + .2 * level;
        return armor;
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase wearer = event.entityLiving;
        if (!(wearer.worldObj instanceof WorldServer world)) return;
        if (wearer.getEntityData()
            .getBoolean(SHELL_PENDING)) {
            wearer.getEntityData()
                .removeTag(SHELL_PENDING);
            wearer.addPotionEffect(new PotionEffect(defence.id, 80, 1));
            wearer.addPotionEffect(new PotionEffect(immunity.id, 80, 0, true));
        }
        if (wearer.ticksExisted % 40 == 0 && wearer.isPotionActive(acid)) {
            int level = wearer.getActivePotionEffect(acid)
                .getAmplifier();
            wearer.attackEntityFrom(AcidShot.ACID, 1 + wearer.getTotalArmorValue() / 7);
            world.func_147487_a(
                "slime",
                wearer.posX,
                wearer.posY + wearer.height * .5,
                wearer.posZ,
                6,
                .24,
                .42,
                .24,
                .1);
            for (int slot = 1; slot <= 4; slot++) {
                ItemStack piece = wearer.getEquipmentInSlot(slot);
                if (piece == null || !piece.isItemStackDamageable()) continue;
                piece.damageItem(
                    wearer.getRNG()
                        .nextInt(3 + 2 * level),
                    wearer);
                if (piece.stackSize <= 0) wearer.setCurrentItemOrArmor(slot, null);
            }
        }
        if (wearer.isPotionActive(immunity)) {
            for (Object active : wearer.getActivePotionEffects()) {
                PotionEffect effect = (PotionEffect) active;
                if ("potion.mobrewindsm.armor_crumbling".equals(effect.getEffectName())) {
                    wearer.removePotionEffect(effect.getPotionID());
                    break;
                }
            }
        }
        ItemStack chest = wearer.getEquipmentInSlot(3);
        if (!Config.crushingPauldron || chest == null || chest.getItem() != TrawlerItems.PAULDRON) {
            if (!equipped.isEmpty()) equipped.remove(wearer);
            return;
        }
        if (equipped.add(wearer) && wearer.ticksExisted > 1) wearer.playSound(ModernSound.EQUIP_PAULDRON.id, 1, 1);
        if (!wearer.isSprinting()) return;
        wearer.addPotionEffect(new PotionEffect(sprint.id, 5, 0, true));
        double y = wearer.posY + 1.5;
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(wearer.posX, y, wearer.posZ, wearer.posX, y, wearer.posZ)
            .expand(1.2, 1.2, 1.2);
        for (EntityLivingBase other : world.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
            if (other == wearer || other.hurtTime != 0
                || other instanceof EntityTameable pet && pet.func_152114_e(wearer)
                || other instanceof EntityPlayer player && player.isBlocking()) continue;
            if (wearer instanceof EntityPlayer player && other instanceof EntityPlayer target
                && !player.canAttackPlayer(target)) continue;
            if (other.attackEntityFrom(
                wearer instanceof EntityPlayer player ? DamageSource.causePlayerDamage(player)
                    : DamageSource.causeMobDamage(wearer),
                4) && world.rand.nextFloat() < .08F && wearer instanceof EntityPlayer player) player.getFoodStats()
                    .addStats(-1, 0);
        }
        if (world.rand.nextBoolean()) world.func_147487_a("smoke", wearer.posX, y, wearer.posZ, 1, .2, .2, .2, .02);
    }

    public static final class Effect extends Potion {

        private final ResourceLocation icon;

        Effect(int id, String name, int color) {
            this(id, name, color, false);
        }

        public Effect(int id, String name, int color, boolean harmful) {
            super(id, harmful, color);
            setPotionName("potion.mobrewindsm." + name);
            icon = new ResourceLocation("mobrewindsm", "textures/mob_effect/" + name + ".png");
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
            mc.getTextureManager()
                .bindTexture(icon);
            Gui.func_146110_a(x + 6, y + 7, 0, 0, 18, 18, 18, 18);
        }
    }
}
