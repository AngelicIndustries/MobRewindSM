package industries.angelic.mobrewindsm.common;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.world.World;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.client.MobLights;

/**
 * Angelica adds its light methods to Entity at runtime. Each vanilla base needs concrete
 * overrides because inherited Entity methods take precedence over interface defaults.
 */
public final class LightEntities {

    private LightEntities() {}

    public abstract static class Monster extends EntityMob {

        protected Monster(World world) {
            super(world);
        }

        @SideOnly(Side.CLIENT)
        private volatile int lightRGB;

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public void angelica$dynamicLightTick() {
            lightRGB = MobLights.sample(this);
        }

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public int angelica$getLuminanceRGB() {
            return MobLights.filtered(this, lightRGB);
        }

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public int angelica$getLuminance() {
            return MobLights.level(angelica$getLuminanceRGB());
        }
    }

    public abstract static class Creature extends EntityCreature {

        protected Creature(World world) {
            super(world);
        }

        @SideOnly(Side.CLIENT)
        private volatile int lightRGB;

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public void angelica$dynamicLightTick() {
            lightRGB = MobLights.sample(this);
        }

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public int angelica$getLuminanceRGB() {
            return MobLights.filtered(this, lightRGB);
        }

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public int angelica$getLuminance() {
            return MobLights.level(angelica$getLuminanceRGB());
        }
    }

    public abstract static class Living extends EntityLiving {

        protected Living(World world) {
            super(world);
        }

        @SideOnly(Side.CLIENT)
        private volatile int lightRGB;

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public void angelica$dynamicLightTick() {
            lightRGB = MobLights.sample(this);
        }

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public int angelica$getLuminanceRGB() {
            return MobLights.filtered(this, lightRGB);
        }

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public int angelica$getLuminance() {
            return MobLights.level(angelica$getLuminanceRGB());
        }
    }

    public abstract static class Projectile extends EntityThrowable {

        protected Projectile(World world) {
            super(world);
        }

        protected Projectile(World world, EntityLivingBase shooter) {
            super(world, shooter);
        }

        @SideOnly(Side.CLIENT)
        private volatile int lightRGB;

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public void angelica$dynamicLightTick() {
            lightRGB = MobLights.sample(this);
        }

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public int angelica$getLuminanceRGB() {
            return MobLights.filtered(this, lightRGB);
        }

        @Optional.Method(modid = "angelica")
        @SideOnly(Side.CLIENT)
        public int angelica$getLuminance() {
            return MobLights.level(angelica$getLuminanceRGB());
        }
    }
}
