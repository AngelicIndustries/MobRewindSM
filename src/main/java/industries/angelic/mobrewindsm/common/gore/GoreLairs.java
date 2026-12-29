package industries.angelic.mobrewindsm.common.gore;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.depensurer.api.DepEnsurerAPI;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

/** Recompute the start from the region seed and place only the part inside the chunk being populated. */
public final class GoreLairs implements IWorldGenerator {

    private static final int SPACING = 22, SEPARATION = 12, REACH = 8;
    private final List<Cell> cells = new ArrayList<>();
    private final List<Marker> markers = new ArrayList<>();
    private int action, warning;
    private int length;

    public static void register() {
        if (!DepEnsurerAPI.isPresent(MobRewindSM.MODID, "sm112")) {
            MobRewindSM.LOG.info("No Skarrier templates on this server. Skipping natural Tunnel Gore lairs.");
            return;
        }
        // A lone explicit offset fixes both ends of the interval. Tall Biomic shifts Y by 64.
        if (Math.max(Config.tunnelGoreMinDepthOffset, Config.tunnelGoreMaxDepthOffset) == 0) MobRewindSM.LOG.warn(
            "tunnelGoreMinDepthOffset={} and tunnelGoreMaxDepthOffset={} put every Tunnel Gore lair at invalid Y=0 outside tall Biomic. Set a positive offset or reset both to -1 to allow generation.",
            Config.tunnelGoreMinDepthOffset,
            Config.tunnelGoreMaxDepthOffset);
        try {
            GameRegistry.registerWorldGenerator(new GoreLairs(), 40);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read Tunnel Gore lair templates", ex);
        }
    }

    GoreLairs() throws IOException {
        NBTTagCompound lair = read("tg_lair_x");
        NBTTagCompound mob = lair.getTagList("entities", 10)
            .getCompoundTagAt(0);
        NBTTagList pos = mob.getTagList("blockPos", 3);
        int x = next(pos), y = next(pos), z = next(pos);
        NBTTagCompound saved = mob.getCompoundTag("nbt")
            .getCompoundTag("ForgeData");
        action = saved.getInteger("TGActionTimer");
        warning = saved.getInteger("TGWarningTimeRandom");
        append(lair, -x, 0, -z, false);
        length = next(lair.getTagList("size", 3)) - x;
        // The fourth connector would exceed the lair's 128 block jigsaw limit.
        for (int i = 1; i <= 4; i++) {
            NBTTagCompound segment = read("tg_lair_tunnel" + i);
            int size = next(segment.getTagList("size", 3));
            if (length + size > 128) break;
            append(segment, length + size - 1, y, 2, true);
            length += size;
        }
    }

    private static NBTTagCompound read(String name) throws IOException {
        String path = "data/skarrier_mobs/structures/" + name + ".nbt";
        try (InputStream stream = DepEnsurerAPI.open(MobRewindSM.MODID, "sm112", path)) {
            if (stream == null) throw new IOException("Missing " + path);
            return CompressedStreamTools.readCompressed(stream);
        }
    }

    private static int next(NBTTagList list) {
        return ((NBTTagInt) list.removeTag(0)).func_150287_d();
    }

    private void append(NBTTagCompound piece, int dx, int dy, int dz, boolean turn) throws IOException {
        NBTTagList palette = piece.getTagList("palette", 10), blocks = piece.getTagList("blocks", 10);
        int sign = turn ? -1 : 1;
        for (int i = 0; i < blocks.tagCount(); i++) {
            NBTTagCompound cell = blocks.getCompoundTagAt(i);
            NBTTagList pos = cell.getTagList("pos", 3);
            int x = dx + sign * next(pos), y = dy + next(pos), z = dz + sign * next(pos);
            String name = palette.getCompoundTagAt(cell.getInteger("state"))
                .getString("Name");
            Block block = Blocks.air;
            // The source palette uses separate blocks. The protected block stores the reward slot in metadata.
            int slot = switch (name) {
                case "skarrier_mobs:wrong_deepslate_tangled" -> 0;
                case "skarrier_mobs:tangled_wrong_deepslate_ore_diamond" -> 1;
                case "skarrier_mobs:tangled_wrong_deepslate_ore_emerald" -> 2;
                case "skarrier_mobs:tangled_wrong_deepslate_ore_gold" -> 3;
                case "skarrier_mobs:tangled_wrong_deepslate_ore_invulnerite" -> 4;
                default -> -1;
            };
            if (slot >= 0) block = WrongDeepslate.BOUND;
            else if (name.startsWith("skarrier_mobs:")) {
                block = GameRegistry.findBlock(MobRewindSM.MODID, name.substring(name.indexOf(':') + 1));
                if (block == null) throw new IOException("Unknown vault block " + name);
            }
            cells.add(new Cell(x, y, z, block, Math.max(0, slot)));
        }
        if (!turn) return;
        NBTTagList entities = piece.getTagList("entities", 10);
        for (int i = 0; i < entities.tagCount(); i++) {
            NBTTagCompound marker = entities.getCompoundTagAt(i);
            NBTTagList pos = marker.getTagList("pos", 6);
            markers.add(
                new Marker(dx + 1 - pos.func_150309_d(0), dy + pos.func_150309_d(1), dz + 1 - pos.func_150309_d(2)));
        }
    }

