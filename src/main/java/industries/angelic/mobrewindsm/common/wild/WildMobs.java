package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.world.World;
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
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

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
