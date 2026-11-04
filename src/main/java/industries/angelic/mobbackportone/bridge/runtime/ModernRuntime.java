package industries.angelic.mobbackportone.bridge.runtime;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.bridge.forge.client.event.RegisterRenderersEvent;
import industries.angelic.mobbackportone.bridge.forge.registries.DeferredRegister;
import industries.angelic.mobbackportone.bridge.forge.registries.ForgeRegistries;
import industries.angelic.mobbackportone.bridge.forge.registries.ForgeRegistry;
import industries.angelic.mobbackportone.bridge.forge.registries.RegistryObject;
import industries.angelic.mobbackportone.bridge.mc.client.renderer.entity.EntityRendererContext;
import industries.angelic.mobbackportone.bridge.mc.client.renderer.entity.EntityRendererProvider;
import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityType;
import industries.angelic.mobbackportone.bridge.mc.world.entity.ai.attributes.AttributeSupplier;
import industries.angelic.mobbackportone.source.SkarrierMobsSource;

/** Starts the converted mod: registers the content the bridge covers with 1.7.10. */
public final class ModernRuntime {

    private static final String INIT = SkarrierMobsSource.GENERATED_PACKAGE + ".init.";
    /** Entities the bridge covers so far. The rest stay unregistered until it does. */
    private static final Set<String> SUPPORTED_ENTITIES = new HashSet<>(
        Arrays.asList("slither", "slither_matriarch", "slither_spawner_dummy"));

    private static final Map<EntityType<?>, Class<? extends Entity>> REGISTERED = new HashMap<>();

    private ModernRuntime() {}

    public static void bootCommon() {
        if (MobBackportOne.isDebugMode() && Boolean.getBoolean("mobbackportone.linkageCheck")) {
            // Client classes can't load on a dedicated server
            LinkageCheck.run(
                industries.angelic.mobbackportone.core.SourceBootstrap.getCacheJar(),
                SkarrierMobsSource.GENERATED_PACKAGE + ".client.");
        }
        try {
            ModernItems.register();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            MobBackportOne.LOG.error("Couldn't register Skarrier Mobs' items", e);
        }
        try {
            registerEntities();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            MobBackportOne.LOG.error("Couldn't register Skarrier Mobs' entities", e);
        }
        ForgeEvents.register(industries.angelic.mobbackportone.core.SourceBootstrap.getCacheJar());
    }

    @SideOnly(Side.CLIENT)
    public static void bootClient() {
        try {
            registerRenderers();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            MobBackportOne.LOG.error("Couldn't register Skarrier Mobs' renderers", e);
        }
    }

    private static void registerEntities() throws ReflectiveOperationException {
        Class<?> holder = Class.forName(INIT + "SkarrierMobsModEntities");
        DeferredRegister<?> register = (DeferredRegister<?>) holder.getField("REGISTRY")
            .get(null);
        Map<RegistryObject<?>, Field> fields = registryFields(holder);

        List<? extends RegistryObject<?>> entries = register.getEntries();
        // Network ids follow the converted registry's order, so they don't depend on what's enabled
        for (int id = 0; id < entries.size(); id++) {
            RegistryObject<?> entry = entries.get(id);
            String name = entry.getId()
                .getResourcePath();
            if (!SUPPORTED_ENTITIES.contains(name)) continue;
            Field field = fields.get(entry);
            Class<? extends Entity> entityClass = field == null ? null : entityClass(field);
            if (entityClass == null) {
                MobBackportOne.LOG.error("Can't tell which class {} is", name);
                continue;
            }
            EntityType<?> type = (EntityType<?>) entry.get();
            register(id, name, type, entityClass, entry);
        }
        MobBackportOne.LOG.info("Registered {} of {} Skarrier Mobs entities", REGISTERED.size(), entries.size());

        Map<String, EntityType<?>> byName = new HashMap<>();
        for (EntityType<?> type : REGISTERED.keySet()) byName.put(type.name, type);
        Map<EntityType<?>, Class<?>> classes = new HashMap<>(REGISTERED);
        NaturalSpawns.register(industries.angelic.mobbackportone.core.SourceBootstrap.getCacheJar(), byName, classes);
        cpw.mods.fml.common.FMLCommonHandler.instance()
            .bus()
            .register(ServerWork.INSTANCE);
    }

