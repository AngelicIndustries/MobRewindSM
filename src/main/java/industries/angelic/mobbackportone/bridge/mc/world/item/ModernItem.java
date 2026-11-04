package industries.angelic.mobbackportone.bridge.mc.world.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import industries.angelic.mobbackportone.bridge.annotation.ModernBase;
import industries.angelic.mobbackportone.bridge.mc.network.chat.Component;
import industries.angelic.mobbackportone.bridge.mc.world.food.FoodProperties;
import industries.angelic.mobbackportone.bridge.runtime.MissingBridgeException;

/** What converted 1.20 items extend: 1.7.10's item hooks call the 1.20 methods they override. */
@ModernBase("net/minecraft/world/item/Item")
public class ModernItem extends Item {

    private final ItemProperties properties;

    public ModernItem(ItemProperties properties) {
        this.properties = properties;
        setMaxStackSize(properties.maxStackSize);
        if (properties.maxDamage > 0) setMaxDamage(properties.maxDamage);
    }

    public FoodProperties food() {
        return properties.food;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return properties.rarity.vanilla;
    }

    // Eating, for items with food properties

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return properties.food != null ? EnumAction.eat : EnumAction.none;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return this.m_8105_(stack);
    }

    /** getUseDuration(ItemStack) */
    public int m_8105_(ItemStack stack) {
        if (properties.food == null) return 0;
        return properties.food.fast ? 16 : 32;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        FoodProperties food = properties.food;
        if (food != null && player.canEat(food.alwaysEdible)) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    /** A converted override that reaches an unbridged member stops there instead of crashing; it's logged once. */
    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        try {
            return this.m_5922_(stack, world, player);
        } catch (MissingBridgeException e) {
            return stack;
        }
    }

    /** finishUsingItem(ItemStack, Level, LivingEntity): eats it, as 1.20 does for food */
    public ItemStack m_5922_(ItemStack stack, World world, EntityLivingBase entity) {
        FoodProperties food = properties.food;
        if (food == null) return stack;
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (!player.capabilities.isCreativeMode) stack.stackSize--;
            player.getFoodStats()
                .addStats(food.nutrition, food.saturationModifier);
            world.playSoundAtEntity(player, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
        } else {
            stack.stackSize--;
        }
        if (!world.isRemote) {
            for (FoodProperties.Effect effect : food.effects) {
                PotionEffect vanilla = effect.effect.toVanilla();
                if (vanilla != null && world.rand.nextFloat() < effect.probability) entity.addPotionEffect(vanilla);
            }
        }
        return stack;
    }

    // Tooltips

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        List<Component> components = new ArrayList<>();
        try {
            this.m_7373_(stack, player == null ? null : player.worldObj, components, () -> advanced);
        } catch (MissingBridgeException ignored) {}
        for (Component component : components) lines.add(component.getString());
    }

    /** appendHoverText(ItemStack, Level, List, TooltipFlag) */
    public void m_7373_(ItemStack stack, World world, List<Component> lines, TooltipFlag flag) {}
}
