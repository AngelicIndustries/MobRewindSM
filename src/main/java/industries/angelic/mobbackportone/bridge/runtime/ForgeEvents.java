package industries.angelic.mobbackportone.bridge.runtime;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.bridge.forge.event.entity.living.LivingHurtEvent;
import industries.angelic.mobbackportone.bridge.forge.event.entity.living.LivingTickEvent;
import industries.angelic.mobbackportone.bridge.forge.eventbus.Event;

/**
 * Passes 1.7.10 Forge events to the converted mod's subscribers as their 1.20 mirrors. A subscriber that throws is
 * logged once and left out from then on, so a gap in the bridge doesn't flood the log.
 */
public final class ForgeEvents {

    private static final String SUBSCRIBERS = "META-INF/mobbackportone/subscribers.txt";
    private static final String LIVING_HURT = "net/minecraftforge/event/entity/living/LivingHurtEvent";
    private static final String LIVING_TICK = "net/minecraftforge/event/entity/living/LivingEvent$LivingTickEvent";
    /** The 1.20 events relayed so far. */
    private static final java.util.Set<String> SUPPORTED = new java.util.HashSet<>(
        java.util.Arrays.asList(LIVING_HURT, LIVING_TICK));

    private final Map<String, List<Method>> byEvent = new HashMap<>();

    private ForgeEvents() {}

    public static void register(File cacheJar) {
        ForgeEvents events = new ForgeEvents();
        int supported = 0;
        int unsupported = 0;
        try (ZipFile zip = new ZipFile(cacheJar)) {
            ZipEntry entry = zip.getEntry(SUBSCRIBERS);
            if (entry == null) return;
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] p = line.trim()
                        .split(" ");
                    if (p.length != 4 || !"FORGE".equals(p[3])) continue;
                    if (!SUPPORTED.contains(p[2])) {
                        unsupported++;
                        continue;
                    }
                    Method method = find(p[0], p[1]);
                    if (method != null) {
                        events.byEvent.computeIfAbsent(p[2], k -> new ArrayList<>())
                            .add(method);
                        supported++;
                    }
                }
            }
        } catch (IOException e) {
            MobBackportOne.LOG.error("Couldn't read the converted event subscribers", e);
            return;
        }
        MinecraftForge.EVENT_BUS.register(events);
        MobBackportOne.LOG
            .info("Relaying events to {} converted subscribers ({} wait for bridge support)", supported, unsupported);
    }

    private static Method find(String owner, String name) {
        try {
            Class<?> type = Class.forName(owner.replace('/', '.'), false, ForgeEvents.class.getClassLoader());
            for (Method method : type.getMethods()) {
                if (method.getName()
                    .equals(name) && method.getParameterTypes().length == 1) return method;
            }
        } catch (ClassNotFoundException | LinkageError e) {
            MobBackportOne.debug("Subscriber " + owner + " doesn't load: " + e);
        }
        return null;
    }

    @SubscribeEvent
    public void onLivingHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        List<Method> subscribers = byEvent.get(LIVING_HURT);
        if (subscribers == null) return;
        LivingHurtEvent mirror = new LivingHurtEvent(event.entityLiving, event.source, event.ammount);
        post(subscribers, mirror);
        event.ammount = mirror.getAmount();
        if (mirror.isCanceled()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLivingUpdate(net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent event) {
        List<Method> subscribers = byEvent.get(LIVING_TICK);
        if (subscribers == null || subscribers.isEmpty()) return;
        LivingTickEvent mirror = new LivingTickEvent(event.entityLiving);
        post(subscribers, mirror);
        if (mirror.isCanceled()) event.setCanceled(true);
    }

    private static void post(List<Method> subscribers, Event mirror) {
        for (int i = 0; i < subscribers.size(); i++) {
            Method method = subscribers.get(i);
            try {
                method.invoke(null, mirror);
            } catch (InvocationTargetException | IllegalAccessException | IllegalArgumentException e) {
                // Usually content the bridge doesn't cover yet; MissingBridge has already said what's missing
                Throwable cause = e instanceof InvocationTargetException ? e.getCause() : e;
                MobBackportOne.debug(
                    "Leaving out " + method.getDeclaringClass()
                        .getSimpleName() + "." + method.getName() + ": " + cause);
                subscribers.remove(i--);
            }
            if (mirror.isCanceled()) return;
        }
    }
}
