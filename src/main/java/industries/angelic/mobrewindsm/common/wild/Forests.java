package industries.angelic.mobrewindsm.common.wild;

import java.util.Locale;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.SpawnRules;

public final class Forests {

    static final Item FANG = new Item().setUnlocalizedName("mobrewindsm.dangle_fang")
        .setTextureName("mobrewindsm:dangle_fang");

    private Forests() {}

    public static void register() {
        MutatedShoot.register();
        EntityRegistry.registerModEntity(Dangle.class, "dangle", 37, MobRewindSM.instance, 96, 3, true);
        EntityRegistry.registerModEntity(Glowin.class, "glowin", 38, MobRewindSM.instance, 80, 3, true);
        Replacements.own("mobrewindsm.dangle", Dangle.class, Dangle.BRAIN);
        Replacements.own("mobrewindsm.glowin", Glowin.class, Glowin.BRAIN);
        DangleEgg.register(null);
        for (BambooKind kind : BambooKind.values()) DangleEgg.register(kind);
        WildMobs.egg(
            "glowin",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "glowin",
                -13813724,
                -1589,
                Glowin::new,
                () -> Config.spawnEggs && Config.glowins));
        GameRegistry.registerItem(FANG, "dangle_fang");
        if (Config.dangles) {
            FANG.setCreativeTab(CreativeTabs.tabMaterials);
            GameRegistry.addShapelessRecipe(
                new ItemStack(Items.fermented_spider_eye, 8),
                FANG,
                Items.spider_eye,
                Items.spider_eye,
                Items.spider_eye,
                Items.spider_eye,
                Items.spider_eye,
                Items.spider_eye,
                Items.spider_eye,
                Items.spider_eye);
        }
    }

    private static String name(BiomeGenBase biome) {
        return biome.biomeName == null ? ""
            : biome.biomeName.toLowerCase(Locale.ROOT)
                .replace(' ', '_');
    }

    private static boolean bamboo(String key) {
        return key.endsWith("bamboo_jungle") || key.endsWith("bamboo_basin");
    }

    private static boolean dark(String key) {
        return key.endsWith("dark_forest") || key.endsWith("black_forest") || key.endsWith("roofed_forest");
    }

    private static boolean dangleHabitat(BiomeGenBase biome) {
        return bamboo(name(biome))
            || Config.vanillaHabitats && (biome == BiomeGenBase.jungle || biome == BiomeGenBase.jungleHills);
    }

    static boolean bamboo(World world, int x, int y, int z) {
        return dangleHabitat(world.getBiomeGenForCoords(x, z)) || bamboo(WildMobs.biome(world, x, y, z));
    }

    static boolean dark(World world, int x, int y, int z) {
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        return biome == BiomeGenBase.roofedForest || dark(name(biome)) || dark(WildMobs.biome(world, x, y, z));
    }

    public static void spawns(BiomeGenBase biome) {
        if (Config.dangles && dangleHabitat(biome))
            SpawnRules.addSpawn(Dangle.class, 50, 1, 1, EnumCreatureType.monster, biome);
        if (Config.glowins && (biome == BiomeGenBase.roofedForest || dark(name(biome))))
            SpawnRules.addSpawn(Glowin.class, 12, 1, 2, EnumCreatureType.monster, biome);
    }
}
