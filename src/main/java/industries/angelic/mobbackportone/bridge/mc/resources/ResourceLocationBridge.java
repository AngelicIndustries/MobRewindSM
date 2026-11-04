package industries.angelic.mobbackportone.bridge.mc.resources;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;

@BridgeFor(value = "net/minecraft/resources/ResourceLocation", target = "net/minecraft/util/ResourceLocation")
public final class ResourceLocationBridge {

    private ResourceLocationBridge() {}

    public static ResourceLocation new$(String location) {
        return new ResourceLocation(location);
    }

    public static ResourceLocation new$(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    /** getPath() */
    public static String m_135815_(ResourceLocation location) {
        return location.getResourcePath();
    }

    /** getNamespace() */
    public static String m_135827_(ResourceLocation location) {
        return location.getResourceDomain();
    }
}
