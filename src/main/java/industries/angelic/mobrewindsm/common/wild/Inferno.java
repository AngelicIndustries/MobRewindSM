package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public final class Inferno {

    public static final Item SHRED = new Item().setUnlocalizedName("mobrewindsm.serrated_shred")
        .setTextureName("mobrewindsm:serrated_shred");

    public static final Item SKIN = new Item().setUnlocalizedName("mobrewindsm.magmadermis")
        .setTextureName("mobrewindsm:magmadermis");

    private Inferno() {}

    @SubscribeEvent
    public void heat(LivingHurtEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (!(victim.worldObj instanceof WorldServer server)
            || event.source != DamageSource.inFire && event.source != DamageSource.onFire) return;
        PotionEffect effect = victim.getActivePotionEffect(Potion.potionTypes[Config.fireHexPotionId]);
        if (effect == null) return;
        event.ammount += effect.getAmplifier() + 1;
        victim.playSound(ModernSound.BLAZE_SHOOT.id, .75F, .5F);
        server.func_147487_a(
            "flame",
            victim.posX,
            victim.posY + victim.height * .8,
            victim.posZ,
            5 + server.rand.nextInt(6),
            .2,
            .2,
            .2,
            .02);
    }

    @SubscribeEvent
    public void hex(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (victim.worldObj instanceof WorldServer world && victim.isPotionActive(Config.fireHexPotionId)
            && world.rand.nextFloat() < .3F)
            world.func_147487_a(
                "lava",
                victim.posX,
                victim.posY + victim.height * .5,
                victim.posZ,
                1 + world.rand.nextInt(2),
                .1,
                .1,
                .1,
                .05);
    }

    public static void register() {
        EntityRegistry.registerModEntity(Hellamander.class, "hellamander", 47, MobRewindSM.instance, 96, 3, true);
        EntityRegistry
            .registerModEntity(FireBreath.class, "hellamander_fire_breath", 48, MobRewindSM.instance, 96, 1, true);
        Replacements.own("mobrewindsm.hellamander", Hellamander.class, Hellamander.BRAIN);
        WildMobs.egg(
            "hellamander",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "hellamander",
                -626934,
                -13882829,
                Hellamander::new,
                () -> Config.spawnEggs && Config.hellamanders));
        GameRegistry.registerItem(SKIN, "magmadermis");
        if (Config.hellamanders) SKIN.setCreativeTab(CreativeTabs.tabMaterials);
        new ShellEffects.Effect(Config.fireHexPotionId, "fire_hex", 0xc97522, true);
        MinecraftForge.EVENT_BUS.register(new Inferno());
        EntityRegistry.registerModEntity(Crimlin.class, "crimlin", 46, MobRewindSM.instance, 96, 3, true);
        Replacements.own("mobrewindsm.crimlin", Crimlin.class, Crimlin.BRAIN);
        WildMobs.egg(
            "crimlin",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "crimlin",
                -10287353,
                -3406844,
                Crimlin::new,
                () -> Config.spawnEggs && Config.crimlins));
        GameRegistry.registerItem(SHRED, "serrated_shred");
        if (Config.crimlins) SHRED.setCreativeTab(CreativeTabs.tabMaterials);
    }

    static boolean unlocked(World world) {
        if (TrawlerWorld.unlocked(world)) return true;
        World surface = DimensionManager.getWorld(0);
        return surface != null && surface != world && TrawlerWorld.unlocked(surface);
    }

    private static boolean forest(BiomeGenBase biome) {
        return biome != null && biome.biomeName != null
            && ("Crimson Forest".equalsIgnoreCase(biome.biomeName) || biome.biomeName.startsWith("Crimson Forest ("));
    }

    static boolean crimson(World world, int x, int y, int z) {
        if (Config.vanillaHabitats && world.provider.dimensionId == -1
            && world.getBiomeGenForCoords(x, z) == BiomeGenBase.hell
            && world.getBlock(x, y - 1, z) == Blocks.netherrack) return true;
        String key = WildMobs.biome(world, x, y, z);
        if (!forest(world.getBiomeGenForCoords(x, z)) && !key.endsWith(":crimson_forest")
            && !key.endsWith("/crimson_forest")) return false;
        Block floor = world.getBlock(x, y - 1, z);
        String name = String.valueOf(Block.blockRegistry.getNameForObject(floor));
        return name.endsWith(":crimson_nylium")
            || (name.equals("etfuturum:nylium") && world.getBlockMetadata(x, y - 1, z) == 0);
    }

    public static void spawns(BiomeGenBase biome) {
        if (Config.hellamanders && (biome == BiomeGenBase.hell || "Nether Wastes".equalsIgnoreCase(biome.biomeName)
            || "Corrupted Wastes".equals(biome.biomeName)
            || "Flaming Hellscapes".equals(biome.biomeName)
            || "Torrid Crags".equals(biome.biomeName)))
            SpawnRules.addSpawn(Hellamander.class, 16, 1, 2, EnumCreatureType.monster, biome);
        if (Config.crimlins && (forest(biome) || Config.vanillaHabitats && biome == BiomeGenBase.hell))
            SpawnRules.addSpawn(Crimlin.class, 10, 1, 2, EnumCreatureType.monster, biome);
    }
}
