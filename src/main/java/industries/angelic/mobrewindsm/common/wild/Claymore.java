package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.constant.DataTickets;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Claymore extends ItemSword implements GeoItem {

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private static final String RECHARGE = "mobrewindsm.claymoreUntil", CHARGED = "mobrewindsm.claymoreCharged";

    Claymore() {
        super(EnumHelper.addToolMaterial("MOBREWINDSM_WRETCHED", 3, 2631, 1, 9, 15));
        setUnlocalizedName("mobrewindsm.wretched_claymore");
        setTextureName("mobrewindsm:wretched_claymore");
        setCreativeTab(null);
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack material) {
        return false;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return stack;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 1000;
    }

    static boolean guarding(EntityPlayer player) {
        return player.isSneaking() && player.worldObj.getTotalWorldTime() >= player.getEntityData()
            .getLong(RECHARGE);
    }

    static void charge(EntityPlayer player) {
        player.getEntityData()
            .setBoolean(CHARGED, true);
        player.getEntityData()
            .setLong(RECHARGE, player.worldObj.getTotalWorldTime() + 80);
        player.worldObj.playSoundAtEntity(player, ModernSound.SHIELD_BLOCK.id, 1.4F, .4F);
        player.worldObj.playSoundAtEntity(player, ModernSound.GRIND.id, 1, 1.2F);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity owner, int slot, boolean selected) {
        if (world.isRemote || !(owner instanceof EntityPlayer player)) return;
        boolean guard = selected && Config.wretchedGear && guarding(player);
        if (guard == blocking(stack)) return;
        if (guard) world.playSoundAtEntity(player, ModernSound.APPLY_SHELL.id, 1, .5F);
        stack.setTagInfo("WretchedGuard", new net.minecraft.nbt.NBTTagByte((byte) (guard ? 1 : 0)));
    }

    private static boolean blocking(ItemStack stack) {
        return stack != null && stack.hasTagCompound()
            && stack.getTagCompound()
                .getBoolean("WretchedGuard");
    }

    @Override
    public boolean onEntitySwing(EntityLivingBase e, ItemStack stack) {
        if (Config.wretchedGear && !e.worldObj.isRemote
            && e instanceof EntityPlayer player
            && player.getEntityData()
                .getBoolean(CHARGED)) {
            player.getEntityData()
                .removeTag(CHARGED);
            FangShot.volley(player, false);
        }
        return false;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("idle"),
            guard = RawAnimation.begin()
                .thenLoop("blocking");
        controllers.add(
            new AnimationController<Claymore>(
                "guard",
                0,
                test -> test.setAndContinue(blocking(test.getData(DataTickets.ITEM_STACK)) ? guard : idle)));
    }
}