    static int floor(World world, Random random) {
        boolean biomic = "biomic".equals(
            world.getWorldInfo()
                .getTerrainType()
                .getWorldTypeName());
        return floor(biomic, world.getHeight(), random);
    }

    static int floor(boolean biomic, int height, Random random) {
        // Hohenangst increases storage. Only Biomic's tall Origen generator shifts the terrain up by 128.
        int bottom = biomic && height == 512 ? 64 : 0;
        int min = Config.tunnelGoreMinDepthOffset, max = Config.tunnelGoreMaxDepthOffset;
        if (min < 0 && max < 0) {
            int depth = 7 + random.nextInt(random.nextInt(28) + 1);
            if (biomic && height == 256) depth = Math.max(3, (depth + 1) / 2);
            return bottom + depth;
        }
        if (min < 0) min = max;
        if (max < 0) max = min;
        return bottom + Math.min(min, max) + random.nextInt(Math.abs(max - min) + 1);
    }

    @Override
    public void generate(Random ignored, int chunkX, int chunkZ, World world, IChunkProvider provider,
        IChunkProvider chunks) {
        if (world.provider.dimensionId != 0 || !Config.tunnelGores
            || world.getWorldInfo()
                .getTerrainType() == WorldType.FLAT
            || !world.getWorldInfo()
                .isMapFeaturesEnabled())
            return;
        for (int rx = Math.floorDiv(chunkX - REACH, SPACING); rx <= Math.floorDiv(chunkX + REACH, SPACING); rx++)
            for (int rz = Math.floorDiv(chunkZ - REACH, SPACING); rz <= Math.floorDiv(chunkZ + REACH, SPACING); rz++) {
                long seed = world.getSeed() + 341873128712L * rx + 132897987541L * rz + 489090257L;
                Random random = new Random(seed);
                int cx = rx * SPACING + random.nextInt(SPACING - SEPARATION),
                    cz = rz * SPACING + random.nextInt(SPACING - SEPARATION);
                if ((cx != chunkX && cz != chunkZ) || Math.abs(cx - chunkX) > REACH || Math.abs(cz - chunkZ) > REACH)
                    continue;
                int heading = random.nextInt(4);
                ForgeDirection dir = TunnelGore.direction(heading);
                if ((chunkX - cx) * dir.offsetX + (chunkZ - cz) * dir.offsetZ < 0) continue;
                place(world, chunkX, chunkZ, cx * 16 + 8, floor(world, random), cz * 16 + 8, heading, seed);
            }
    }

