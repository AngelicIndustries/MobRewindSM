package industries.angelic.mobrewindsm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.Config;

/** Change the atlas only while Forge draws health. Other HUD elements keep their own icons. */
public final class FrostbiteHearts {

    private static final ResourceLocation COLD = new ResourceLocation(
        "mobrewindsm:textures/screens/icons_frostbite.png");
    private static final ResourceLocation SICK = new ResourceLocation(
        "mobrewindsm:textures/screens/icons_contagion.png");
    private boolean bound;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void before(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HEALTH) return;
        Minecraft mc = Minecraft.getMinecraft();
        boolean sick = mc.thePlayer != null && mc.thePlayer.isPotionActive(Config.contagionPotionId);
        bound = sick || mc.thePlayer != null && mc.thePlayer.isPotionActive(Config.frostbitePotionId);
        if (bound) mc.getTextureManager()
            .bindTexture(sick ? SICK : COLD);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void after(RenderGameOverlayEvent.Post event) {
        if (bound && event.type == RenderGameOverlayEvent.ElementType.HEALTH) {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(Gui.icons);
            bound = false;
        }
    }
}
