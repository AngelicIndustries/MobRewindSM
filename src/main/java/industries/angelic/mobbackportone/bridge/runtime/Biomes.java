package industries.angelic.mobbackportone.bridge.runtime;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.bridge.mc.core.Holder;

/** Which 1.7.10 biomes stand in for each 1.20 biome, from vanilla-biomes.properties. */
public final class Biomes {

    private static final Properties TABLE = new Properties();

    static {
        try (InputStream in = Biomes.class.getResourceAsStream("/assets/mobbackportone/vanilla-biomes.properties")) {
            if (in != null) TABLE.load(in);
        } catch (IOException e) {
            MobBackportOne.LOG.error("Couldn't read the vanilla biome table", e);
        }
    }

    private Biomes() {}

    /** The 1.7.10 biomes for a 1.20 biome id such as minecraft:mangrove_swamp. */
    public static List<BiomeGenBase> forId(String id) {
        String path = id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
        String ids = TABLE.getProperty(path);
        if (ids == null) {
            MobBackportOne.debug("No 1.7.10 biome for " + id);
            return Collections.emptyList();
        }
        List<BiomeGenBase> biomes = new ArrayList<>();
        for (String number : ids.split(",")) {
            if (number.trim()
                .isEmpty()) continue;
            int biomeId = Integer.parseInt(number.trim());
            BiomeGenBase biome = biomeId >= 0 && biomeId < BiomeGenBase.getBiomeGenArray().length
                ? BiomeGenBase.getBiomeGenArray()[biomeId]
                : null;
            if (biome != null) biomes.add(biome);
        }
        return biomes;
    }

    public static List<BiomeGenBase> all() {
        Set<BiomeGenBase> biomes = new LinkedHashSet<>();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome != null) biomes.add(biome);
        }
        return new ArrayList<>(biomes);
    }

    public static Holder<BiomeGenBase> holder(BiomeGenBase biome) {
        return new Holder<BiomeGenBase>() {

            @Override
            public BiomeGenBase value() {
                return biome;
            }

            @Override
            public boolean m_203373_(ResourceLocation id) {
                return forId(id.toString()).contains(biome);
            }
        };
    }
}
