package industries.angelic.mobbackportone.bridge.mc.world.item;

import net.minecraft.item.EnumRarity;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/item/Rarity")
public enum Rarity {

    COMMON(EnumRarity.common),
    UNCOMMON(EnumRarity.uncommon),
    RARE(EnumRarity.rare),
    EPIC(EnumRarity.epic);

    public final EnumRarity vanilla;

    Rarity(EnumRarity vanilla) {
        this.vanilla = vanilla;
    }
}
