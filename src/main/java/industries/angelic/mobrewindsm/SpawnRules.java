package industries.angelic.mobrewindsm;

import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.mobrewindsm.common.Slither;
import industries.angelic.mobrewindsm.common.SlitherMatriarch;
import industries.angelic.mobrewindsm.common.dragger.Dragger;
import industries.angelic.mobrewindsm.common.flore.Carniflore;
import industries.angelic.mobrewindsm.common.flore.Zombiflore;
import industries.angelic.mobrewindsm.common.grave.Breacher;
import industries.angelic.mobrewindsm.common.snap.Snap;
import industries.angelic.mobrewindsm.common.trawler.Trawler;
import industries.angelic.mobrewindsm.common.wild.Blare;
import industries.angelic.mobrewindsm.common.wild.Bowlder;
import industries.angelic.mobrewindsm.common.wild.Burrower;
import industries.angelic.mobrewindsm.common.wild.Crimlin;
import industries.angelic.mobrewindsm.common.wild.Dangle;
import industries.angelic.mobrewindsm.common.wild.Gadlisk;
import industries.angelic.mobrewindsm.common.wild.Glowin;
import industries.angelic.mobrewindsm.common.wild.Hellamander;
import industries.angelic.mobrewindsm.common.wild.IceMob;
import industries.angelic.mobrewindsm.common.wild.Krill;
import industries.angelic.mobrewindsm.common.wild.Quake;
import industries.angelic.mobrewindsm.common.wild.Roe;
import industries.angelic.mobrewindsm.common.wild.Serene;
import industries.angelic.mobrewindsm.common.wild.Viruleon;
import industries.angelic.mobrewindsm.common.wild.Voidrake;
import industries.angelic.mobrewindsm.common.wild.Wretch;
import industries.angelic.mobrewindsm.common.wild.Wrought;

/** Bind Behavioral's optional spawn API once. Older snapshots keep the original spawn rules. */
public final class SpawnRules {

    private static Function<Class<?>, Predicate<EntityLiving>> overrides = type -> null;

    private SpawnRules() {}

    @SuppressWarnings("unchecked")
    public static void load() {
        try {
            Class<?> api = Class.forName("industries.angelic.behavioral.entity.NaturalSpawns");
            overrides = (Function<Class<?>, Predicate<EntityLiving>>) api
                .getMethod("configure", String.class, Class[].class, Class[].class, Class[].class)
                .invoke(
                    null,
                    "mobrewindsm",
                    new Class<?>[] { Quake.class, Viruleon.class, Blare.class, Serene.class, Bowlder.class,
                        Breacher.class, IceMob.Frost.class, IceMob.Freeze.class, Burrower.Eater.class,
                        Burrower.Gorger.class, Wrought.class, Wretch.class, Dragger.class, Slither.class,
                        SlitherMatriarch.class, Snap.class, Trawler.class, Gadlisk.class, Hellamander.class,
                        Crimlin.class, Dangle.class, Glowin.class, Voidrake.class, Roe.class, Carniflore.class,
                        Zombiflore.class },
                    new Class<?>[] { Krill.class },
                    new Class<?>[] {});
        } catch (ClassNotFoundException older) {
            // Behavioral releases predating spawn profiles.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot configure mobrewindsm natural spawning", e);
        }
    }

    public static boolean builtin(Class<?> type) {
        return overrides.apply(type) == null;
    }

    public static boolean accepts(EntityLiving mob) {
        return overrides.apply(mob.getClass())
            .test(mob);
    }

    public static void addSpawn(Class<? extends EntityLiving> type, int weight, int min, int max, EnumCreatureType kind,
        BiomeGenBase... biomes) {
        if (builtin(type)) EntityRegistry.addSpawn(type, weight, min, max, kind, biomes);
    }
}
