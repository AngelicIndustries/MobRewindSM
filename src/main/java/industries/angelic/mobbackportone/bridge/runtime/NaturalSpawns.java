package industries.angelic.mobbackportone.bridge.runtime;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.bridge.mc.world.entity.EntityType;

/** Turns the converted Forge biome modifiers into 1.7.10 spawn entries for the registered entities. */
public final class NaturalSpawns {

    private static final String DIR = "data/" + MobBackportOne.MODID + "/forge/biome_modifier/";

    private NaturalSpawns() {}

    @SuppressWarnings("unchecked")
    public static void register(File cacheJar, Map<String, EntityType<?>> typesByName,
        Map<EntityType<?>, Class<?>> classes) {
        int added = 0;
        try (ZipFile zip = new ZipFile(cacheJar)) {
            for (ZipEntry entry : java.util.Collections.list(zip.entries())) {
                if (!entry.getName()
                    .startsWith(DIR)
                    || !entry.getName()
                        .endsWith(".json")) {
                    continue;
                }
                JsonObject modifier;
                try (Reader reader = new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8)) {
                    modifier = new JsonParser().parse(reader)
                        .getAsJsonObject();
                }
                if (!"forge:add_spawns".equals(
                    modifier.get("type")
                        .getAsString())) {
                    continue;
                }
                JsonElement spawners = modifier.get("spawners");
                List<JsonObject> list = new ArrayList<>();
                if (spawners.isJsonArray())
                    for (JsonElement e : spawners.getAsJsonArray()) list.add(e.getAsJsonObject());
                else list.add(spawners.getAsJsonObject());
                BiomeGenBase[] biomes = biomes(modifier.get("biomes"));
                for (JsonObject spawner : list) {
                    String type = spawner.get("type")
                        .getAsString();
                    String name = type.substring(type.indexOf(':') + 1);
                    EntityType<?> entityType = typesByName.get(name);
                    Class<?> entityClass = entityType == null ? null : classes.get(entityType);
                    if (entityClass == null || !EntityLiving.class.isAssignableFrom(entityClass)) continue;
                    EnumCreatureType category = entityType.category.vanilla;
                    if (category == null || biomes.length == 0) continue;
                    EntityRegistry.addSpawn(
                        (Class<? extends EntityLiving>) entityClass,
                        spawner.get("weight")
                            .getAsInt(),
                        spawner.get("minCount")
                            .getAsInt(),
                        spawner.get("maxCount")
                            .getAsInt(),
                        category,
                        biomes);
                    added++;
                    MobBackportOne.debug("Natural spawns for " + name + " in " + biomes.length + " biomes");
                }
            }
        } catch (IOException | RuntimeException e) {
            MobBackportOne.LOG.error("Couldn't read Skarrier Mobs' biome modifiers", e);
        }
        MobBackportOne.LOG.info("Added {} natural spawn entries", added);
    }

    /** A biome id, a list of ids, or {"type":"forge:any"}. Tags aren't used by Skarrier Mobs. */
    private static BiomeGenBase[] biomes(JsonElement selector) {
        Set<BiomeGenBase> biomes = new LinkedHashSet<>();
        if (selector.isJsonObject()) {
            String type = selector.getAsJsonObject()
                .get("type")
                .getAsString();
            if ("forge:any".equals(type)) biomes.addAll(Biomes.all());
            else MobBackportOne.LOG.warn("Unsupported biome selector {}", type);
        } else if (selector.isJsonArray()) {
            JsonArray ids = selector.getAsJsonArray();
            for (JsonElement id : ids) biomes.addAll(Biomes.forId(id.getAsString()));
        } else {
            biomes.addAll(Biomes.forId(selector.getAsString()));
        }
        return biomes.toArray(new BiomeGenBase[0]);
    }
}
