package industries.angelic.mobrewindsm;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.behavioral.entity.PotionSlots;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.common.LeechingTouch;
import industries.angelic.mobrewindsm.common.Slither;
import industries.angelic.mobrewindsm.common.SlitherBrain;
import industries.angelic.mobrewindsm.common.SlitherItems;
import industries.angelic.mobrewindsm.common.SlitherMatriarch;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(Config.class);
        } catch (ConfigException e) {
            throw new IllegalStateException("Cannot load Mob Rewind: SM configuration", e);
        }
        PotionSlots.ensureCapacity(128);
        new PotionSlots("config/mobrewindsm/mobrewindsm.cfg")
            .add("general.leechingTouchPotionId", Config.leechingTouchPotionId, 1, 127)
            .check();
        MinecraftForge.EVENT_BUS.register(new LeechingTouch(Config.leechingTouchPotionId));
        SlitherItems.register();

        EntityRegistry.registerModEntity(Slither.class, "slither", 0, MobRewindSM.instance, 64, 3, true);
        EntityRegistry
            .registerModEntity(SlitherMatriarch.class, "slither_matriarch", 1, MobRewindSM.instance, 64, 3, true);
        Replacements.own("mobrewindsm.slither", Slither.class, SlitherBrain.create(false));
        Replacements.own("mobrewindsm.slither_matriarch", SlitherMatriarch.class, SlitherBrain.create(true));
        if (!Config.slithers) return;
        MinecraftForge.EVENT_BUS.register(this);
        // Both modern swamp variants mapped to these two biomes in the original project.
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null || (biome.biomeID != 6 && biome.biomeID != 134)) continue;
            EntityRegistry.addSpawn(Slither.class, 120, 1, 3, EnumCreatureType.monster, biome);
            EntityRegistry.addSpawn(SlitherMatriarch.class, 80, 1, 1, EnumCreatureType.monster, biome);
        }
        MobRewindSM.debug("Registered Slither family");
    }

    // Only natural spawns form groups. Eggs, summons and the brood itself bypass this event.
    @SubscribeEvent
    public void onNaturalSpawn(LivingSpawnEvent.SpecialSpawn event) {
        if (event.entityLiving.getClass() == Slither.class) {
            ((Slither) event.entityLiving).formGroup();
        }
    }
}
