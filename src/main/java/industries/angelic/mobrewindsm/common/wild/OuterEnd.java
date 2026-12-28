package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.Achievements;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class OuterEnd {

    public static final Item RAW = new ItemFood(2, .2F, true).setUnlocalizedName("mobrewindsm.raw_roe")
        .setTextureName("mobrewindsm:raw_roe");
    public static final ItemFood COOKED = new ItemFood(8, .4F, true) {

        @Override
        public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
            // The inventory criterion looks for a single cooked roe in any stack, regardless of its source.
            if (!world.isRemote && Config.roes && stack.stackSize == 1 && holder instanceof EntityPlayer player)
                Achievements.award(player, Achievements.ROE);
        }
    };

    private OuterEnd() {}

    public static void register() {
        EntityRegistry.registerModEntity(Voidrake.class, "voidrake", 51, MobRewindSM.instance, 128, 3, true);
        EntityRegistry
            .registerModEntity(EnderShot.Blast.class, "ender_blast_small", 52, MobRewindSM.instance, 96, 1, true);
        EntityRegistry.registerModEntity(EnderShot.Breath.class, "void_fire", 53, MobRewindSM.instance, 96, 1, true);
        EntityRegistry.registerModEntity(VoidArrow.class, "void_arrow", 54, MobRewindSM.instance, 96, 1, true);
        Replacements.own("mobrewindsm.voidrake", Voidrake.class, Voidrake.BRAIN);
        WildMobs.egg(
            "voidrake",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "voidrake",
                -14278614,
                -12108238,
                Voidrake::new,
                () -> Config.spawnEggs && Config.voidrakes));
        Voidfire.register();
        EntityRegistry.registerModEntity(Roe.class, "roe", 49, MobRewindSM.instance, 96, 3, true);
        EntityRegistry.registerModEntity(Roe.Summon.class, "roe_summon", 50, MobRewindSM.instance, 96, 3, true);
        Replacements.own("mobrewindsm.roe", Roe.class, Roe.BRAIN);
        Replacements.own("mobrewindsm.roe_summon", Roe.Summon.class, Roe.BRAIN);
        WildMobs.egg(
            "roe",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "roe",
                -7308224,
                -23567,
                Roe::new,
                () -> Config.spawnEggs && Config.roes));
        COOKED.setUnlocalizedName("mobrewindsm.cooked_roe")
            .setTextureName("mobrewindsm:cooked_roe");
        GameRegistry.registerItem(RAW, "raw_roe");
        GameRegistry.registerItem(COOKED, "cooked_roe");
        new ShellEffects.Effect(Config.instabilityPotionId, "instability", 0xbd46cd, true);
        new ShellEffects.Effect(Config.televitalityPotionId, "televitality", 0xff91dd, false);
        if (Config.roes) {
            // Vanilla checks for a metadata transition before it even starts brewing.
            // Use the regeneration family as a carrier for length, potency and splash bits.
            RAW.setPotionEffect("&0&2&5-5-2");
            COOKED.setPotionEffect(Config.televitalityPotionId, 15, 0, 1);
            GameRegistry.addSmelting(RAW, new ItemStack(COOKED), 1);
            MinecraftForge.EVENT_BUS.register(new TeleportEffects());
        } else {
            RAW.setCreativeTab(null);
            COOKED.setCreativeTab(null);
        }
    }

    private static boolean islands(BiomeGenBase biome) {
        return "End Barrens".equalsIgnoreCase(biome.biomeName) || "Small End Islands".equalsIgnoreCase(biome.biomeName);
    }

    static boolean outer(World world, int x, int y, int z, boolean drake) {
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        String key = WildMobs.biome(world, x, y, z);
        return "End Barrens".equalsIgnoreCase(biome.biomeName) || key.endsWith(":end_barrens")
            || (drake ? "End Highlands".equalsIgnoreCase(biome.biomeName) || key.endsWith(":end_highlands")
                : islands(biome) || key.endsWith(":small_end_islands"))
            || biome == BiomeGenBase.sky && world.provider.dimensionId == 1
                && (long) x * x + (long) z * z > 1024L * 1024;
    }

    public static void spawns(BiomeGenBase biome) {
        if (Config.voidrakes && (biome == BiomeGenBase.sky || "End Highlands".equalsIgnoreCase(biome.biomeName)
            || "End Barrens".equalsIgnoreCase(biome.biomeName)))
            SpawnRules.addSpawn(Voidrake.class, 10, 1, 1, EnumCreatureType.monster, biome);
        if (Config.roes && (islands(biome) || biome == BiomeGenBase.sky))
            SpawnRules.addSpawn(Roe.class, 20, 1, 2, EnumCreatureType.monster, biome);
    }
}
