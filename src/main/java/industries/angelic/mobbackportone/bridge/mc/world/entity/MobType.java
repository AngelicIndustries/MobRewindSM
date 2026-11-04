package industries.angelic.mobbackportone.bridge.mc.world.entity;

import net.minecraft.entity.EnumCreatureAttribute;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/MobType")
public final class MobType {

    /** UNDEFINED */
    public static final MobType f_21640_ = new MobType(EnumCreatureAttribute.UNDEFINED);
    /** UNDEAD */
    public static final MobType f_21641_ = new MobType(EnumCreatureAttribute.UNDEAD);
    /** ARTHROPOD */
    public static final MobType f_21642_ = new MobType(EnumCreatureAttribute.ARTHROPOD);
    /** ILLAGER */
    public static final MobType f_21643_ = new MobType(EnumCreatureAttribute.UNDEFINED);
    /** WATER */
    public static final MobType f_21644_ = new MobType(EnumCreatureAttribute.UNDEFINED);

    public final EnumCreatureAttribute vanilla;

    private MobType(EnumCreatureAttribute vanilla) {
        this.vanilla = vanilla;
    }
}
