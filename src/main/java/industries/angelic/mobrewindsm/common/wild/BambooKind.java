package industries.angelic.mobrewindsm.common.wild;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/** Registry names, not block IDs, so the same variant survives remapping a world. */
public enum BambooKind {

    ASPER("Asper", 20, 0x545B13),
    FARGESIA_ROBUSTA("FargesiaRobusta", 6, 0x486B24),
    GIANT_TIMBER("GiantTimber", 16, 0x0C3819),
    GOLDEN("Golden", 14, 0x807F1D),
    MOSO("Moso", 16, 0x52664C),
    SHORT_TASSLED("ShortTassled", 8, 0x5E5B25),
    TIMOR_BLACK("TimorBlack", 14, 0x031503),
    TROPICAL_BLUE("TropicalBlue", 10, 0x6F8685),
    WET_FOREST("WetForest", 12, 0x646B4B),
    MADAKE("adventuraarcanacore:bamboo_shoot_madake", "biomic:ru_imported_bamboo_log", "biomic:ru/bamboo_log", 0,
        0x699D20),
    HARVESTCRAFT("harvestcraft:pambambooshootCrop", null, "harvestcraft:bambooshootcrop_3", 0, 0x5C5413),
    GROWTHCRAFT("Growthcraft|Bamboo:grc.bambooShoot", "Growthcraft|Bamboo:grc.bambooStalk", "grcbamboo:plant_color", 0,
        0xA8A465),
    ET_FUTURUM("etfuturum:bamboo_sapling", "etfuturum:bamboo", "minecraft:bamboo_stalk", 0, 0x5D9013),
    BIOMES_O_PLENTY("BiomesOPlenty:saplings", "BiomesOPlenty:bamboo", "biomesoplenty:bamboo", 3, 0xA3B857);

    private static final Map<String, BambooKind> PLANTS = new HashMap<>();
    static {
        for (BambooKind kind : values()) {
            PLANTS.put(kind.shoot, kind);
            if (kind.height > 0) PLANTS.put(kind.stalk, kind);
        }
    }

    public final String id, texture;
    final String shoot, stalk;
    final int height;
    /** Mean opaque bamboo RGB for the egg and for worlds without the source texture. */
    public final int color;

    BambooKind(String suffix, int height, int color) {
        this(null, "plantmegapack:bamboo" + suffix, "plantmegapack:bamboo" + suffix + "0", height, color);
    }

    BambooKind(String shoot, String stalk, String texture, int height, int color) {
        id = name().toLowerCase(Locale.ROOT);
        this.shoot = shoot == null ? "adventuraarcanacore:bamboo_shoot_" + id : shoot;
        this.stalk = stalk;
        this.texture = texture;
        this.height = height;
        this.color = color;
    }

    public String displayName() {
        return StatCollector.translateToLocal("entity.mobrewindsm.dangle." + id + ".name");
    }

    static BambooKind byId(String id) {
        for (BambooKind kind : values()) if (kind.id.equals(id)) return kind;
        return null;
    }

    static String key(Block block) {
        return Block.blockRegistry.getNameForObject(block);
    }

    public static BambooKind plant(Block block, int meta) {
        BambooKind kind = PLANTS.get(key(block));
        if (kind == BIOMES_O_PLENTY && !kind.stalk.equals(key(block)) && meta != 2) return null;
        return kind;
    }

    boolean ready(int meta) {
        if (this == GROWTHCRAFT) return (meta & 8) != 0;
        if (this == BIOMES_O_PLENTY || this == ET_FUTURUM) return false;
        return meta >= 7;
    }

    boolean young(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (shoot.equals(key(block))) return !ready(world.getBlockMetadata(x, y, z));
        // A single newly planted culm, never a section of an established grove.
        return world.getBlock(x, y - 1, z) != block && world.getBlock(x, y + 1, z) != block;
    }
}
