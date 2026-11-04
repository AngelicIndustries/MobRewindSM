package industries.angelic.mobbackportone.bridge.mc.client.renderer.entity;

import net.minecraft.client.renderer.entity.Render;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/client/renderer/entity/EntityRendererProvider")
public interface EntityRendererProvider {

    /** create(Context) */
    Render m_174009_(EntityRendererContext context);
}