    private static void register(int id, String name, EntityType<?> type, Class<? extends Entity> entityClass,
        RegistryObject<?> entry) {
        EntityTypes.put(entityClass, type);
        ((ForgeRegistry<EntityType<?>>) ForgeRegistries.ENTITY_TYPES).put(entry.getId(), type);
        int trackingRange = Math.max(64, Math.min(160, type.trackingRangeChunks * 16));
        EntityRegistry.registerModEntity(
            entityClass,
            name,
            id,
            MobBackportOne.instance,
            trackingRange,
            type.updateInterval,
            type.velocityUpdates);
        REGISTERED.put(type, entityClass);

        try {
            Method createAttributes = entityClass.getMethod("createAttributes");
            AttributeSupplier.Builder builder = (AttributeSupplier.Builder) createAttributes.invoke(null);
            ModernEntities.putAttributes(type, builder.m_22265_());
        } catch (NoSuchMethodException ignored) {
            // Not a living entity
        } catch (ReflectiveOperationException | RuntimeException e) {
            MobBackportOne.LOG.error("Couldn't read {}'s attributes", name, e);
        }
        try {
            entityClass.getMethod("init")
                .invoke(null);
        } catch (NoSuchMethodException ignored) {} catch (ReflectiveOperationException | RuntimeException e) {
            MobBackportOne.LOG.error("Couldn't set up {}'s spawning", name, e);
        }
    }

    @SideOnly(Side.CLIENT)
    private static void registerRenderers() throws ReflectiveOperationException {
        Class<?> holder = Class.forName(INIT + "SkarrierMobsModEntityRenderers");
        RegisterRenderersEvent event = new RegisterRenderersEvent();
        holder.getMethod("registerEntityRenderers", RegisterRenderersEvent.class)
            .invoke(null, event);
        for (Map.Entry<EntityType<?>, EntityRendererProvider> renderer : event.renderers.entrySet()) {
            Class<? extends Entity> entityClass = REGISTERED.get(renderer.getKey());
            if (entityClass == null) continue;
            Render render;
            try {
                render = renderer.getValue()
                    .m_174009_(EntityRendererContext.INSTANCE);
            } catch (RuntimeException | LinkageError e) {
                // Its renderer needs bridge support that doesn't exist yet; better invisible than a white box
                MobBackportOne.LOG
                    .warn("{} has no working renderer yet: {}", renderer.getKey().name, String.valueOf(e));
                render = new NothingRender();
            }
            RenderingRegistry.registerEntityRenderingHandler(entityClass, render);
        }
    }

    private static Map<RegistryObject<?>, Field> registryFields(Class<?> holder) throws IllegalAccessException {
        Map<RegistryObject<?>, Field> fields = new HashMap<>();
        for (Field field : holder.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == RegistryObject.class) {
                fields.put((RegistryObject<?>) field.get(null), field);
            }
        }
        return fields;
    }

    /** RegistryObject&lt;EntityType&lt;X&gt;&gt; gives X. */
    @SuppressWarnings("unchecked")
    private static Class<? extends Entity> entityClass(Field field) {
        Type type = field.getGenericType();
        for (int depth = 0; depth < 2 && type instanceof ParameterizedType; depth++) {
            type = ((ParameterizedType) type).getActualTypeArguments()[0];
        }
        return type instanceof Class && Entity.class.isAssignableFrom((Class<?>) type) ? (Class<? extends Entity>) type
            : null;
    }

    static List<String> supportedEntities() {
        return Arrays.asList(SUPPORTED_ENTITIES.toArray(new String[0]));
    }

    @SideOnly(Side.CLIENT)
    private static final class NothingRender extends Render {

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {}

        @Override
        protected net.minecraft.util.ResourceLocation getEntityTexture(Entity entity) {
            return null;
        }
    }
}
