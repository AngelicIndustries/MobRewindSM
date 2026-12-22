package industries.angelic.mobrewindsm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.common.flore.FloreHead;
import industries.angelic.mobrewindsm.common.flore.FloreHost;
import industries.angelic.mobrewindsm.common.flore.Zombiflore;

public final class FloreParticles {

    private static final IIcon[] LEAF = new IIcon[4], SPIT = new IIcon[8], STEM = new IIcon[1];

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        register(event.map, LEAF, "leaf");
        register(event.map, SPIT, "spit_trail");
        register(event.map, STEM, "stem");
    }

    private static void register(TextureMap map, IIcon[] frames, String name) {
        for (int i = 0; i < frames.length; i++) frames[i] = map
            .registerIcon("mobrewindsm:flore_" + name + "_particle" + (frames.length == 1 ? "" : "_" + (i + 1)));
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
        if (frames[0] == null || mc.renderViewEntity == null || mc.renderViewEntity.getDistanceSq(x, y, z) > 1024)
            return;
        mc.effectRenderer.addEffect(new Particle(e, frames, x, y, z, speed));
    }

    private static final class Particle extends EntityFX {

        private final boolean lit;

        Particle(Entity e, IIcon[] frames, double x, double y, double z, double speed) {
            super(e.worldObj, x, y, z);
            lit = frames == SPIT;
            particleScale *= frames == LEAF ? .8F : 1;
            particleGravity = lit ? -.02F : frames == LEAF ? .2F : 0;
            particleMaxAge = lit ? 14 : frames == LEAF ? 30 + rand.nextInt(20) : 1;
            noClip = frames != LEAF;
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
            if (lit) setParticleIcon(SPIT[Math.min(7, particleAge / 2)]);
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
