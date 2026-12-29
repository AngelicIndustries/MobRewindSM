package industries.angelic.mobrewindsm.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.common.gore.WrongDeepslate;

@SideOnly(Side.CLIENT)
public final class GoreProtection {

    private static final ResourceLocation MASK = new ResourceLocation(
        "twilightforest",
        "textures/model/protectionbox.png");
    private final boolean twilight = Loader.isModLoaded("TwilightForest");
    private static int x, y, z, dimension;
    private static long start = -1;

    public static void flash(World world, int bx, int by, int bz) {
        x = bx;
        y = by;
        z = bz;
        dimension = world.provider.dimensionId;
        start = world.getTotalWorldTime();
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        if (start < 0) return;
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null) return;
        double age = world.getTotalWorldTime() - start + event.partialTicks;
        if (age < 0 || age >= 24 || dimension != world.provider.dimensionId || !locked(world, x, y, z)) {
            start = -1;
            return;
        }
        int previous = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT
                | GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(-RenderManager.renderPosX, -RenderManager.renderPosY, -RenderManager.renderPosZ);
            OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            // Additive blending would make a black seal invisible.
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ZERO, GL11.GL_ONE);
            if (twilight) Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(MASK);
            else GL11.glDisable(GL11.GL_TEXTURE_2D);
            Tessellator t = Tessellator.instance;
            t.startDrawingQuads();
            double alpha = (1 - age / 24) * (twilight ? 255 : 150);
            for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) for (int k = -2; k <= 2; k++) {
                int distance = i * i + j * j + k * k;
                if (distance > 6 || !locked(world, x + i, y + j, z + k)) continue;
                t.setColorRGBA_I(0, (int) (alpha * (1 - distance / 8.0)));
                box(t, x + i, y + j, z + k, age);
            }
            t.draw();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            OpenGlHelper.setActiveTexture(previous);
        }
    }

    private static boolean locked(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block instanceof WrongDeepslate slate && slate.isTangled();
    }

    // World-aligned UVs keep the moving pattern continuous across the chamber walls.
    private static void box(Tessellator t, int x, int y, int z, double age) {
        double u = age * .012, v = -age * .018;
        for (double side : SIDES) {
            for (int corner = 0; corner < 4; corner++) {
                int a = corner == 1 || corner == 2 ? 1 : 0, b = corner >= 2 ? 1 : 0;
                t.addVertexWithUV(x + side, y + b, z + a, (z + a) / 3.0 + u, (y + b) / 3.0 + v);
            }
            for (int corner = 0; corner < 4; corner++) {
                int a = corner == 1 || corner == 2 ? 1 : 0, b = corner >= 2 ? 1 : 0;
                t.addVertexWithUV(x + a, y + side, z + b, (x + a) / 3.0 + u, (z + b) / 3.0 + v);
            }
            for (int corner = 0; corner < 4; corner++) {
                int a = corner == 1 || corner == 2 ? 1 : 0, b = corner >= 2 ? 1 : 0;
                t.addVertexWithUV(x + a, y + b, z + side, (x + a) / 3.0 + u, (y + b) / 3.0 + v);
            }
        }
    }

    private static final double[] SIDES = { -.006, 1.006 };
}
