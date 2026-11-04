package industries.angelic.mobbackportone.bridge.mc.sounds;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** A 1.20 sound, played under its 1.7.10 name. */
@Mirrors("net/minecraft/sounds/SoundEvent")
public final class SoundEvent {

    private static final Map<String, SoundEvent> BY_LOCATION = new ConcurrentHashMap<>();
    private static final Properties VANILLA = new Properties();

    static {
        try (
            InputStream in = SoundEvent.class.getResourceAsStream("/assets/mobbackportone/vanilla-sounds.properties")) {
            if (in != null) VANILLA.load(in);
        } catch (IOException e) {
            MobBackportOne.LOG.error("Couldn't read the vanilla sound table", e);
        }
    }

    public final ResourceLocation location;
    /** The 1.7.10 sound name, or null when 1.7.10 has no equivalent. */
    public final String vanillaName;

    private SoundEvent(ResourceLocation location, String vanillaName) {
        this.location = location;
        this.vanillaName = vanillaName;
    }

    public static SoundEvent of(ResourceLocation location) {
        return BY_LOCATION.computeIfAbsent(location.toString(), key -> {
            if (!"minecraft".equals(location.getResourceDomain())) return new SoundEvent(location, key);
            String vanilla = VANILLA.getProperty(location.getResourcePath());
            if (vanilla == null) {
                MobBackportOne.debug("No 1.7.10 sound for " + key);
            }
            return new SoundEvent(location, vanilla == null || vanilla.isEmpty() ? null : vanilla);
        });
    }

    /** createVariableRangeEvent(ResourceLocation) */
    public static SoundEvent m_262824_(ResourceLocation location) {
        return of(location);
    }

    /** getLocation() */
    public ResourceLocation m_11660_() {
        return location;
    }
}
