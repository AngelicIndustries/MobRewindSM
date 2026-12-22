package industries.angelic.mobrewindsm.common.wild;

import java.util.List;
import java.util.UUID;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.google.common.collect.Multimap;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.client.QuakeBootModel;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class QuakeBoots extends ItemArmor {

    private static final UUID RESISTANCE = UUID.fromString("f7a71e02-648c-47d5-902a-21af38cb6a83");

    QuakeBoots() {
        super(EnumHelper.addArmorMaterial("MOBREWINDSM_QUAKE", 20, new int[] { 2, 6, 5, 2 }, 9), 0, 3);
        setUnlocalizedName("mobrewindsm.quake_boots");
        setTextureName("mobrewindsm:quake_boots");
        setCreativeTab(null);
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack stack) {
        Multimap<String, AttributeModifier> attrs = super.getAttributeModifiers(stack);
        attrs.put(
            SharedMonsterAttributes.knockbackResistance.getAttributeUnlocalizedName(),
            new AttributeModifier(RESISTANCE, "Quake Boots", .2, 0));
        return attrs;
    }

    @Override
    public boolean getIsRepairable(ItemStack gear, ItemStack repair) {
        return repair.getItem() == Quakes.BONE;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity wearer, int slot, String type) {
        return "mobrewindsm:textures/models/armor/tremor_boots_layer_1.png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase wearer, ItemStack stack, int slot) {
        return QuakeBootModel.worn(wearer);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(StatCollector.translateToLocal("item.mobrewindsm.quake_boots.desc"));
    }

    private boolean worn(EntityLivingBase e) {
        ItemStack boots = e.getEquipmentInSlot(1);
        return boots != null && boots.getItem() == this;
    }

    @SubscribeEvent
    public void cushion(LivingHurtEvent event) {
        EntityLivingBase entity = event.entityLiving;
        if (event.source == DamageSource.fall && worn(entity)) {
            event.ammount *= .4F;
            if (!entity.worldObj.isRemote) entity.playSound(ModernSound.SHIELD_BLOCK.id, .6F, 1.4F);
        }
    }

    @SubscribeEvent
    public void impact(LivingFallEvent event) {
        EntityLivingBase entity = event.entityLiving;
        double distance = event.distance;
        if (!(entity.worldObj instanceof WorldServer world) || distance < 5 || !worn(entity)) return;
        double x = entity.posX, y = entity.boundingBox.minY, z = entity.posZ;
        boolean high = distance >= 100;
        double spread = high ? 5 : .8 + distance * .04;
        world.func_147487_a(
            "largesmoke",
            x,
            y + .05,
            z,
            high ? 60 : 5 + (int) Math.ceil(distance * .5),
            spread,
            .02,
            spread,
            .02);
        double dust = high ? 1 : .3;
        world.func_147487_a(
            "largeexplode",
            x,
            y + .05,
            z,
            high ? 30 : 2 + (int) Math.ceil(distance * .2),
            dust,
            .02,
            dust,
            .02);
        if (high) world.func_147487_a("flame", x, y + .05, z, 60, 5, .02, 5, .02);
        double r = 2 + distance * .04;
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x - r, y - r, z - r, x + r, y + r, z + r);
        DamageSource source = entity instanceof EntityPlayer p ? DamageSource.causePlayerDamage(p)
            : DamageSource.causeMobDamage(entity);
        for (Entity target : world.getEntitiesWithinAABBExcludingEntity(entity, area)) {
            if (target instanceof EntityTameable pet && pet.func_152114_e(entity)) continue;
            target.attackEntityFrom(source, high ? 50 : (float) (4 + distance * .4));
        }
        entity.playSound(ModernSound.EXPLODE.id, .6F, .65F);
    }
}
