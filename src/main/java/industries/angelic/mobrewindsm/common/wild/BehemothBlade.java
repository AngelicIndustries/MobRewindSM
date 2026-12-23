package industries.angelic.mobrewindsm.common.wild;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.gore.Invulnerite;

public final class BehemothBlade extends ItemSword implements GeoItem {

    private static final String START = "BehemothSwing", NEXT = "mobrewindsm.behemothReady",
        HIT = "mobrewindsm.behemothHit";
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    BehemothBlade() {
        super(EnumHelper.addToolMaterial("MOBREWINDSM_BEHEMOTH", 3, 2531, 1, 6, 15));
        setTextureName("mobrewindsm:behemoth_blade");
        setUnlocalizedName("mobrewindsm.behemoth_blade");
        setCreativeTab(null);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return true;
    }

    @Override
    public Entity createEntity(World world, Entity original, ItemStack stack) {
        return new Invulnerite.FireproofDrop(world, original);
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack other) {
        return false;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!Config.behemothBlade || world.isRemote || !Cold.freeHand(player)) return stack;
        long now = world.getTotalWorldTime();
        if (player.getEntityData()
            .getLong(NEXT) > now) return stack;
        player.getEntityData()
            .setLong(NEXT, now + 160);
        stack.setTagInfo(START, new net.minecraft.nbt.NBTTagLong(now));
        triggerAnim(player, GeoItem.getOrAssignId(stack, world), "blade", "big_swing");
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity owner, int slot, boolean selected) {
        if (!(owner instanceof EntityPlayer player) || !Config.behemothBlade) return;
        if (selected && !world.isRemote) {
            GeoItem.getOrAssignId(stack, world);
            PotionEffect weight = player.getActivePotionEffect(Potion.moveSlowdown);
            if (weight == null || weight.getDuration() < 3)
                player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 0, false));
        }
        if (!stack.hasTagCompound() || !stack.getTagCompound()
            .hasKey(START)) return;
        long age = world.getTotalWorldTime() - stack.getTagCompound()
            .getLong(START);
        if (!selected || !Cold.freeHand(player) || age >= 20 || age < 0) {
            if (!world.isRemote) stack.getTagCompound()
                .removeTag(START);
            return;
        }
        if (world.isRemote) {
            if (age == 13) FloreParticles.behemoth(player);
        } else if (age == 12) {
            player.playSound(ModernSound.WEB_PULL.id, 3, .15F);
            player.playSound(ModernSound.BLAZE_SHOOT.id, 2, .15F);
        } else if (age == 13) sweep(player);
    }

    public static boolean pet(EntityLivingBase victim, EntityPlayer owner) {
        return victim instanceof EntityTameable tame && tame.func_152114_e(owner);
    }

    private static void sweep(EntityPlayer player) {
        Vec3 dir = player.getLookVec();
        Set<EntityLivingBase> hit = new HashSet<>();
        for (double distance = .5; distance <= 1.5; distance++) {
            double x = player.posX + dir.xCoord * distance, y = player.boundingBox.minY + 1 + dir.yCoord * distance,
                z = player.posZ + dir.zCoord * distance;
            AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x - 1.5, y - 1.5, z - 1.5, x + 1.5, y + 1.5, z + 1.5);
            for (EntityLivingBase e : player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
                if (e == player || pet(e, player) || !e.isEntityAlive() || !hit.add(e)) continue;
                e.attackEntityFrom(DamageSource.causePlayerDamage(player), 16);
            }
        }
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase victim, EntityLivingBase wielder) {
        if (!Config.behemothBlade) return false;
        stack.damageItem(1, wielder);
        long now = wielder.worldObj.getTotalWorldTime();
        // The modern blade swings at 0.8 attacks per second. Fire Hex needs at least half a charge.
        if (!wielder.getEntityData()
            .hasKey(HIT)
            || now - wielder.getEntityData()
                .getLong(HIT) >= 13)
            victim.addPotionEffect(new PotionEffect(Config.fireHexPotionId, 120, 2));
        wielder.getEntityData()
            .setLong(HIT, now);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("item.mobrewindsm.behemoth_blade.desc"));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle");
        controllers.add(
            new AnimationController<BehemothBlade>("blade", 0, state -> state.setAndContinue(idle)).triggerableAnim(
                "big_swing",
                RawAnimation.begin()
                    .thenPlay("big_swing")));
    }
}
