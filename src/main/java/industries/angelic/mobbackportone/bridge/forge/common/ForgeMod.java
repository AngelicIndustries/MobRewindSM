package industries.angelic.mobbackportone.bridge.forge.common;

import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.forge.registries.RegistryObject;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.Attribute;

/** Forge's extra attributes, which 1.7.10 entities never have. */
@Mirrors("net/minecraftforge/common/ForgeMod")
public final class ForgeMod {

    public static final RegistryObject<Attribute> SWIM_SPEED = unsupported("swim_speed", 1.0);
    public static final RegistryObject<Attribute> ENTITY_GRAVITY = unsupported("entity_gravity", 0.08);
    public static final RegistryObject<Attribute> BLOCK_REACH = unsupported("block_reach", 4.5);

    private ForgeMod() {}

    private static RegistryObject<Attribute> unsupported(String name, double defaultValue) {
        Attribute attribute = new Attribute(new RangedAttribute("forge." + name, defaultValue, -1024.0, 1024.0), false);
        return RegistryObject.of(new ResourceLocation("forge", name), attribute);
    }
}
