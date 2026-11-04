package industries.angelic.mobbackportone.bridge.mc.world.entity;

import java.util.function.BiFunction;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** An entity type as declared by converted code; registered with 1.7.10 by the runtime. */
@Mirrors("net/minecraft/world/entity/EntityType")
public class EntityType<T extends Entity> {

    public final String name;
    public final EntityFactory<T> factory;
    public final MobCategory category;
    public final float width;
    public final float height;
    public final boolean fireImmune;
    public final int trackingRangeChunks;
    public final int updateInterval;
    public final boolean velocityUpdates;

    EntityType(String name, Builder<T> builder) {
        this.name = name;
        this.factory = builder.factory;
        this.category = builder.category;
        this.width = builder.width;
        this.height = builder.height;
        this.fireImmune = builder.fireImmune;
        this.trackingRangeChunks = builder.trackingRange;
        this.updateInterval = builder.updateInterval;
        this.velocityUpdates = builder.velocityUpdates;
    }

    /** create(Level) */
    public T m_20615_(World world) {
        return factory.m_20721_(this, world);
    }

    @Override
    public String toString() {
        return "EntityType[" + name + "]";
    }

    @Mirrors("net/minecraft/world/entity/EntityType$EntityFactory")
    public interface EntityFactory<T extends Entity> {

        /** create(EntityType, Level) */
        T m_20721_(EntityType<T> type, World world);
    }

    @Mirrors("net/minecraft/world/entity/EntityType$Builder")
    public static class Builder<T extends Entity> {

        final EntityFactory<T> factory;
        final MobCategory category;
        float width = 0.6F;
        float height = 1.8F;
        boolean fireImmune;
        int trackingRange = 5;
        int updateInterval = 3;
        boolean velocityUpdates = true;

        private Builder(EntityFactory<T> factory, MobCategory category) {
            this.factory = factory;
            this.category = category;
        }

        /** of(EntityFactory, MobCategory) */
        public static <T extends Entity> Builder<T> m_20704_(EntityFactory<T> factory, MobCategory category) {
            return new Builder<>(factory, category);
        }

        /** sized(float, float) */
        public Builder<T> m_20699_(float width, float height) {
            this.width = width;
            this.height = height;
            return this;
        }

        /** fireImmune() */
        public Builder<T> m_20719_() {
            this.fireImmune = true;
            return this;
        }

        public Builder<T> setShouldReceiveVelocityUpdates(boolean value) {
            this.velocityUpdates = value;
            return this;
        }

        public Builder<T> setTrackingRange(int chunks) {
            this.trackingRange = chunks;
            return this;
        }

        public Builder<T> setUpdateInterval(int ticks) {
            this.updateInterval = ticks;
            return this;
        }

        /** Forge's network spawn factory; 1.7.10 spawns through the (World) constructor instead. */
        public Builder<T> setCustomClientFactory(BiFunction<?, World, T> factory) {
            return this;
        }

        /** build(String) */
        public EntityType<T> m_20712_(String name) {
            return new EntityType<>(name, this);
        }
    }
}
