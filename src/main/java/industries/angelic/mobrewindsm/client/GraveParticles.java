package industries.angelic.mobrewindsm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class GraveParticles {

    private static final IIcon[] BEAM = new IIcon[1], PULSE = new IIcon[6], TRAIL = new IIcon[6], CHARGE = new IIcon[6];

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        BEAM[0] = event.map.registerIcon("mobrewindsm:grave_beam_particle");
        load(event.map, CHARGE, "grave_construct_charging");
        load(event.map, PULSE, "grave_skull_pulse");
        load(event.map, TRAIL, "grave_skull_trail");
    }

    private static void load(TextureMap map, IIcon[] icons, String name) {
        for (int i = 0; i < icons.length; i++) icons[i] = map.registerIcon("mobrewindsm:" + name + "_" + (i + 1));
    }

    public static void link(Entity source, Entity boss) {
        for (int i = 0; i <= 20; i++) {
            double t = i * .05;
            spawn(
                source,
                BEAM,
                source.posX + (boss.posX - source.posX) * t,
                source.posY + 1 + (boss.posY + boss.height * .5 - source.posY - 1) * t,
                source.posZ + (boss.posZ - source.posZ) * t);
        }
    }

    public static void trail(Entity e) {
        spawn(e, TRAIL, e.posX, e.posY + .25, e.posZ);
    }

    public static void charge(Entity e) {
        spawn(e, CHARGE, e.posX, e.posY + e.height * .7, e.posZ);
    }

    public static void pulse(Entity e, int count) {
        for (int i = 0; i < count; i++) spawn(
            e,
            PULSE,
            e.posX + e.worldObj.rand.nextGaussian(),
            e.posY + e.height * .5 + e.worldObj.rand.nextGaussian(),
            e.posZ + e.worldObj.rand.nextGaussian());
    }

    private static void spawn(Entity e, IIcon[] icons, double x, double y, double z) {
        Minecraft mc = Minecraft.getMinecraft();
        if (icons[0] == null || mc.renderViewEntity == null || mc.renderViewEntity.getDistanceSq(x, y, z) > 4096)
            return;
        mc.effectRenderer.addEffect(new Light(e, icons, x, y, z));
    }

    private static final class Light extends EntityFX {

        private final IIcon[] frames;

        Light(Entity e, IIcon[] icons, double x, double y, double z) {
            super(e.worldObj, x, y, z);
            frames = icons;
            particleScale *= icons == PULSE ? 8 : icons == CHARGE ? 6 : 2;
            particleMaxAge = icons == BEAM ? 1 : 11;
            noClip = true;
            setParticleIcon(icons[0]);
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
            setParticleIcon(frames[Math.min(frames.length - 1, particleAge / 2)]);
        }

        @Override
        public int getBrightnessForRender(float partial) {
            return 0xf000f0;
        }

        @Override
        public int getFXLayer() {
            return 1;
        }
    }
}
