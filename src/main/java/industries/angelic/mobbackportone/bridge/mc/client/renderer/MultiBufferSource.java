package industries.angelic.mobbackportone.bridge.mc.client.renderer;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** 1.7.10 draws immediately, so converted renderers get no buffers. */
@Mirrors("net/minecraft/client/renderer/MultiBufferSource")
public interface MultiBufferSource {
}
