package industries.angelic.mobrewindsm.common.trawler;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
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
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class ShellEffects {

    private static final String LEFT = "TrawlerShellCoating";
    private static final String COATING = "CoatingApplied";
    private static final int MAX = 1000;
    private final Set<EntityLivingBase> equipped = Collections.newSetFromMap(new WeakHashMap<>());
    private final Potion defence = new Effect(Config.defenceBoostPotionId, "defence_boost", 0xb09464);
    private final Potion immunity = new Effect(Config.crumblingImmunityPotionId, "armor_crumbling_immunity", 0xffffff);
    private final Potion sprint = new Effect(Config.pauldronPotionId, "pauldron_armor_boost", 0xffffff);

    static void coat(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString(COATING, "TrawlerShell");
        stack.getTagCompound()
            .setInteger(LEFT, MAX);
    }

    static int remaining(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()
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
        int remaining = remaining(event.itemStack);
        if (remaining > 0)
            event.toolTip.add(StatCollector.translateToLocalFormatted("mobrewindsm.coating", remaining, MAX));
    }

    @SubscribeEvent
    public void coating(LivingAttackEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (!(victim.worldObj instanceof WorldServer world) || event.ammount <= 0) return;
        boolean coated = false;
        for (int slot = 1; slot <= 4; slot++) {
            ItemStack piece = victim.getEquipmentInSlot(slot);
            int n = remaining(piece);
            if (n <= 0) continue;
            coated = true;
            if (victim.hurtTime != 0) continue;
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
        if (coated) {
            victim.addPotionEffect(new PotionEffect(defence.id, 80, 1));
            victim.addPotionEffect(new PotionEffect(immunity.id, 80, 0, true));
        }
    }

    @SubscribeEvent
    public void damage(LivingHurtEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (victim.worldObj.isRemote || event.source.isUnblockable()
            || (!victim.isPotionActive(sprint) && !victim.isPotionActive(defence))) return;
        // 1.7.10 computes armor directly from equipment. Apply only the extra reduction here.
        int base = Math.min(20, victim.getTotalArmorValue());
        double armor = base + (victim.isPotionActive(sprint) ? 8 : 0);
        PotionEffect boost = victim.getActivePotionEffect(defence);
        if (boost != null) armor *= 1 + .2 * (boost.getAmplifier() + 1);
        if (armor > base) event.ammount *= (25 - Math.min(20, armor)) / (25 - base);
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase wearer = event.entityLiving;
        if (!(wearer.worldObj instanceof WorldServer world)) return;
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
        if (chest == null || chest.getItem() != TrawlerItems.PAULDRON) {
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

    private static final class Effect extends Potion {

        private final ResourceLocation icon;

        Effect(int id, String name, int color) {
            super(id, false, color);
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
