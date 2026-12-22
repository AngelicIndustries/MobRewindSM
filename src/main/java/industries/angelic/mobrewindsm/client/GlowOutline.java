package industries.angelic.mobrewindsm.client;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.MobRewindSM;

/** The Glowin aura lasts ten seconds after leaving range. Draw only the outside edge of the entity silhouettes. */
public final class GlowOutline {

    private static final Map<EntityLivingBase, Long> MARKS = new WeakHashMap<>();
    private Framebuffer mask;
    private boolean rendering, failed;
    private int program;

    public static void mark(EntityLivingBase entity) {
        MARKS.put(entity, entity.worldObj.getTotalWorldTime() + 200);
    }

    @SubscribeEvent
    public void names(RenderLivingEvent.Specials.Pre event) {
        if (rendering) event.setCanceled(true);
    }

    @SubscribeEvent
    public void draw(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (MARKS.isEmpty()) return;
        MARKS.entrySet()
            .removeIf(
                entry -> entry.getKey().worldObj != mc.theWorld || !entry.getKey()
                    .isEntityAlive() || entry.getValue() <= mc.theWorld.getTotalWorldTime());
        if (failed || !OpenGlHelper.isFramebufferEnabled() || !GLContext.getCapabilities().OpenGL20) return;
        boolean started = false;
        int target = 0, previous = 0;
        float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
        try {
            for (EntityLivingBase e : MARKS.keySet()) {
                if ((e == mc.renderViewEntity && mc.gameSettings.thirdPersonView == 0) || e.isInvisible()
                    || !e.isInRangeToRender3d(
                        RenderManager.renderPosX,
                        RenderManager.renderPosY,
                        RenderManager.renderPosZ))
                    continue;
                Render renderer = RenderManager.instance.getEntityRenderObject(e);
                if (renderer == null) continue;
                if (!started) {
                    target = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
                    previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
                    GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
                    started = true;
                    if (program == 0) program = compile();
                    if (mask == null || mask.framebufferWidth != mc.displayWidth
                        || mask.framebufferHeight != mc.displayHeight) {
                        if (mask != null) mask.deleteFramebuffer();
                        mask = new Framebuffer(mc.displayWidth, mc.displayHeight, true);
                        mask.setFramebufferColor(0, 0, 0, 0);
                    }
                    mask.framebufferClear();
                    mask.bindFramebuffer(true);
                    GL20.glUseProgram(0);
                    rendering = true;
                }
                float p = event.partialTicks;
                double x = e.lastTickPosX + (e.posX - e.lastTickPosX) * p - RenderManager.renderPosX;
                double y = e.lastTickPosY + (e.posY - e.lastTickPosY) * p - RenderManager.renderPosY;
                double z = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * p - RenderManager.renderPosZ;
                renderer.doRender(e, x, y, z, e.prevRotationYaw + (e.rotationYaw - e.prevRotationYaw) * p, p);
            }
            if (started) {
                rendering = false;
                OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, target);
                composite(mc);
            }
        } catch (RuntimeException failure) {
            failed = true;
            MobRewindSM.LOG.warn("Disabling Glowin outlines for this session", failure);
        } finally {
            rendering = false;
            if (started) {
                OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, target);
                GL20.glUseProgram(previous);
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
                GL11.glPopAttrib();
            }
        }
    }

    private void composite(Minecraft mc) {
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDepthMask(false);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        mask.bindFramebufferTexture();
        GL20.glUseProgram(program);
        GL20.glUniform1i(GL20.glGetUniformLocation(program, "mask"), 0);
        GL20.glUniform2f(GL20.glGetUniformLocation(program, "pixel"), 1F / mc.displayWidth, 1F / mc.displayHeight);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(-1, -1);
        GL11.glVertex2f(1, -1);
        GL11.glVertex2f(1, 1);
        GL11.glVertex2f(-1, 1);
        GL11.glEnd();
    }

    private static int compile() {
        int id = GL20.glCreateProgram();
        try {
            shader(id, GL20.GL_VERTEX_SHADER, "#version 120\nvoid main(){gl_Position=gl_Vertex;}");
            shader(
                id,
                GL20.GL_FRAGMENT_SHADER,
                "#version 120\nuniform sampler2D mask; uniform vec2 pixel;\n"
                    + "void main(){vec2 uv=gl_FragCoord.xy*pixel;if(texture2D(mask,uv).a>0.05)discard;"
                    + "float edge=0.0;for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)"
                    + "edge=max(edge,texture2D(mask,uv+vec2(float(x),float(y))*pixel).a);"
                    + "if(edge<=0.05)discard;gl_FragColor=vec4(1.0);}");
            GL20.glLinkProgram(id);
            if (GL20.glGetProgrami(id, GL20.GL_LINK_STATUS) == 0)
                throw new IllegalStateException(GL20.glGetProgramInfoLog(id, 1024));
            return id;
        } catch (RuntimeException failure) {
            GL20.glDeleteProgram(id);
            throw failure;
        }
    }

    private static void shader(int id, int type, String src) {
        int stage = GL20.glCreateShader(type);
        try {
            GL20.glShaderSource(stage, src);
            GL20.glCompileShader(stage);
            if (GL20.glGetShaderi(stage, GL20.GL_COMPILE_STATUS) == 0)
                throw new IllegalStateException(GL20.glGetShaderInfoLog(stage, 1024));
            GL20.glAttachShader(id, stage);
        } finally {
            GL20.glDeleteShader(stage);
        }
    }
}
