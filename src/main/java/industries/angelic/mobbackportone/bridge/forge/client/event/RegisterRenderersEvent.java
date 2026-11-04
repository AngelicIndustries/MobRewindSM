package industries.angelic.mobbackportone.bridge.forge.client.event;

import java.util.LinkedHashMap;
import java.util.Map;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;
import industries.angelic.mobbackportone.bridge.mc.client.renderer.entity.EntityRendererProvider;
import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityType;

@Mirrors("net/minecraftforge/client/event/EntityRenderersEvent$RegisterRenderers")
public class RegisterRenderersEvent {

    public final Map<EntityType<?>, EntityRendererProvider> renderers = new LinkedHashMap<>();

    public void registerEntityRenderer(EntityType<?> type, EntityRendererProvider provider) {
        renderers.put(type, provider);
    }
}
