package industries.angelic.mobbackportone.client;

import java.io.File;

import net.minecraft.client.resources.FileResourcePack;

/** The converted jar's assets, always on like a mod's own resources. */
public class ConvertedResourcePack extends FileResourcePack {

    public ConvertedResourcePack(File cacheJar) {
        super(cacheJar);
    }

    @Override
    public String getPackName() {
        return "Mob Backport 1: converted Skarrier Mobs";
    }
}
