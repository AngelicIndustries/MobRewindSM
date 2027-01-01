package industries.angelic.mobrewindsm.common.wild;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.biomic.api.BiomicBiomeApi;
import industries.angelic.biomic.biome.BiomicBiomes;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.AlphaMob;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public final class WildMobs {

    public static final Item SCALE = material("wrought_scale"), FANG = material("wretched_fang");
    private static final boolean BIOMIC = Loader.isModLoaded("biomic");

    private WildMobs() {}

    private static Item material(String name) {
        return new Item().setUnlocalizedName("mobrewindsm." + name)
            .setTextureName("mobrewindsm:" + name);
    }

    public static void register() {
        GameRegistry.registerItem(SCALE, "wrought_scale");
        GameRegistry.registerItem(FANG, "wretched_fang");
        if (Config.wroughts) SCALE.setCreativeTab(CreativeTabs.tabMaterials);
        if (Config.wretches) FANG.setCreativeTab(CreativeTabs.tabMaterials);
        EntityRegistry.registerModEntity(Wrought.class, "wrought", 27, MobRewindSM.instance, 96, 3, true);
        EntityRegistry.registerModEntity(Wretch.class, "wretch", 28, MobRewindSM.instance, 96, 3, true);
        Replacements.own("mobrewindsm.wrought", Wrought.class, HeavyBrain.create(false));
        Replacements.own("mobrewindsm.wretch", Wretch.class, HeavyBrain.create(true));
        egg(
            "wrought",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "wrought",
                -13018812,
                -14147312,
                Wrought::new,
                () -> Config.spawnEggs && Config.wroughts));
        egg(
            "wretch",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "wretch",
                -15791868,
                -12767970,
                Wretch::new,
                () -> Config.spawnEggs && Config.wretches));
        MinecraftForge.EVENT_BUS.register(new WildMobs());
    }

    public static void egg(String id, ItemMobSpawnEgg egg) {
        GameRegistry.registerItem(egg, id + "_spawn_egg");
        egg.registerDispenserBehavior();
    }

    public static void spawns(BiomeGenBase biome) {
        for (SpawnListEntry entry : entries(biome, key(biome))) {
            SpawnRules.addSpawn(
                entry.entityClass,
                entry.itemWeight,
                entry.minGroupCount,
                entry.maxGroupCount,
                EnumCreatureType.monster,
                biome);
        }
    }

    private static List<SpawnListEntry> entries(BiomeGenBase biome, String key) {
        List<SpawnListEntry> entries = new ArrayList<>(3);
        boolean spikes = IceMob.spikes(biome, key);
        if (Config.frosts && spikes) entries.add(new SpawnListEntry(IceMob.Frost.class, 22, 1, 2));
        if (Config.freezes && (spikes || IceMob.peaks(biome, key)))
            entries.add(new SpawnListEntry(IceMob.Freeze.class, 10, 1, 1));
        if (Config.wretches
            && (Config.vanillaHabitats && biome == BiomeGenBase.roofedForest || "alexscaves:forlorn_hollows".equals(key)
                || !BIOMIC && "Forlorn Hollows".equalsIgnoreCase(biome.biomeName)))
            entries.add(new SpawnListEntry(Wretch.class, 14, 1, 1));
        return entries;
    }

    // Older Biomic saves can retain a vertical key but expose only the surface biome's spawn list.
    public static List<SpawnListEntry> layer(World world, ChunkPosition pos) {
        if (!BIOMIC || world.provider.dimensionId != 0 || !biomic(world)) return Collections.emptyList();
        String key = biome(world, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
        if (!key.equals("alexscaves:forlorn_hollows") && !key.endsWith("ice_spikes")
            && !key.endsWith("frosty_fingers")
            && !key.endsWith("frozen_peaks")
            && !key.endsWith("snowy_slopes")) return Collections.emptyList();
        BiomeGenBase biome = Habitats.at(world, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
        if (!AlphaMob.habitat(biome) || key.equals(registeredKey(biome))) return Collections.emptyList();
        return entries(biome, key);
    }

    static String key(BiomeGenBase biome) {
        return BIOMIC ? registeredKey(biome) : "";
    }

    @Optional.Method(modid = "biomic")
    private static String registeredKey(BiomeGenBase biome) {
        return String.valueOf(BiomicBiomes.getKey(biome));
    }

    public static void candidates(BiConsumer<Class<?>, BiPredicate<World, ChunkPosition>> register) {
        register.accept(
            Bowlder.class,
            (w, p) -> modernHeight(w, p.chunkPosY) < 40 && TrawlerWorld.unlocked(w)
                && cave(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, false));
        register.accept(
            Burrower.Eater.class,
            (w, p) -> Burrower.inRange(w, p.chunkPosY, false) && cave(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, true));
        register.accept(
            Burrower.Gorger.class,
            (w, p) -> Burrower.inRange(w, p.chunkPosY, true) && TrawlerWorld.unlocked(w)
                && cave(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, true));
        register.accept(
            Wrought.class,
            (w, p) -> Wrought.inRange(w, p.chunkPosY) && !sky(w, p)
                && cave(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, false));
        register.accept(Wretch.class, (w, p) -> Wretch.eligible(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ));
        register.accept(Blare.class, (w, p) -> Blare.caveHabitat(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ));
        register.accept(IceMob.Frost.class, (w, p) -> IceMob.eligible(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, false));
        register.accept(IceMob.Freeze.class, (w, p) -> IceMob.eligible(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, true));
        register.accept(Viruleon.class, (w, p) -> !sky(w, p) && TrawlerWorld.unlocked(w));
        register.accept(Quake.class, WildMobs::sky);
        register.accept(Gadlisk.class, (w, p) -> Gadlisk.eligible(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ));
        register.accept(Glowin.class, (w, p) -> modernHeight(w, p.chunkPosY) >= 64);
        register.accept(Dangle.class, (w, p) -> modernHeight(w, p.chunkPosY) >= 64);
        register.accept(Hellamander.class, (w, p) -> p.chunkPosY > 30 && p.chunkPosY <= 40 && Inferno.unlocked(w));
        register.accept(
            Crimlin.class,
            (w, p) -> Inferno.unlocked(w) && Inferno.crimson(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ));
        register.accept(
            Voidrake.class,
            (w, p) -> Inferno.unlocked(w) && OuterEnd.outer(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, true));
        register.accept(Roe.class, (w, p) -> OuterEnd.outer(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ, false));
    }

    private static boolean sky(World world, ChunkPosition pos) {
        return world.canBlockSeeTheSky(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
    }

    static boolean cave(World world, int x, int y, int z, boolean allowAlexCaves) {
        if (!BIOMIC && allowAlexCaves) return true;
        String key = biome(world, x, y, z);
        return !deepDark(key) && (allowAlexCaves || !key.startsWith("alexscaves:"));
    }

    static boolean deepDark(String key) {
        return key.endsWith(":deep_dark") || key.endsWith("/deep_dark");
    }

    static boolean biomic(World world) {
        return "biomic".equals(
            world.getWorldInfo()
                .getTerrainType()
                .getWorldTypeName());
    }

    static int modernHeight(World world, int y) {
        if (!biomic(world)) return y;
        if (world.getHeight() == 512) return y - 128;
        // Only used at depths below sea level, where Biomic compresses 127 blocks into 63.
        return (int) Math.round(y * 127.0 / 63.0) - 64;
    }

    static String biome(World world, int x, int y, int z) {
        if (BIOMIC) return key(world, x, y, z);
        String name = world.getBiomeGenForCoords(x, z).biomeName;
        return "Forlorn Hollows".equalsIgnoreCase(name) ? "alexscaves:forlorn_hollows" : "";
    }

    @Optional.Method(modid = "biomic")
    private static String key(World world, int x, int y, int z) {
        return String.valueOf(BiomicBiomeApi.getBiomeKey(world, x, y, z));
    }

    @SubscribeEvent
    public void food(PlayerUseItemEvent.Finish event) {
        var player = event.entityPlayer;
        if (!Config.wretches || player.worldObj.isRemote || !(event.item.getItem() instanceof ItemFood)) return;
        Wretch closest = null;
        for (Object obj : player.worldObj
            .getEntitiesWithinAABB(Wretch.class, player.boundingBox.expand(39.5, 39.5, 39.5))) {
            Wretch mob = (Wretch) obj;
            if (closest == null || mob.getDistanceSqToEntity(player) < closest.getDistanceSqToEntity(player))
                closest = mob;
        }
        if (closest != null) closest.detect(400);
    }
}