    void place(World world, int chunkX, int chunkZ, int x, int y, int z, int heading, long seed) {
        ForgeDirection d = TunnelGore.direction(heading);
        int dx = d.offsetX, dz = d.offsetZ;
        int along = (chunkX - (x >> 4)) * dx + (chunkZ - (z >> 4)) * dz;
        int across = (chunkZ - (z >> 4)) * dx - (chunkX - (x >> 4)) * dz;
        if (Math.abs(across) > 1 || along < 0 || along > REACH || y < 1 || y + 8 > world.getActualHeight()) return;
        for (Cell cell : cells) {
            int bx = x + dx * cell.x - dz * cell.z, bz = z + dz * cell.x + dx * cell.z;
            if ((bx >> 4) != chunkX || (bz >> 4) != chunkZ) continue;
            int by = y + cell.y;
            Block old = world.getBlock(bx, by, bz);
            if (old == Blocks.bedrock || old.getBlockHardness(world, bx, by, bz) < 0
                || world.getTileEntity(bx, by, bz) != null) continue;
            Block block = !Config.invulnerite && cell.block == WrongDeepslate.FREE[4] ? WrongDeepslate.FREE[0]
                : cell.block;
            world.setBlock(bx, by, bz, block, cell.metadata, 2);
        }
        for (Marker marker : markers) marker.decorate(world, chunkX, chunkZ, x, y, z, dx, dz, seed);
        if ((x >> 4) != chunkX || (z >> 4) != chunkZ) return;
        TunnelGore mob = new TunnelGore(world);
        mob.setLocationAndAngles(x + .5, y + 1, z + .5, heading * 90, 0);
        mob.anchor(heading, action, warning);
        // The entire tangled chamber fits in the origin chunk. Never load neighbors during population.
        if (!world.spawnEntityInWorld(mob) || Config.tunnelGoreProtectionRange == 0)
            GoreTerrain.releaseLoaded(world, x, y, z);
    }

    private static final class Cell {

        final int x, y, z, metadata;
        final Block block;

        Cell(int x, int y, int z, Block block, int metadata) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.block = block;
            this.metadata = metadata;
        }
    }

    /** Resolve wall scatter during population. No temporary projectiles or cross-chunk writes. */
    private static final class Marker {

        final double x, y, z;

        Marker(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        void decorate(World world, int cx, int cz, int ox, int oy, int oz, int dx, int dz, long seed) {
            double centerX = ox + dx * x - dz * z, centerZ = oz + dz * x + dx * z;
            if (Math.abs(centerX - (cx * 16 + 8)) > 24 || Math.abs(centerZ - (cz * 16 + 8)) > 24) return;
            Random random = new Random(seed + Double.doubleToLongBits(x) * 31 + (long) (x * 1021));
            for (int pass = 0; pass < 3; pass++) {
                int count = pass == 0 ? 25 + random.nextInt(6) : pass == 1 ? 6 + random.nextInt(7) : 10;
                for (int n = 0; n < count; n++) {
                    double along = random.nextDouble() - random.nextDouble();
                    double side = random.nextDouble() - random.nextDouble(),
                        up = random.nextDouble() - random.nextDouble();
                    // Step just inside the wall on negative faces too, where floor(-2.0) is still air.
                    double reach = Math
                        .min(12, Math.min(2.501 / Math.abs(side), (up > 0 ? 3.001 : 2.001) / Math.abs(up)));
                    int a = (int) Math.floor(x + along * reach);
                    int h = (int) Math.floor(y + 1 + up * reach);
                    int s = (int) Math.floor(z + side * reach);
                    int radius = pass == 0 ? 3 : pass == 1 ? 0 : 1;
                    for (int i = -radius; i <= radius; i++)
                        for (int j = -radius; j <= radius; j++) for (int k = -radius; k <= radius; k++) {
                            int bx = ox + dx * (a + i) - dz * (s + j), bz = oz + dz * (a + i) + dx * (s + j),
                                by = oy + h + k;
                            if ((bx >> 4) != cx || (bz >> 4) != cz || by < 1) continue;
                            Block old = world.getBlock(bx, by, bz);
                            if (pass == 0) {
                                if (old.getMaterial()
                                    .isLiquid()) world.setBlock(bx, by, bz, Blocks.stone, 0, 2);
                                continue;
                            }
                            if (old != Blocks.stone && old != Blocks.gravel
                                && !old.isReplaceableOreGen(world, bx, by, bz, Blocks.stone)) continue;
                            Block ore = null;
                            if (pass == 1 && random.nextDouble() < .05) {
                                ore = random.nextDouble() < .1 ? Blocks.diamond_ore
                                    : random.nextDouble() < .2 ? Blocks.emerald_ore
                                        : random.nextDouble() < .4 ? Blocks.gold_ore : Blocks.iron_ore;
                            }
                            if (pass == 2 && random.nextDouble() < .9) {
                                ore = WrongDeepslate.FREE[0];
                                if (random.nextDouble() < .04) ore = WrongDeepslate.FREE[random.nextDouble() < .1 ? 1
                                    : random.nextDouble() < .4 ? 2 : 3];
                            }
                            if (ore != null) world.setBlock(bx, by, bz, ore, 0, 2);
                        }
                }
            }
        }
    }
}
