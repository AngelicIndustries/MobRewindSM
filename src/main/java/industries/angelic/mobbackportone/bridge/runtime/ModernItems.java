package industries.angelic.mobbackportone.bridge.runtime;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.bridge.forge.registries.DeferredRegister;
import industries.angelic.mobbackportone.bridge.forge.registries.ForgeRegistries;
import industries.angelic.mobbackportone.bridge.forge.registries.ForgeRegistry;
import industries.angelic.mobbackportone.bridge.forge.registries.RegistryObject;
import industries.angelic.mobbackportone.source.SkarrierMobsSource;

/** Registers the converted items the bridge covers. */
public final class ModernItems {

    /** Items the bridge covers so far. */
    private static final Set<String> SUPPORTED = new HashSet<>(
        Arrays.asList("raw_slither", "cooked_slither", "leeching_sack"));

    public static final CreativeTabs TAB = new CreativeTabs(MobBackportOne.MODID) {

        @Override
        public Item getTabIconItem() {
            Item icon = (Item) Item.itemRegistry.getObject(MobBackportOne.MODID + ":raw_slither");
            return icon != null ? icon : net.minecraft.init.Items.rotten_flesh;
        }
    };

    private ModernItems() {}

    static void register() throws ReflectiveOperationException {
        Class<?> holder = Class.forName(SkarrierMobsSource.GENERATED_PACKAGE + ".init.SkarrierMobsModItems");
        DeferredRegister<?> register = (DeferredRegister<?>) holder.getField("REGISTRY")
            .get(null);
        int registered = 0;
        List<? extends RegistryObject<?>> entries = register.getEntries();
        for (RegistryObject<?> entry : entries) {
            String name = entry.getId()
                .getResourcePath();
            if (!SUPPORTED.contains(name)) continue;
            Object value = entry.get();
            if (!(value instanceof Item)) {
                MobBackportOne.LOG.error("{} isn't an item", name);
                continue;
            }
            Item item = (Item) value;
            item.setUnlocalizedName(MobBackportOne.MODID + "." + name);
            item.setTextureName(icon(name));
            item.setCreativeTab(TAB);
            GameRegistry.registerItem(item, name);
            ((ForgeRegistry<Object>) ForgeRegistries.ITEMS).put(entry.getId(), item);
            registered++;
        }
        MobBackportOne.LOG.info("Registered {} of {} Skarrier Mobs items", registered, entries.size());
    }

    /** The icon from the item's 1.20 model, as a 1.7.10 icon name. */
    private static String icon(String name) {
        JsonElement model = ConvertedData.json("assets/" + MobBackportOne.MODID + "/models/item/" + name + ".json");
        if (model != null && model.isJsonObject()) {
            JsonObject textures = model.getAsJsonObject()
                .getAsJsonObject("textures");
            if (textures != null && textures.has("layer0")) {
                String texture = textures.get("layer0")
                    .getAsString();
                return texture.replace(":item/", ":");
            }
        }
        return MobBackportOne.MODID + ":" + name;
    }
}
