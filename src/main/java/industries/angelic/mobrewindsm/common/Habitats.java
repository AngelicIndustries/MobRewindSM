package industries.angelic.mobrewindsm.common;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.biomic.api.BiomicBiomeApi;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.snap.Snap;
import industries.angelic.mobrewindsm.common.trawler.Trawler;

public final class Habitats {

    private static final boolean BIOMIC = Loader.isModLoaded("biomic");

    private Habitats() {}

    public static BiomeGenBase at(Entity entity) {
        return at(
            entity.worldObj,
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.boundingBox.minY),
            MathHelper.floor_double(entity.posZ));
    }

    public static BiomeGenBase at(World world, int x, int y, int z) {
        return BIOMIC ? vertical(world, x, y, z) : world.getBiomeGenForCoords(x, z);
    }

    @Optional.Method(modid = "biomic")
    private static BiomeGenBase vertical(World world, int x, int y, int z) {
        return BiomicBiomeApi.getBiome(world, x, y, z);
    }

    public static boolean desert(BiomeGenBase biome) {
        return "Desert Dunes".equals(biome.biomeName) || "Golden Desert Spikes".equals(biome.biomeName);
    }

    public static boolean badlands(BiomeGenBase biome) {
        return "Badlands Balconies".equals(biome.biomeName) || "Mesa Monuments".equals(biome.biomeName)
            || "Carving Creaks".equals(biome.biomeName);
    }

    public static void spawns(BiomeGenBase biome) {
        if (Config.slithers && (biome == BiomeGenBase.swampland || biome.biomeID == 134
            || "Murky Marshlands".equals(biome.biomeName)
            || "Mangrove Swamp".equals(biome.biomeName))) {
            EntityRegistry.addSpawn(Slither.class, 120, 1, 3, EnumCreatureType.monster, biome);
            EntityRegistry.addSpawn(SlitherMatriarch.class, 80, 1, 1, EnumCreatureType.monster, biome);
        }
        if (Config.snaps && (biome == BiomeGenBase.desert || biome == BiomeGenBase.desertHills || desert(biome)))
            EntityRegistry.addSpawn(Snap.class, 20, 3, 5, EnumCreatureType.monster, biome);
        if (Config.trawlers && (biome == BiomeGenBase.mesa || biome.biomeID == 165 || badlands(biome)))
            EntityRegistry.addSpawn(Trawler.class, 10, 1, 1, EnumCreatureType.monster, biome);
    }
}
