package industries.angelic.mobbackportone.bridge.mc.world.item;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.world.food.FoodProperties;

@Mirrors("net/minecraft/world/item/Item$Properties")
public class ItemProperties {

    int maxStackSize = 64;
    int maxDamage;
    Rarity rarity = Rarity.COMMON;
    FoodProperties food;
    boolean fireResistant;

    /** stacksTo(int) */
    public ItemProperties m_41487_(int size) {
        this.maxStackSize = size;
        return this;
    }

    /** durability(int) */
    public ItemProperties m_41503_(int durability) {
        this.maxDamage = durability;
        this.maxStackSize = 1;
        return this;
    }

    /** rarity(Rarity) */
    public ItemProperties m_41497_(Rarity rarity) {
        this.rarity = rarity;
        return this;
    }

    /** food(FoodProperties) */
    public ItemProperties m_41489_(FoodProperties food) {
        this.food = food;
        return this;
    }

    /** fireResistant() */
    public ItemProperties m_41486_() {
        this.fireResistant = true;
        return this;
    }
}
