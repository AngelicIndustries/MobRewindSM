package industries.angelic.mobrewindsm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.opengl.GL11;

import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.GeoEntityRenderer;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.living.Dash;
import industries.angelic.mobrewindsm.common.living.HealingFlesh;
import industries.angelic.mobrewindsm.common.living.LivingArmor;
import industries.angelic.mobrewindsm.common.living.LivingSpike;
import industries.angelic.mobrewindsm.common.living.MawBite;

public final class LivingModels {

    private static final IIcon[] BLOOD = new IIcon[4];

    public static void register() {
        RuntimeModel<LivingArmor> armor = new RuntimeModel<LivingArmor>("semi_living_flesh_armor") {

            private final ResourceLocation texture = new ResourceLocation(
                "mobrewindsm:textures/items/semi_living_flesh_armor.png");

            @Override
            public ResourceLocation getTextureResource(LivingArmor item) {
                return texture;
            }
        };
        for (LivingArmor piece : new LivingArmor[] { LivingArmor.MAW, LivingArmor.BODY, LivingArmor.LEGS,
            LivingArmor.CLAWS }) GeoArmorRenderer.registerArmorRenderer(piece, new GeoArmorRenderer<>(armor));
        RenderingRegistry.registerEntityRenderingHandler(
            MawBite.class,
            new GeoEntityRenderer<MawBite>(new RuntimeModel<>("semi_living_helmet_bite"), .1F) {

                @Override
                protected boolean func_110813_b(net.minecraft.entity.EntityLivingBase entity) {
                    return false;
                }
            });
        RenderingRegistry.registerEntityRenderingHandler(HealingFlesh.class, new LayerRenderer("healing_flesh", .6F));
        RenderingRegistry.registerEntityRenderingHandler(LivingSpike.class, new SpikeRenderer());
        if (Config.semiLivingArmor) FMLCommonHandler.instance()
            .bus()
            .register(new Dash.Input());
        MinecraftForge.EVENT_BUS.register(new LivingModels());
    }

    private static final class SpikeRenderer extends Render {

        private static final ResourceLocation TEXTURE = new ResourceLocation(
            "mobrewindsm:textures/entities/semi_living_spike.png");
        private LayerData model;

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return TEXTURE;
        }

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float partial) {
            if (model == null) model = new LayerData(new ModelBase() {}, "Modelsemi_living_spike");
            GL11.glPushMatrix();
            try {
                bindEntityTexture(entity);
                GL11.glTranslated(x, y, z);
                GL11.glRotatef(
                    entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partial - 90,
                    0,
                    1,
                    0);
                GL11.glRotatef(
                    90 + entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partial,
                    0,
                    0,
                    1);
                model.root.render(1 / 16F);
            } finally {
                GL11.glPopMatrix();
            }
        }
    }

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        for (int i = 0; i < BLOOD.length; i++) BLOOD[i] = event.map.registerIcon("mobrewindsm:blood_splat_" + (i + 1));
    }

    public static void splat(Entity source, double offset, int count) {
        if (BLOOD[0] == null) return;
        for (int i = 0; i < count; i++) Minecraft.getMinecraft().effectRenderer.addEffect(new Splat(source, offset));
    }

    private static final class Splat extends EntityFX {

        Splat(Entity source, double offset) {
            super(source.worldObj, source.posX, source.posY + offset, source.posZ);
            particleMaxAge = 8;
            particleGravity = .4F;
            motionX = rand.nextGaussian() * .08;
            motionY = rand.nextGaussian() * .08;
            motionZ = rand.nextGaussian() * .08;
            setParticleIcon(BLOOD[0]);
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
            setParticleIcon(BLOOD[Math.min(3, particleAge / 2)]);
        }

        @Override
        public int getFXLayer() {
            return 1;
        }
    }
}
