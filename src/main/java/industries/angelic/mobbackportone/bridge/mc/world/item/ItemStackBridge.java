package industries.angelic.mobbackportone.bridge.mc.world.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(value = "net/minecraft/world/item/ItemStack", target = "net/minecraft/item/ItemStack")
public final class ItemStackBridge {

    private ItemStackBridge() {}

    /** getCount() */
    public static int m_41613_(ItemStack stack) {
        return stack.stackSize;
    }

    /** shrink(int) */
    public static void m_41774_(ItemStack stack, int amount) {
        stack.stackSize -= amount;
    }

    /** getItem() */
    public static Item m_41720_(ItemStack stack) {
        return stack.getItem();
    }

    /** isEmpty() */
    public static boolean m_41619_(ItemStack stack) {
        return stack == null || stack.getItem() == null || stack.stackSize <= 0;
    }
}
