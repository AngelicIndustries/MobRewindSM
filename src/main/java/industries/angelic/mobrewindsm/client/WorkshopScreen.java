package industries.angelic.mobrewindsm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import industries.angelic.mobrewindsm.common.trawler.Workshop;

public final class WorkshopScreen extends GuiContainer {

    private static final ResourceLocation GUI = new ResourceLocation(
        "mobrewindsm",
        "textures/screens/workshop_gui.png");
    private static final ResourceLocation APPLY = new ResourceLocation(
        "mobrewindsm",
        "textures/screens/atlas/imagebutton_workshop_button_1.png");

    public WorkshopScreen(Workshop.Menu menu) {
        super(menu);
    }

    @Override
    public void initGui() {
        super.initGui();
        buttonList.add(new GuiButton(0, guiLeft + 60, guiTop + 6, 39, 18, I18n.format("mobrewindsm.apply")) {

            @Override
            public void drawButton(Minecraft mc, int x, int y) {
                boolean hover = x >= xPosition && x < xPosition + width && y >= yPosition && y < yPosition + height;
                GL11.glColor4f(1, 1, 1, 1);
                mc.getTextureManager()
                    .bindTexture(APPLY);
                func_146110_a(xPosition, yPosition, 0, hover ? 18 : 0, width, height, 39, 36);
                drawCenteredString(mc.fontRenderer, displayString, xPosition + width / 2, yPosition + 5, 0xffffff);
            }
        });
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        mc.playerController.sendEnchantPacket(inventorySlots.windowId, button.id);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partial, int x, int y) {
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager()
            .bindTexture(GUI);
        func_146110_a(guiLeft, guiTop, 0, 0, xSize, ySize, xSize, ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int x, int y) {
        fontRendererObj.drawString(I18n.format("tile.mobrewindsm.workshop.name"), 7, 6, 0x404040);
    }
}
