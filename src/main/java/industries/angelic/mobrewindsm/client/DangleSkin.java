package industries.angelic.mobrewindsm.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ColorizerFoliage;

import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.wild.BambooKind;

/** Compose the installed block sprites into Dangle's 128-unit UV layout on first use and resource reload. */
final class DangleSkin extends AbstractTexture {

    private final ResourceLocation base;
    private final BambooKind kind;

    private DangleSkin(BambooKind kind, ResourceLocation base) {
        this.base = base;
        this.kind = kind;
    }

    static ResourceLocation texture(BambooKind kind, ResourceLocation base) {
        ResourceLocation skin = new ResourceLocation(MobRewindSM.MODID, "dynamic/dangle/" + kind.id);
        TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        if (textures.getTexture(skin) == null) textures.loadTexture(skin, new DangleSkin(kind, base));
        return skin;
    }

    @Override
    public void loadTexture(IResourceManager resources) throws IOException {
        BufferedImage original = read(resources, base);
        Bamboo bamboo = new Bamboo(resources, kind);
        // Each 3-unit leg face needs room for e.g. PMP's four columns or Growthcraft's eight.
        int scale = Math.max(4, original.getWidth() / 128);
        int size = 128 * scale;
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            int pixel = original.getRGB(x * original.getWidth() / size, y * original.getHeight() / size);
            int green = pixel >> 8 & 255;
            // Use the source cutouts and keep eyes and other non-plant details intact.
            if (pixel >>> 24 != 0 && green > (pixel >> 16 & 255) && green > (pixel & 255)) {
                int rgb = bamboo.paint((x + .5) / scale, (y + .5) / scale, green);
                pixel = pixel & 0xff000000 | rgb & 0xffffff;
            }
            result.setRGB(x, y, pixel);
        }
        bamboo.foliage(resources, result, scale);
        TextureUtil.uploadTextureImage(getGlTextureId(), result);
    }

    private static BufferedImage read(IResourceManager resources, ResourceLocation path) throws IOException {
        try (InputStream in = resources.getResource(path)
            .getInputStream()) {
            BufferedImage image = ImageIO.read(in);
            if (image == null) throw new IOException("Invalid texture " + path);
            return image;
        }
    }

    private static BufferedImage block(IResourceManager resources, String id) {
        ResourceLocation sprite = new ResourceLocation(id);
        ResourceLocation path = new ResourceLocation(
            sprite.getResourceDomain(),
            "textures/blocks/" + sprite.getResourcePath() + ".png");
        try {
            return read(resources, path);
        } catch (IOException missing) {
            // Spawn eggs and existing worlds can use a species even without its source mod.
            return null;
        }
    }

    private static final class Bamboo {

        private final BambooKind kind;
        private final BufferedImage stalk, crown, sprig;
        private final int left, width, top, faceColor;

        Bamboo(IResourceManager resources, BambooKind kind) {
            this.kind = kind;
            stalk = block(resources, kind.texture);
            String leaves = switch (kind) {
                case ET_FUTURUM -> "minecraft:bamboo_large_leaves";
                case BIOMES_O_PLENTY -> "biomesoplenty:leaves_bamboo_fancy";
                case GROWTHCRAFT -> "grcbamboo:leaves";
                case MADAKE -> "biomic:ru/bamboo_leaves";
                case HARVESTCRAFT -> kind.texture;
                default -> stage(4);
            };
            crown = leaves.equals(kind.texture) ? stalk : block(resources, leaves);
            BufferedImage side = kind.texture.startsWith("plantmegapack:") ? block(resources, stage(3))
                : kind == BambooKind.ET_FUTURUM ? block(resources, "minecraft:bamboo_small_leaves") : null;
            sprig = side == null ? crown : side;

            // Only the solid center of a crossed plant sprite is the culm. Ignore projecting leaves
            // and transparent gutters. HarvestCraft has a shoot only, with the solid stem at its base.
            top = stalk != null && kind == BambooKind.HARVESTCRAFT ? stalk.getHeight() / 2 : 0;
            int lo = stalk == null ? 0 : stalk.getWidth() / 2;
            int hi = lo;
            while (lo > 0 && solid(lo - 1)) lo--;
            while (stalk != null && hi < stalk.getWidth() && solid(hi)) hi++;
            left = lo;
            width = hi - lo;
            faceColor = palette();
        }

        private String stage(int stage) {
            return kind.texture.substring(0, kind.texture.length() - 1) + stage;
        }

        private boolean solid(int x) {
            for (int y = top; y < stalk.getHeight(); y++) if (stalk.getRGB(x, y) >>> 24 < 128) return false;
            return true;
        }

        private int stem(double u, double v, int segment) {
            if (width == 0) return kind.color;
            // Et Futurum packs four distinct three-pixel stalks side by side in one sprite.
            if (kind == BambooKind.ET_FUTURUM) u = ((segment & 3) + u) * 3 / 16;
            return stalk.getRGB(left + (int) (u * width), top + (int) (v * (stalk.getHeight() - top)));
        }

        private int leafColor(int sample) {
            if (kind == BambooKind.GROWTHCRAFT) {
                return shade(ColorizerFoliage.getFoliageColorBasic(), (sample >> 8 & 255) / 255.0);
            }
            return sample & 0xffffff;
        }

        // The face needs the species' hue but enough light behind its dark eyes, even on Timor Black.
        private int palette() {
            if (crown == null) return kind.color;
            long r = 0, g = 0, b = 0, count = 0;
            for (int y = 0; y < crown.getHeight(); y++) for (int x = 0; x < crown.getWidth(); x++) {
                int pixel = crown.getRGB(x, y);
                if (pixel >>> 24 < 128) continue;
                int rgb = leafColor(pixel);
                r += rgb >> 16;
                g += rgb >> 8 & 255;
                b += rgb & 255;
                count++;
            }
            if (count == 0) return kind.color;
            int average = (int) (r / count) << 16 | (int) (g / count) << 8 | (int) (b / count);
            double peak = (double) Math.max(r, Math.max(g, b)) / count;
            return shade(average, Math.max(110, Math.min(peak, 155)) / Math.max(1, peak));
        }

        // Three 16x16 pairs fit in the unoccupied strip above the jaws. Mirror the back UV so
        // the cutouts agree from both directions, including in shader shadow passes.
        void foliage(IResourceManager resources, BufferedImage skin, int scale) {
            boolean pmp = kind.texture.startsWith("plantmegapack:");
            BufferedImage lower = pmp ? block(resources, stage(2)) : sprig;
            BufferedImage[] tiers = { crown, sprig, lower };
            int size = 16 * scale;
            for (int tier = 0; tier < tiers.length; tier++) {
                BufferedImage image = tiers[tier];
                if (image == null) continue;
                int start = (DangleFoliage.U + 32 * tier) * scale;
                for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
                    int u = x / scale, v = y / scale;
                    int sx = x, sy = y;
                    if (pmp) {
                        // Bring the branches in from the four-pixel sprite stem to the three-unit leg.
                        sx += x < size / 2 ? -scale / 2 : scale / 2;
                        if (sx < 0 || sx >= size || (sx >= 6 * scale && sx < 10 * scale)) continue;
                    } else if (kind == BambooKind.HARVESTCRAFT) {
                        // Its foliage fans out from the bottom of the shoot. Turn those tips upwards.
                        sy = size - 1 - y + (3 + tier) * scale;
                        if (sy >= size || sy < size / 2) continue;
                    } else if (kind != BambooKind.ET_FUTURUM) {
                        // Cut the full leaf-block sprites into tapered sprays instead of square blocks.
                        int distance = u < 8 ? 7 - u : u - 8;
                        int axis = 10 - distance + (u < 8 ? 1 : -1);
                        if (distance > 7 - tier || Math.abs(v - axis) > 4 - distance / 2) continue;
                    }
                    if (!pmp && tier == 1) sx = size - 1 - sx;
                    int pixel = image.getRGB(sx * image.getWidth() / size, sy * image.getHeight() / size);
                    if (pixel >>> 24 < 128) continue;
                    if (kind == BambooKind.HARVESTCRAFT && (pixel >> 8 & 255) <= (pixel >> 16 & 255)) continue;
                    int color = 0xff000000 | leafColor(pixel);
                    int row = DangleFoliage.V * scale + y;
                    skin.setRGB(start + x, row, color);
                    skin.setRGB(start + 2 * size - 1 - x, row, color);
                }
            }
        }

        int paint(double x, double y, int green) {
            if (width == 0) return shade(faceColor, green / 131.0);
            // The four legs share one unwrap. Carry a full native segment every block down to the foot.
            if (x >= 1 && x < 13 && y < 98) {
                double across = (x - 1) / 3;
                int face = (int) across;
                double u = across - face;
                double v = (y + 12) / 16;
                return stem((face & 1) == 0 ? u : 1 - u, v - (int) v, (int) v + face);
            }

            // Map the original face and mandible tones into one palette. A raw leaf sprite
            // across the eye sockets makes the eyes and the mouth disappear at playing distance.
            int feature = shade(faceColor, green / 131.0, green >= 180 ? 38 : 0);
            if ((y >= 118 && x >= 37 && x < 57) || green >= 180) return feature;
            boolean jaw = y >= 24 && y < 45;
            boolean right = jaw && x >= 58;
            boolean neck = x >= 93 && y < 113;
            boolean head = y >= 84 && !neck;
            double u = jaw ? (right ? 90 - x : x - 24) : head ? x - 39 : neck ? x - 93 : x - 30;
            double v = jaw ? y - 24 : head ? y - 84 : neck ? y - 80 : y - 50;
            int face = (int) Math.floor(u / 4);
            int wood = stem(u / 4 - face, v / 16 - Math.floor(v / 16), face);
            BufferedImage leaf = head || jaw ? crown : sprig;
            int surface = wood;
            if (leaf != null) {
                double lx = u / 16;
                double ly = v / 16;
                int sample = leaf.getRGB(
                    (int) ((lx - Math.floor(lx)) * leaf.getWidth()),
                    (int) ((ly - Math.floor(ly)) * leaf.getHeight()));
                if (sample >>> 24 >= 128) surface = leafColor(sample);
            }
            int pattern = shade(surface, green / 131.0);
            double weight = head ? .52 : jaw ? .14 : .23;
            return blend(feature, pattern, weight);
        }

        private static int blend(int first, int second, double weight) {
            int rgb = 0;
            for (int shift = 0; shift <= 16; shift += 8) {
                int a = first >> shift & 255, b = second >> shift & 255;
                rgb |= (int) (a + (b - a) * weight) << shift;
            }
            return rgb;
        }

        private static int shade(int rgb, double light) {
            return shade(rgb, light, 0);
        }

        private static int shade(int rgb, double light, int highlight) {
            return Math.min(255, (int) ((rgb >> 16 & 255) * light) + highlight) << 16
                | Math.min(255, (int) ((rgb >> 8 & 255) * light) + highlight) << 8
                | Math.min(255, (int) ((rgb & 255) * light) + highlight);
        }
    }
}
