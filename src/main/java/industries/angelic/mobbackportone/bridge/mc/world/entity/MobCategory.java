package industries.angelic.mobbackportone.bridge.mc.world.entity;

import net.minecraft.entity.EnumCreatureType;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/MobCategory")
public enum MobCategory {

    MONSTER(EnumCreatureType.monster),
    CREATURE(EnumCreatureType.creature),
    AMBIENT(EnumCreatureType.ambient),
    AXOLOTLS(EnumCreatureType.waterCreature),
    UNDERGROUND_WATER_CREATURE(EnumCreatureType.waterCreature),
    WATER_CREATURE(EnumCreatureType.waterCreature),
    WATER_AMBIENT(EnumCreatureType.waterCreature),
    MISC(null);

    public final EnumCreatureType vanilla;

    MobCategory(EnumCreatureType vanilla) {
        this.vanilla = vanilla;
    }
}
