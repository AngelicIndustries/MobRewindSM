package industries.angelic.mobrewindsm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class DraggerWeb {

    private static final IIcon[] FRAMES = new IIcon[8];

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        for (int i = 0; i < 8; i++) FRAMES[i] = event.map.registerIcon("mobrewindsm:dragger_web_particle_" + (i + 1));
    }

    public static void link(Entity spider, Entity target) {
        Minecraft mc = Minecraft.getMinecraft();
        if (FRAMES[0] == null || mc.renderViewEntity == null
            || mc.renderViewEntity.getDistanceSqToEntity(spider) > 1024) return;
        for (int i = 0; i <= 20; i++) {
            double t = i * .05;
            mc.effectRenderer.addEffect(
                new Strand(
                    spider,
                    spider.posX + (target.posX - spider.posX) * t,
                    spider.posY + 1.1 + (target.posY - spider.posY + target.height * .1) * t,
                    spider.posZ + (target.posZ - spider.posZ) * t));
        }
    }

    private static final class Strand extends EntityFX {

        Strand(Entity source, double x, double y, double z) {
            super(source.worldObj, x, y, z);
            particleScale *= .55F;
            particleMaxAge = 8;
            noClip = true;
            setParticleIcon(FRAMES[0]);
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
            setParticleIcon(FRAMES[Math.min(7, particleAge)]);
        }

        @Override
        public int getFXLayer() {
            return 1;
        }
    }
}
