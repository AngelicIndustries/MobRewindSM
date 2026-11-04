package industries.angelic.mobbackportone.bridge.mc.client.renderer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/**
 * Just what 1.7.10 rendering needs to know about a 1.20 render type. None of these turn off depth writes except
 * eyes, as in 1.20.
 */
@Mirrors("net/minecraft/client/renderer/RenderType")
public final class RenderType {

    private static final Map<String, RenderType> CACHE = new ConcurrentHashMap<>();

    public final ResourceLocation texture;
    /** Alpha blended instead of alpha tested. */
    public final boolean translucent;
    /** Back faces hidden. */
    public final boolean cull;
    /** Additive, fullbright and without depth writes, like eyes. */
    public final boolean emissive;

    private RenderType(ResourceLocation texture, boolean translucent, boolean cull, boolean emissive) {
        this.texture = texture;
        this.translucent = translucent;
        this.cull = cull;
        this.emissive = emissive;
    }

    private static RenderType of(String kind, ResourceLocation texture, boolean translucent, boolean cull,
        boolean emissive) {
        return CACHE.computeIfAbsent(kind + '|' + texture, key -> new RenderType(texture, translucent, cull, emissive));
    }

    /** entityCutout(ResourceLocation) */
    public static RenderType m_110452_(ResourceLocation texture) {
        return of("cutout", texture, false, true, false);
    }

    /** entityCutoutNoCull(ResourceLocation) */
    public static RenderType m_110458_(ResourceLocation texture) {
        return of("cutout_no_cull", texture, false, false, false);
    }

    /** entityTranslucent(ResourceLocation) */
    public static RenderType m_110473_(ResourceLocation texture) {
        return of("translucent", texture, true, false, false);
    }

    /** eyes(ResourceLocation) */
    public static RenderType m_110488_(ResourceLocation texture) {
        return of("eyes", texture, true, false, true);
    }
}
