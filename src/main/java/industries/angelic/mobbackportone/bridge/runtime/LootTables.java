package industries.angelic.mobbackportone.bridge.runtime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import industries.angelic.mobbackportone.MobBackportOne;

/** Runs the converted mod's entity loot tables, covering the features it uses. */
public final class LootTables {

    private static final Map<String, JsonObject> CACHE = new HashMap<>();
    private static final JsonObject NONE = new JsonObject();

    private LootTables() {}

    /** Drops the entity's loot; false when it has no loot table, so vanilla drops apply. */
    public static boolean drop(EntityLivingBase entity, String name, boolean killedByPlayer, int looting) {
        JsonObject table = table("entities/" + name);
        if (table == null) return false;
        Random random = entity.getRNG();
        JsonArray pools = table.has("pools") ? table.getAsJsonArray("pools") : new JsonArray();
        for (JsonElement poolElement : pools) {
            JsonObject pool = poolElement.getAsJsonObject();
            if (!conditions(pool, random, killedByPlayer, looting)) continue;
            int rolls = number(pool.get("rolls"), random, 1);
            for (int roll = 0; roll < rolls; roll++) {
                JsonObject entry = pick(pool.getAsJsonArray("entries"), random, killedByPlayer, looting);
                if (entry == null || !"minecraft:item".equals(type(entry))) continue;
                ItemStack stack = stack(entry, entity, random, looting);
                if (stack != null && stack.stackSize > 0) entity.entityDropItem(stack, 0.0F);
            }
        }
        return true;
    }

    private static synchronized JsonObject table(String path) {
        JsonObject table = CACHE.get(path);
        if (table == null) {
            JsonElement json = ConvertedData.json("data/" + MobBackportOne.MODID + "/loot_tables/" + path + ".json");
            table = json != null && json.isJsonObject() ? json.getAsJsonObject() : NONE;
            CACHE.put(path, table);
        }
        return table == NONE ? null : table;
    }

    private static JsonObject pick(JsonArray entries, Random random, boolean killedByPlayer, int looting) {
        List<JsonObject> candidates = new ArrayList<>();
        int total = 0;
        for (JsonElement element : entries) {
            JsonObject entry = element.getAsJsonObject();
            if (!conditions(entry, random, killedByPlayer, looting)) continue;
            candidates.add(entry);
            total += weight(entry);
        }
        if (total <= 0) return null;
        int choice = random.nextInt(total);
        for (JsonObject entry : candidates) {
            choice -= weight(entry);
            if (choice < 0) return entry;
        }
        return null;
    }

    private static int weight(JsonObject entry) {
        return entry.has("weight") ? entry.get("weight")
            .getAsInt() : 1;
    }

    private static ItemStack stack(JsonObject entry, EntityLivingBase entity, Random random, int looting) {
        String name = entry.get("name")
            .getAsString();
        Item item = (Item) Item.itemRegistry.getObject(name);
        if (item == null) {
            MobBackportOne.debug("Loot item " + name + " isn't in this game");
            return null;
        }
        ItemStack stack = new ItemStack(item, 1);
        if (entry.has("functions")) {
            for (JsonElement element : entry.getAsJsonArray("functions")) {
                JsonObject function = element.getAsJsonObject();
                String id = strip(
                    function.get("function")
                        .getAsString());
                if ("set_count".equals(id)) {
                    stack.stackSize = number(function.get("count"), random, 1);
                } else if ("looting_enchant".equals(id) && looting > 0) {
                    int extra = 0;
                    for (int i = 0; i < looting; i++) extra += number(function.get("count"), random, 0);
                    stack.stackSize += extra;
                    if (function.has("limit")) stack.stackSize = Math.min(
                        stack.stackSize,
                        function.get("limit")
                            .getAsInt());
                } else if ("furnace_smelt".equals(id) && entity.isBurning()) {
                    ItemStack smelted = FurnaceRecipes.smelting()
                        .getSmeltingResult(stack);
                    if (smelted != null) {
                        int count = stack.stackSize;
                        stack = smelted.copy();
                        stack.stackSize = count;
                    }
                }
            }
        }
        return stack;
    }

    private static boolean conditions(JsonObject holder, Random random, boolean killedByPlayer, int looting) {
        if (!holder.has("conditions")) return true;
        for (JsonElement element : holder.getAsJsonArray("conditions")) {
            JsonObject condition = element.getAsJsonObject();
            String id = strip(
                condition.get("condition")
                    .getAsString());
            if ("killed_by_player".equals(id) && !killedByPlayer) return false;
            if ("random_chance".equals(id) && random.nextFloat() >= condition.get("chance")
                .getAsFloat()) return false;
            if ("random_chance_with_looting".equals(id)) {
                float chance = condition.get("chance")
                    .getAsFloat()
                    + looting * condition.get("looting_multiplier")
                        .getAsFloat();
                if (random.nextFloat() >= chance) return false;
            }
        }
        return true;
    }

    /** A number provider: a constant, {min, max}, or a typed uniform or binomial. */
    private static int number(JsonElement value, Random random, int fallback) {
        if (value == null) return fallback;
        if (value.isJsonPrimitive()) return (int) Math.floor(value.getAsFloat());
        JsonObject range = value.getAsJsonObject();
        String type = range.has("type") ? strip(
            range.get("type")
                .getAsString())
            : "uniform";
        if ("binomial".equals(type)) {
            int n = range.get("n")
                .getAsInt();
            float p = range.get("p")
                .getAsFloat();
            int count = 0;
            for (int i = 0; i < n; i++) if (random.nextFloat() < p) count++;
            return count;
        }
        if ("constant".equals(type)) return (int) Math.floor(
            range.get("value")
                .getAsFloat());
        float min = range.get("min")
            .getAsFloat();
        float max = range.get("max")
            .getAsFloat();
        return Math.round(min + random.nextFloat() * (max - min));
    }

    private static String type(JsonObject entry) {
        return entry.has("type") ? entry.get("type")
            .getAsString() : "minecraft:item";
    }

    private static String strip(String id) {
        return id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
    }
}
