package industries.angelic.mobbackportone.bridge.mc.world.level;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import industries.angelic.mobbackportone.bridge.annotation.BridgeFor;
import industries.angelic.mobbackportone.bridge.mc.core.BlockPos;
import industries.angelic.mobbackportone.bridge.mc.core.Holder;
import industries.angelic.mobbackportone.bridge.mc.core.particles.ParticleOptions;
import industries.angelic.mobbackportone.bridge.mc.sounds.SoundEvent;
import industries.angelic.mobbackportone.bridge.mc.sounds.SoundSource;
import industries.angelic.mobbackportone.bridge.runtime.Biomes;

@BridgeFor(value = "net/minecraft/world/level/Level", target = "net/minecraft/world/World")
public final class LevelBridge {

    private LevelBridge() {}

    /** getGameTime() */
    public static long m_46467_(World world) {
        return world.getTotalWorldTime();
    }

    /** isClientSide() */
    public static boolean m_5776_(World world) {
        return world.isRemote;
    }

    /** isDay() */
    public static boolean m_46461_(World world) {
        return world.isDaytime();
    }

    /** getBiome(BlockPos) */
    public static Holder<BiomeGenBase> m_204166_(World world, BlockPos pos) {
        return Biomes.holder(world.getBiomeGenForCoords(pos.m_123341_(), pos.m_123343_()));
    }

    /** getEntitiesOfClass(Class, AABB, Predicate) */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static List m_6443_(World world, Class type, AxisAlignedBB box, Predicate filter) {
        List<Object> found = new ArrayList<>();
        for (Object entity : world.getEntitiesWithinAABB(type, box)) {
            if (filter == null || filter.test(entity)) found.add(entity);
        }
        return found;
    }

    /** getEntitiesOfClass(Class, AABB) */
    @SuppressWarnings("rawtypes")
    public static List m_45976_(World world, Class type, AxisAlignedBB box) {
        return m_6443_(world, type, box, null);
    }

    /** playSound(Player, BlockPos, SoundEvent, SoundSource, float, float) */
    public static void m_5594_(World world, EntityPlayer except, BlockPos pos, SoundEvent sound, SoundSource source,
        float volume, float pitch) {
        m_6263_(
            world,
            except,
            pos.m_123341_() + 0.5,
            pos.m_123342_() + 0.5,
            pos.m_123343_() + 0.5,
            sound,
            source,
            volume,
            pitch);
    }

    /** playSound(Player, double, double, double, SoundEvent, SoundSource, float, float) */
    public static void m_6263_(World world, EntityPlayer except, double x, double y, double z, SoundEvent sound,
        SoundSource source, float volume, float pitch) {
        if (sound == null || sound.vanillaName == null) return;
        if (except == null) world.playSoundEffect(x, y, z, sound.vanillaName, volume, pitch);
        else world.playSoundToNearExcept(except, sound.vanillaName, volume, pitch);
    }

    /** playLocalSound(double, double, double, SoundEvent, SoundSource, float, float, boolean) */
    public static void m_7785_(World world, double x, double y, double z, SoundEvent sound, SoundSource source,
        float volume, float pitch, boolean distanceDelay) {
        if (sound != null && sound.vanillaName != null) {
            world.playSound(x, y, z, sound.vanillaName, volume, pitch, distanceDelay);
        }
    }

    /** addParticle(ParticleOptions, double, double, double, double, double, double) */
    public static void m_7106_(World world, ParticleOptions particle, double x, double y, double z, double dx,
        double dy, double dz) {
        if (particle.vanillaName() != null) world.spawnParticle(particle.vanillaName(), x, y, z, dx, dy, dz);
    }

    /** addFreshEntity(Entity) */
    public static boolean m_7967_(World world, Entity entity) {
        return world.spawnEntityInWorld(entity);
    }
}
