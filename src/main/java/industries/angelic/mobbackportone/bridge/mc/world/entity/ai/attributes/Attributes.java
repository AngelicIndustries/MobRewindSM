package industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes;

import net.minecraft.entity.SharedMonsterAttributes;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/world/entity/ai/attributes/Attributes")
public final class Attributes {

    /** MAX_HEALTH */
    public static final Attribute f_22276_ = new Attribute(SharedMonsterAttributes.maxHealth, true);
    /** FOLLOW_RANGE */
    public static final Attribute f_22277_ = new Attribute(SharedMonsterAttributes.followRange, true);
    /** KNOCKBACK_RESISTANCE */
    public static final Attribute f_22278_ = new Attribute(SharedMonsterAttributes.knockbackResistance, true);
    /** MOVEMENT_SPEED */
    public static final Attribute f_22279_ = new Attribute(SharedMonsterAttributes.movementSpeed, true);
    /** FLYING_SPEED */
    public static final Attribute f_22280_ = Attribute.custom("flyingSpeed", 0.4, 0.0, 1024.0);
    /** ATTACK_DAMAGE */
    public static final Attribute f_22281_ = new Attribute(SharedMonsterAttributes.attackDamage, true);
    /** ATTACK_KNOCKBACK */
    public static final Attribute f_22282_ = Attribute.custom("attackKnockback", 0.0, 0.0, 5.0);
    /** ATTACK_SPEED */
    public static final Attribute f_22283_ = Attribute.custom("attackSpeed", 4.0, 0.0, 1024.0);
    /** ARMOR */
    public static final Attribute f_22284_ = Attribute.custom("armor", 0.0, 0.0, 30.0);
    /** ARMOR_TOUGHNESS */
    public static final Attribute f_22285_ = Attribute.custom("armorToughness", 0.0, 0.0, 20.0);
    /** LUCK */
    public static final Attribute f_22286_ = Attribute.custom("luck", 0.0, -1024.0, 1024.0);
    /** SPAWN_REINFORCEMENTS_CHANCE */
    public static final Attribute f_22287_ = Attribute.custom("spawnReinforcements", 0.0, 0.0, 1.0);
    /** JUMP_STRENGTH */
    public static final Attribute f_22288_ = Attribute.custom("jumpStrength", 0.7, 0.0, 2.0);

    private Attributes() {}
}
