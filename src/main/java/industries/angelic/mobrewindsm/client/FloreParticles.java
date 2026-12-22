package industries.angelic.mobrewindsm.client;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.TextureStitchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.common.endorah.EnderProjectile;
import industries.angelic.mobrewindsm.common.flore.FloreHead;
import industries.angelic.mobrewindsm.common.flore.FloreHost;
import industries.angelic.mobrewindsm.common.flore.Zombiflore;
import industries.angelic.mobrewindsm.common.living.Impact;

public final class FloreParticles {

    private static final IIcon[] SMALL_FIRE = new IIcon[16], BULLET_SPARK = new IIcon[9], MID_SPARK = new IIcon[9],
        BULLET_STAR = new IIcon[1], PULSE = new IIcon[8], MID_PULSE = new IIcon[8];
    private static final IIcon[] FLAME = new IIcon[16], EMBER = new IIcon[16], BLAST = new IIcon[8],
        ENDER = new IIcon[16];
    private static final IIcon[] ICE = new IIcon[8], ACID = new IIcon[8], LEAF = new IIcon[4], SPIT = new IIcon[8],
        STEM = new IIcon[1], CLOUD = new IIcon[6], FLIES = new IIcon[8], SERENE = new IIcon[8],
        SHOCKWAVE = new IIcon[8], SHRED = new IIcon[8], SEAR = new IIcon[16], TELEPORT = new IIcon[6],
        SPARK = new IIcon[9], MACE = new IIcon[10], SONIC = new IIcon[16], SOUL = new IIcon[11], DECAY = new IIcon[1],
        FLASH = new IIcon[8];

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        if (DeferredContent.AFFLICTIONS) frames(event.map, FLASH, "annihilation_flash");
        if (DeferredContent.DECAYERITE) DECAY[0] = event.map.registerIcon("mobrewindsm:decay_particle");
        ModernFrame.register(event.map, SONIC, "sonic_boom");
        ModernFrame.register(event.map, SOUL, "sculk_soul");
        frames(event.map, MACE, "morgenstern_shockwave");
        frames(event.map, FLAME, "voidfire_flame");
        frames(event.map, EMBER, "voidfire_flame_small");
        frames(event.map, BLAST, "void_blast_trail");
        frames(event.map, ENDER, "ender_flame");
        frames(event.map, SMALL_FIRE, "ender_flame_small");
        frames(event.map, BULLET_SPARK, "ender_spark_bullet");
        frames(event.map, MID_SPARK, "ender_spark_medium");
        frames(event.map, PULSE, "endorah_pulse_big");
        frames(event.map, MID_PULSE, "endorah_pulse_medium");
        BULLET_STAR[0] = event.map.registerIcon("mobrewindsm:ender_star_bullet");
        for (int i = 0; i < CLOUD.length; i++) CLOUD[i] = event.map.registerIcon("mobrewindsm:toxic_cloud_" + (i + 1));
        for (int i = 0; i < FLIES.length; i++) FLIES[i] = event.map.registerIcon("mobrewindsm:toxic_flies_" + (i + 1));
        for (int i = 0; i < SERENE.length; i++)
            SERENE[i] = event.map.registerIcon("mobrewindsm:serene_action_particle_" + (i + 1));
        for (int i = 0; i < SHOCKWAVE.length; i++)
            SHOCKWAVE[i] = event.map.registerIcon("mobrewindsm:blare_shockwave_particle_" + (i + 1));
        for (int i = 0; i < SHRED.length; i++) SHRED[i] = event.map.registerIcon("mobrewindsm:shred_slash_" + (i + 1));
        for (int i = 0; i < SEAR.length; i++) SEAR[i] = event.map.registerIcon("mobrewindsm:searing_flame_" + (i + 1));
        for (int i = 0; i < TELEPORT.length; i++)
            TELEPORT[i] = event.map.registerIcon("mobrewindsm:roe_teleport_" + (i + 1));
        for (int i = 0; i < SPARK.length; i++) SPARK[i] = event.map.registerIcon("mobrewindsm:ender_spark_" + (i + 1));
        register(event.map, LEAF, "leaf");
        register(event.map, SPIT, "spit_trail");
        register(event.map, STEM, "stem");
        for (int i = 0; i < ICE.length; i++)
            ICE[i] = event.map.registerIcon("mobrewindsm:freezing_projectile_trail_" + (i + 1));
        for (int i = 0; i < ACID.length; i++) ACID[i] = event.map.registerIcon("mobrewindsm:acid_trail_" + (i + 1));
    }

    private static void frames(TextureMap map, IIcon[] frames, String name) {
        for (int i = 0; i < frames.length; i++) frames[i] = map.registerIcon("mobrewindsm:" + name + "_" + (i + 1));
    }

    public static void affliction(Entity entity, int effect) {
        if (effect == Impact.FLASH) scatter(entity, FLASH, 1.2 - entity.yOffset, 20, .3, .3, .02);
        else if (effect == Impact.ANNIHILATE)
            scatter(entity, ENDER, .85 * entity.height - entity.yOffset, 16, .2, .2, .05);
        else scatter(entity, SPARK, 1.4 - entity.yOffset, 8, .2, .6, .02);
    }

    public static void decay(Entity e) {
        scatter(e, DECAY, .8 * e.height - e.yOffset, 3 + e.worldObj.rand.nextInt(3), e.width * .5, .2, 0);
    }

    public static void sonic(Entity e) {
        net.minecraft.util.Vec3 look = e.getLookVec();
        if (look == null) return;
        for (int i = 1; i <= 6; i++) add(
            e,
            SONIC,
            e.posX + i * look.xCoord,
            e.boundingBox.minY + 1.65 + i * look.yCoord,
            e.posZ + i * look.zCoord,
            0);
    }

    public static void soul(Entity e, int slot) {
        double y = switch (slot) {
            case 1 -> .1;
            case 2 -> .6;
            case 3 -> 1.5;
            case 4 -> 2;
            default -> 1;
        };
        scatter(e, SOUL, y - e.yOffset, 4, .2, .15, .04);
    }

    public static void mace(Entity e) {
        add(e, MACE, e.posX, e.posY + 1.08, e.posZ, 0);
    }

    public static void drake(Entity e, boolean lunge, double h) {
        scatter(e, SPARK, h, 1 + e.worldObj.rand.nextInt(3), .6, lunge ? 1.6 : .6, .03);
    }

    public static void burn(Entity e) {
        scatter(e, EMBER, 0, 1 + e.worldObj.rand.nextInt(3), e.width * .4, e.height * .4, .03);
    }

    public static void pulse(Entity source) {
        add(source, PULSE, source.posX, source.posY + 3, source.posZ, 0);
        scatter(source, SPARK, 3, 50, 20, 10, .08);
    }

    public static void endorah(EnderProjectile e, boolean impact) {
        boolean bullet = e instanceof EnderProjectile.Bullet, big = e instanceof EnderProjectile.Big;
        if (impact) {
            int count = bullet ? 1 + e.worldObj.rand.nextInt(2)
                : big ? 8 + e.worldObj.rand.nextInt(6) : 5 + e.worldObj.rand.nextInt(5);
            scatter(
                e,
                bullet ? SMALL_FIRE : ENDER,
                0,
                count,
                bullet ? .2 : big ? 3.2 : 2.2,
                bullet ? .2 : 1.2,
                bullet ? .02 : big ? .08 : .05);
            burst(e, bullet ? 3 : big ? 30 : 20, bullet ? 4 : 11, bullet ? .3 : .7, false);
        } else if (e instanceof EnderProjectile.Flame) add(e, ENDER, e.posX, e.posY, e.posZ, .03);
        else {
            add(e, bullet ? BULLET_SPARK : big ? SPARK : MID_SPARK, e.posX, e.posY, e.posZ, 0);
            add(e, bullet ? BULLET_STAR : big ? ENDER : SMALL_FIRE, e.posX, e.posY, e.posZ, 0);
            if (big) add(e, MID_PULSE, e.posX, e.posY, e.posZ, 0);
        }
    }

    public static void voidTrail(Entity e, boolean blast) {
        add(e, blast ? BLAST : FLAME, e.posX, e.posY, e.posZ, blast ? .05 : 0);
        if (blast) add(e, BLAST, e.posX, e.posY, e.posZ, .01);
    }

    public static void arrow(Entity e, boolean hit) {
        if (!hit) {
            add(e, SPARK, e.posX, e.posY, e.posZ, 0);
            return;
        }
        burst(e, 8, 5, .1, true);
    }

    public static void detonate(Entity e, boolean block) {
        scatter(e, block ? ENDER : FLAME, 0, 5 + e.worldObj.rand.nextInt(5), block ? 3 : 1.2, block ? 3 : .1, .05);
        burst(e, 12, 9, block ? .7 : .5, false);
    }

    private static void burst(Entity e, int min, int extra, double spread, boolean up) {
        Random rand = e.worldObj.rand;
        for (int i = 0; i < min + rand.nextInt(extra); i++) {
            Particle spark = new Particle(e.worldObj, SPARK, e.posX, e.posY, e.posZ, 0);
            spark.motionX = (rand.nextDouble() * 2 - 1) * spread;
            spark.motionZ = (rand.nextDouble() * 2 - 1) * spread;
            spark.motionY = up ? .02 + rand.nextDouble() * .18 : (rand.nextDouble() * 2 - 1) * spread;
            Minecraft.getMinecraft().effectRenderer.addEffect(spark);
        }
    }

    private static void scatter(Entity e, IIcon[] frames, double height, int count, double width, double dy,
        double speed) {
        Random rand = e.worldObj.rand;
        for (int i = 0; i < count; i++) add(
            e,
            frames,
            e.posX + rand.nextGaussian() * width,
            e.posY + height + rand.nextGaussian() * dy,
            e.posZ + rand.nextGaussian() * width,
            speed);
    }

    public static void seethe(World world, double x, double y, double z) {
        Random rand = world.rand;
        int count = 1 + rand.nextInt(3);
        for (int i = 0; i < count; i++) Minecraft.getMinecraft().effectRenderer.addEffect(
            new Particle(
                world,
                EMBER,
                x + rand.nextGaussian() * .2,
                y + rand.nextGaussian() * .05,
                z + rand.nextGaussian() * .2,
                .02));
    }

    private static void register(TextureMap map, IIcon[] frames, String name) {
        for (int i = 0; i < frames.length; i++) frames[i] = map
            .registerIcon("mobrewindsm:flore_" + name + "_particle" + (frames.length == 1 ? "" : "_" + (i + 1)));
    }

    public static void roe(Entity e, boolean teleport) {
        java.util.Random rand = e.worldObj.rand;
        if (teleport) add(e, TELEPORT, e.posX, e.posY + .3, e.posZ, 0);
        else add(
            e,
            SPARK,
            e.posX + rand.nextGaussian() * .2,
            e.posY + rand.nextGaussian() * .2,
            e.posZ + rand.nextGaussian() * .2,
            .02);
    }

    public static void sear(Entity e, double height) {
        java.util.Random rand = e.worldObj.rand;
        double r = height > 0 ? .2 : .05;
        int count = height > 0 ? 1 + rand.nextInt(2) : 1;
        for (int i = 0; i < count; i++) add(
            e,
            SEAR,
            e.posX + r * rand.nextGaussian(),
            e.posY + height + r * rand.nextGaussian(),
            e.posZ + r * rand.nextGaussian(),
            height > 0 ? .03 : 0);
    }

    public static void behemoth(Entity e) {
        net.minecraft.util.Vec3 dir = e.getLookVec();
        for (double d = .5; d <= 1.5; d++) {
            double x = e.posX + d * dir.xCoord, y = e.boundingBox.minY + 1 + d * dir.yCoord,
                z = e.posZ + d * dir.zCoord;
            add(e, SHRED, x, y, z, .02);
            for (int i = 0; i < 2; i++) add(e, SEAR, x, y, z, .02);
        }
        scatter(e, SEAR, 0, 4, .2, .2, .02);
    }

    public static void shred(Entity e) {
        net.minecraft.util.Vec3 dir = e.getLookVec();
        for (int i = 0; i < 3; i++) {
            double distance = 1 + i * 1.2;
            add(
                e,
                SHRED,
                e.posX + dir.xCoord * distance,
                e.posY + 1 + dir.yCoord * distance,
                e.posZ + dir.zCoord * distance,
                .02);
        }
    }

    public static void shockwave(Entity e) {
        add(e, SHOCKWAVE, e.posX, e.posY + 1.75, e.posZ, .05);
    }

    public static void tranquil(Entity e, double y) {
        add(e, SERENE, e.posX, e.posY + y, e.posZ, 0);
    }

    public static void toxic(Entity e) {
        java.util.Random random = e.worldObj.rand;
        int count = 3 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            double spread = i < 2 ? .4 : .2;
            add(
                e,
                i < 2 ? CLOUD : FLIES,
                e.posX + random.nextGaussian() * spread,
                e.posY + random.nextGaussian() * spread,
                e.posZ + random.nextGaussian() * spread,
                .02);
        }
    }

    public static void freeze(Entity entity) {
        add(entity, ICE, entity.posX, entity.posY, entity.posZ, .05);
    }

    public static void acid(Entity entity) {
        add(entity, ACID, entity.posX, entity.posY, entity.posZ, .05);
    }

    public static void burst(Entity entity, int count, double y, double spread, double speed) {
        for (int i = 0; i < count; i++) add(
            entity,
            LEAF,
            entity.posX + entity.worldObj.rand.nextGaussian() * spread,
            entity.posY + y + entity.worldObj.rand.nextGaussian() * spread * 2,
            entity.posZ + entity.worldObj.rand.nextGaussian() * spread,
            speed);
    }

    public static void trail(Entity entity, int count, double spread) {
        for (int i = 0; i < count; i++) add(
            entity,
            SPIT,
            entity.posX + entity.worldObj.rand.nextGaussian() * spread,
            entity.posY + entity.worldObj.rand.nextGaussian() * spread,
            entity.posZ + entity.worldObj.rand.nextGaussian() * spread,
            count == 1 ? 0 : .01);
    }

    public static void stem(FloreHead head) {
        FloreHost parent = head.host();
        if (parent == null) return;
        double dy = parent.posY - head.posY + (parent instanceof Zombiflore ? 1.45 : .2);
        for (int i = 0; i <= 20; i++) {
            double t = i * .05;
            add(
                head,
                STEM,
                head.posX + (parent.posX - head.posX) * t,
                head.posY + .4 + dy * t,
                head.posZ + (parent.posZ - head.posZ) * t,
                0);
        }
        if (head.worldObj.rand.nextFloat() < .1F) burst(head, 1 + head.worldObj.rand.nextInt(2), 0, .1, .02);
    }

    private static void add(Entity e, IIcon[] frames, double x, double y, double z, double speed) {
        Minecraft mc = Minecraft.getMinecraft();
        if (frames[0] == null || frames[0].getIconWidth() <= 0
            || mc.renderViewEntity == null
            || mc.renderViewEntity.getDistanceSq(x, y, z) > 1024) return;
        mc.effectRenderer.addEffect(new Particle(e.worldObj, frames, x, y, z, speed));
    }

    private static final class Particle extends EntityFX {

        private final boolean lit;
        private final IIcon[] frames;

        Particle(World world, IIcon[] frames, double x, double y, double z, double speed) {
            super(world, x, y, z);
            this.frames = frames;
            boolean endorah = frames == SMALL_FIRE || frames == BULLET_SPARK
                || frames == MID_SPARK
                || frames == BULLET_STAR
                || frames == PULSE
                || frames == MID_PULSE;
            lit = frames == FLASH || frames == SONIC
                || frames == SOUL
                || frames == MACE
                || endorah
                || frames == FLAME
                || frames == EMBER
                || frames == BLAST
                || frames == ENDER
                || frames == SPARK
                || frames == TELEPORT
                || frames == SPIT
                || frames == SERENE
                || frames == SHRED
                || frames == SEAR;
            particleScale *= frames == LEAF ? .8F : 1;
            particleGravity = lit ? -.02F : frames == LEAF ? .2F : 0;
            particleMaxAge = lit ? 14 : frames == LEAF ? 30 + rand.nextInt(20) : 1;
            if (endorah) {
                particleGravity = 0;
                particleMaxAge = frames == BULLET_STAR ? Math.max(1, rand.nextInt(10) - 4)
                    : frames == BULLET_SPARK ? 7 : 15;
                particleScale *= frames == PULSE ? 40
                    : frames == MID_PULSE ? 6 : frames == SMALL_FIRE ? 4 : frames == MID_SPARK ? 8 : 5;
                motionX = motionY = motionZ = 0;
            }
            if (frames == FLASH) {
                particleGravity = 0;
                particleMaxAge = 7;
                particleScale *= 6;
            }
            if (frames == DECAY) {
                particleGravity = -.1F;
                particleScale *= 1.4F;
                particleMaxAge = 6 + rand.nextInt(20);
            }
            if (frames == SONIC) {
                particleMaxAge = 16;
                particleScale = 15;
                particleGravity = 0;
            }
            if (frames == SOUL) {
                particleMaxAge = 20 + rand.nextInt(5);
                particleScale *= 1.5F;
                particleGravity = -.1F;
            }
            if (frames == MACE) {
                particleGravity = 0;
                particleMaxAge = 9;
                particleScale *= 4;
            }
            if (frames == SERENE) {
                particleMaxAge = 16;
                particleScale *= 6;
                motionX = motionY = motionZ = 0;
            }
            if (frames == SHOCKWAVE || frames == SHRED) {
                particleGravity = 0;
                particleMaxAge = 7;
                particleScale *= frames == SHRED ? 6 : 12;
            }
            if (frames == FLAME || frames == EMBER || frames == BLAST || frames == ENDER) {
                particleGravity = frames == EMBER ? -.12F : 0;
                particleScale *= frames == EMBER ? 1.8F : frames == FLAME ? 2.8F : 5;
                particleMaxAge = frames == EMBER ? 47 : frames == FLAME ? 15 : frames == BLAST ? 7 : 31;
                motionX = motionY = motionZ = 0;
            }
            if (frames == TELEPORT || frames == SPARK) {
                particleGravity = 0;
                particleMaxAge = frames == TELEPORT ? 23 : 15;
                particleScale *= frames == TELEPORT ? 5 : 3;
                motionX = motionY = motionZ = 0;
            }
            if (frames == SEAR) {
                particleMaxAge = 15;
                particleScale *= 2.4F;
                particleGravity = 0;
                motionX = motionY = motionZ = 0;
            }
            if (frames == ICE) {
                particleMaxAge = 15;
                particleScale *= 3;
                particleGravity = 0;
            }
            if (frames == ACID) {
                particleMaxAge = 7;
                particleScale *= 3;
                particleGravity = .02F;
            }
            if (frames == CLOUD || frames == FLIES) {
                particleScale *= frames == CLOUD ? 5 : 2;
                particleMaxAge = frames == CLOUD ? 35 : 20 + rand.nextInt(32);
                particleGravity = frames == CLOUD ? -.2F : -.1F;
            }
            noClip = frames != LEAF && frames != CLOUD;
            if (speed != 0) {
                motionX = rand.nextGaussian() * speed;
                motionY = rand.nextGaussian() * speed;
                motionZ = rand.nextGaussian() * speed;
            }
            setParticleIcon(frames == LEAF ? frames[rand.nextInt(4)] : frames[0]);
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
            if (frames == LEAF || frames == STEM) return;
            int index = frames == FLASH ? particleAge / 2 + 1
                : frames == SONIC ? particleAge
                    : frames == SOUL ? particleAge * frames.length / particleMaxAge
                        : frames == MACE ? particleAge + 1
                            : frames == EMBER ? particleAge / 3
                                : frames == FLAME || frames == BLAST || frames == BULLET_SPARK || frames == SMALL_FIRE
                                    ? particleAge
                                    : frames == TELEPORT ? particleAge / 4
                                        : frames == ACID || frames == SEAR || frames == SHRED || frames == SHOCKWAVE
                                            ? particleAge
                                            : frames == ICE || lit ? particleAge / 2
                                                : particleAge * frames.length / particleMaxAge;
            setParticleIcon(frames[Math.min(frames.length - 1, index)]);
        }

        @Override
        public void renderParticle(Tessellator tess, float partial, float rightX, float upY, float rightZ, float upX,
            float upZ) {
            if (frames != FLASH || particleAge == 0) {
                super.renderParticle(tess, partial, rightX, upY, rightZ, upX, upZ);
                return;
            }
            // The flash gains .05 radians/tick each tick. Interpolate the two most recent roll angles.
            int ticks = particleAge - 1;
            double roll = ticks * (.1 + .025 * (ticks - 1)) + partial * (.1 + .05 * ticks);
            double cos = Math.cos(roll) * .1 * particleScale, sin = Math.sin(roll) * .1 * particleScale;
            double x = prevPosX + partial * (posX - prevPosX) - interpPosX;
            double y = prevPosY + partial * (posY - prevPosY) - interpPosY;
            double z = prevPosZ + partial * (posZ - prevPosZ) - interpPosZ;
            tess.setColorRGBA_F(particleRed, particleGreen, particleBlue, particleAlpha);
            for (int corner = 0; corner < 4; corner++) {
                int u = corner < 2 ? -1 : 1, v = corner == 0 || corner == 3 ? -1 : 1;
                double right = u * cos - v * sin, up = u * sin + v * cos;
                tess.addVertexWithUV(
                    x + rightX * right + upX * up,
                    y + upY * up,
                    z + rightZ * right + upZ * up,
                    u < 0 ? particleIcon.getMaxU() : particleIcon.getMinU(),
                    v < 0 ? particleIcon.getMaxV() : particleIcon.getMinV());
            }
        }

        @Override
        public int getBrightnessForRender(float partial) {
            return lit ? 0xf000f0 : super.getBrightnessForRender(partial);
        }

        @Override
        public int getFXLayer() {
            return 1;
        }
    }
}
