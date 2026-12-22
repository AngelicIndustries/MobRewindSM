package industries.angelic.mobrewindsm.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import industries.angelic.mobrewindsm.MobRewindSM;

/** MCLib exposes modern particles in textures/particle. The legacy terrain atlas expects textures/blocks. */
final class ModernFrame extends TextureAtlasSprite {

    static final String VERSION = "1.20.4";
    private final ResourceLocation path;

    private ModernFrame(String frame) {
        super("mobrewindsm:" + frame);
        path = new ResourceLocation("minecraft_" + VERSION, "textures/particle/" + frame + ".png");
    }

    static void register(TextureMap map, IIcon[] frames, String prefix) {
        for (int i = 0; i < frames.length; i++) {
            ModernFrame sprite = new ModernFrame(prefix + "_" + i);
            map.setTextureEntry(sprite.getIconName(), sprite);
            frames[i] = sprite;
        }
    }

    @Override
    public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
        return true;
    }

    @Override
    public boolean load(IResourceManager manager, ResourceLocation location) {
        try (InputStream source = manager.getResource(path)
            .getInputStream()) {
            BufferedImage image = ImageIO.read(source);
            if (image == null) throw new IOException("Invalid particle image");
            BufferedImage[] levels = new BufferedImage[5];
            levels[0] = image;
            loadSprite(levels, null, false);
            return false;
        } catch (IOException failure) {
            MobRewindSM.LOG.warn("Unavailable particle frame {}", path);
            return true;
        }
    }
}
