package industries.angelic.mobbackportone.bridge.mc.client.renderer;

import net.minecraft.util.ResourceLocation;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** Just what 1.7.10 rendering needs to know about a 1.20 render type. */
@Mirrors("net/minecraft/client/renderer/RenderType")
public final class RenderType {

    public final ResourceLocation texture;
    public final boolean translucent;
    /** Drawn fullbright, like eyes. */
    public final boolean emissive;

    private RenderType(ResourceLocation texture, boolean translucent, boolean emissive) {
        this.texture = texture;
        this.translucent = translucent;
        this.emissive = emissive;
    }

    /** entityCutout(ResourceLocation) */
    public static RenderType m_110452_(ResourceLocation texture) {
        return new RenderType(texture, false, false);
    }

    /** entityCutoutNoCull(ResourceLocation) */
    public static RenderType m_110458_(ResourceLocation texture) {
        return new RenderType(texture, false, false);
    }

    /** entityTranslucent(ResourceLocation) */
    public static RenderType m_110473_(ResourceLocation texture) {
        return new RenderType(texture, true, false);
    }

    /** eyes(ResourceLocation) */
    public static RenderType m_110488_(ResourceLocation texture) {
        return new RenderType(texture, true, true);
    }
}
