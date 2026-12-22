package industries.angelic.mobrewindsm.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import industries.angelic.mobrewindsm.common.endorah.DragonHead;

public final class DragonHeadRenderer extends TileEntitySpecialRenderer implements ISimpleBlockRenderingHandler {

    private static final ResourceLocation DRAGON = new ResourceLocation("textures/entity/enderdragon/dragon.png");
    private final ModelRenderer head = new ModelDragon(0).boxList.get(0);

    public static void register() {
        DragonHead.renderId = RenderingRegistry.getNextAvailableRenderId();
        DragonHeadRenderer renderer = new DragonHeadRenderer();
        RenderingRegistry.registerBlockHandler(renderer);
        ClientRegistry.bindTileEntitySpecialRenderer(DragonHead.Skull.class, renderer);
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
        DragonHead.Skull skull = (DragonHead.Skull) tile;
        draw(x + .5, y + .375, z + .5, skull.getBlockMetadata() * 22.5F, skull.animation(partial));
    }

    private void draw(double x, double y, double z, float angle, float time) {
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        try {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(DRAGON);
            GL11.glTranslated(x, y, z);
            GL11.glRotatef(-angle, 0, 1, 0);
            GL11.glScalef(-.75F, -.75F, .75F);
            GL11.glTranslatef(0, 0, .125F);
            GL11.glEnable(GL11.GL_NORMALIZE);
            GL11.glColor4f(1, 1, 1, 1);
            head.childModels.get(0).rotateAngleX = (float) (Math.sin(time * .2) + 1) * .2F;
            head.render(.0625F);
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int id,
        RenderBlocks renderer) {
        return false;
    }

    @Override
    public void renderInventoryBlock(Block block, int meta, int id, RenderBlocks renderer) {
        draw(0, 0, 0, 180, 0);
    }

    @Override
    public int getRenderId() {
        return DragonHead.renderId;
    }

    @Override
    public boolean shouldRender3DInInventory(int id) {
        return true;
    }
}
