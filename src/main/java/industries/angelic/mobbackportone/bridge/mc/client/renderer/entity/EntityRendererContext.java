package industries.angelic.mobbackportone.bridge.mc.client.renderer.entity;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** What 1.20 hands renderer constructors; 1.7.10 renderers need none of it. */
@Mirrors("net/minecraft/client/renderer/entity/EntityRendererProvider$Context")
public class EntityRendererContext {

    public static final EntityRendererContext INSTANCE = new EntityRendererContext();
}
