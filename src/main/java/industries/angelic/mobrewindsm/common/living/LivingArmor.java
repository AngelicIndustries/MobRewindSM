package industries.angelic.mobrewindsm.common.living;

import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;

import com.geckolib.animatable.GeoArmorItem;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.grave.GraveRitual;

public final class LivingArmor extends GeoArmorItem implements ISpecialArmor {

    private static final ArmorMaterial MATERIAL = EnumHelper
        .addArmorMaterial("MOBREWINDSM_SEMI_LIVING", 42, new int[] { 1, 1, 1, 1 }, 25);
    public static final LivingArmor MAW = new LivingArmor(0, "helmet", "maw");
    public static final LivingArmor BODY = new LivingArmor(1, "chestplate", "torso");
    public static final LivingArmor LEGS = new LivingArmor(2, "leggings", "legs");
    public static final LivingArmor CLAWS = new LivingArmor(3, "boots", "claws");
    private final String id;

    private LivingArmor(int slot, String piece, String icon) {
        super(MATERIAL, 0, slot);
        id = "semi_living_flesh_armor_" + piece;
        setUnlocalizedName("mobrewindsm." + id);
        setTextureName("mobrewindsm:semi_living_" + icon);
        if (!Config.semiLivingArmor) setCreativeTab(null);
    }

    static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("mrsm_living");

    public static void register() {
        EntityRegistry.registerModEntity(HealingFlesh.class, "healing_flesh", 24, MobRewindSM.instance, 64, 2, true);
        EntityRegistry
            .registerModEntity(MawBite.class, "semi_living_helmet_bite", 25, MobRewindSM.instance, 64, 1, true);
        EntityRegistry.registerModEntity(LivingSpike.class, "semi_living_spike", 26, MobRewindSM.instance, 64, 1, true);
        MAW.recipe("rar", "a a");
        BODY.recipe("a a", "ara", "rar");
        LEGS.recipe("aaa", "r r", "a a");
        CLAWS.recipe("r r", "a a");
        CHANNEL.registerMessage(Dash.class, Dash.class, 0, Side.SERVER);
        CHANNEL.registerMessage(Impact.class, Impact.class, 1, Side.CLIENT);
        if (Config.semiLivingArmor) {
            LivingEffects effects = new LivingEffects();
            MinecraftForge.EVENT_BUS.register(effects);
            FMLCommonHandler.instance()
                .bus()
                .register(effects);
        }
    }

    private void recipe(String... rows) {
        GameRegistry.registerItem(this, id);
        if (Config.semiLivingArmor)
            GameRegistry.addRecipe(new ItemStack(this), rows, 'a', GraveRitual.FLESH, 'r', Items.rotten_flesh);
    }

    boolean worn(EntityLivingBase wearer) {
        ItemStack item = wearer.getEquipmentInSlot(4 - armorType);
        return item != null && item.getItem() == this;
    }

    public static int count(EntityLivingBase wearer) {
        if (!Config.semiLivingArmor) return 0;
        return (MAW.worn(wearer) ? 1 : 0) + (BODY.worn(wearer) ? 1 : 0)
            + (LEGS.worn(wearer) ? 1 : 0)
            + (CLAWS.worn(wearer) ? 1 : 0);
    }

    // Forge sums the HUD contributions separately from the vanilla armor values used for damage.
    // Only subtract points that other pieces actually supply, so the HUD total cannot go negative.
    @Override
    public int getArmorDisplay(EntityPlayer player, ItemStack stack, int slot) {
        if (!Config.semiLivingArmor) return damageReduceAmount;
        int available = player.getTotalArmorValue() - count(player);
        for (int i = 0; i < slot; i++) {
            ItemStack prior = player.inventory.armorInventory[i];
            if (prior != null && prior.getItem() instanceof LivingArmor) available -= 2;
        }
        return -Math.max(0, Math.min(2, available));
    }

    @Override
    public ArmorProperties getProperties(EntityLivingBase entity, ItemStack stack, DamageSource source, double amount,
        int slot) {
        return new ArmorProperties(
            0,
            source.isUnblockable() ? 0 : damageReduceAmount / 25D,
            stack.getMaxDamage() + 1 - stack.getItemDamage());
    }

    @Override
    public void damageArmor(EntityLivingBase entity, ItemStack stack, DamageSource source, int amount, int slot) {
        stack.damageItem(amount, entity);
    }

    @Override
    public boolean getIsRepairable(ItemStack armor, ItemStack material) {
        return material.getItem() == GraveRitual.FLESH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin()
            .thenLoop("Idle");
        controllers.add(new AnimationController<LivingArmor>("idle", 5, test -> test.setAndContinue(idle)));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("item.mobrewindsm." + id + ".desc"));
        lines.add(StatCollector.translateToLocal("mobrewindsm.living.cost"));
        if (GuiScreen.isShiftKeyDown()) {
            lines.add(StatCollector.translateToLocal("mobrewindsm.living.bite"));
            lines.add(StatCollector.translateToLocal("mobrewindsm.living.spikes"));
        } else lines.add(StatCollector.translateToLocal("mobrewindsm.living.shift"));
    }
}
