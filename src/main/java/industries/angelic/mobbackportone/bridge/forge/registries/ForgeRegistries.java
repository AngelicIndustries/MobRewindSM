package industries.angelic.mobbackportone.bridge.forge.registries;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.sounds.SoundEvent;
import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityType;

@Mirrors("net/minecraftforge/registries/ForgeRegistries")
public final class ForgeRegistries {

    public static final IForgeRegistry<EntityType<?>> ENTITY_TYPES = new ForgeRegistry<>("entity_type");
    public static final IForgeRegistry<Object> ITEMS = new ForgeRegistry<>("item");
    public static final IForgeRegistry<Object> BLOCKS = new ForgeRegistry<>("block");
    public static final IForgeRegistry<Object> BLOCK_ENTITY_TYPES = new ForgeRegistry<>("block_entity_type");
    public static final IForgeRegistry<Object> MOB_EFFECTS = new ForgeRegistry<>("mob_effect");
    public static final IForgeRegistry<Object> POTIONS = new ForgeRegistry<>("potion");
    public static final IForgeRegistry<Object> ENCHANTMENTS = new ForgeRegistry<>("enchantment");
    public static final IForgeRegistry<Object> PARTICLE_TYPES = new ForgeRegistry<>("particle_type");
    public static final IForgeRegistry<Object> MENU_TYPES = new ForgeRegistry<>("menu");
    /** Sounds need no registration in 1.7.10, so any name resolves. */
    public static final IForgeRegistry<SoundEvent> SOUND_EVENTS = new ForgeRegistry<SoundEvent>("sound_event") {

        @Override
        public SoundEvent getValue(ResourceLocation key) {
            return SoundEvent.of(key);
        }

        @Override
        public boolean containsKey(ResourceLocation key) {
            return true;
        }
    };

    private ForgeRegistries() {}
}
