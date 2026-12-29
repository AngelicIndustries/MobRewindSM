package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.gore.Invulnerite;
import industries.angelic.mobrewindsm.common.living.Impact;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class Serraxe extends ItemAxe {

    private static final String NEXT = "mobrewindsm.serraxeReady";

    Serraxe() {
        super(
            EnumHelper.addToolMaterial("MOBREWINDSM_SERRAXE", 4, 2861, 12, 8, 15)
                .setRepairItem(new ItemStack(Inferno.SHRED)));
        setUnlocalizedName("mobrewindsm.serraxe");
        setTextureName("mobrewindsm:serraxe");
        setCreativeTab(null);
    }

    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return true;
    }

    @Override
    public Entity createEntity(World world, Entity original, ItemStack stack) {
        return new Invulnerite.FireproofDrop(world, original);
    }

    @SubscribeEvent
    public void cut(LivingHurtEvent event) {
        EntityLivingBase target = event.entityLiving;
        if (target.worldObj.isRemote || event.ammount <= 0
            || event.source.isProjectile()
            || !(event.source.getEntity() instanceof EntityLivingBase attacker)
            || event.source.getSourceOfDamage() != attacker
            || !("player".equals(event.source.damageType) || "mob".equals(event.source.damageType))
            || attacker.getHeldItem() == null
            || attacker.getHeldItem()
                .getItem() != this)
            return;
        long time = target.worldObj.getTotalWorldTime();
        boolean charged = attacker instanceof EntityPlayer && attacker.getEntityData()
            .getLong(NEXT) <= time;
        attacker.getEntityData()
            .setLong(NEXT, time + 12);
        if (ShellEffects.effectiveArmor(target) >= 1) {
            target.addPotionEffect(new PotionEffect(Config.hemorrhagePotionId, 100, 1));
            return;
        }
        event.ammount *= 1.5F;
        if (charged) {
            target.addPotionEffect(new PotionEffect(Config.hemorrhagePotionId, 200, 2));
            Impact.bleed(target);
        }
        target.playSound(ModernSound.WEB_PULL.id, 1, .4F);
        target.playSound(ModernSound.VINES.id, 4, .8F);
    }
}
