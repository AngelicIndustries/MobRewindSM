package industries.angelic.mobrewindsm.common.wild;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.depensurer.api.DepEnsurerAPI;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class StoneCircle implements IWorldGenerator {

    public static final Unfinished[] STAGES = { new Unfinished(1), new Unfinished(2), new Unfinished(3) };
    private final List<Cell> layout = new ArrayList<>();
    private static final int SPACING = 26, SEPARATION = 18;

    public static void register() {
        for (Unfinished stage : STAGES) {
            GameRegistry.registerBlock(stage, stage.name());
            if (Config.stoneGolems) stage.setCreativeTab(CreativeTabs.tabBlock);
        }
        EntityRegistry.registerModEntity(StoneGolem.class, "stone_golem", 58, MobRewindSM.instance, 96, 3, true);
        Replacements.own("mobrewindsm.stone_golem", StoneGolem.class, StoneGolem.BRAIN);
        WildMobs.egg(
            "stone_golem",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "stone_golem",
                -8816263,
                -3881788,
                StoneGolem::new,
                () -> Config.spawnEggs && Config.stoneGolems));
        new ShellEffects.Effect(Config.stoneAffinityPotionId, "stone_affinity", 0x5b5b5b, false);
        if (!Config.stoneGolems) return;
        MinecraftForge.EVENT_BUS.register(new StoneGolem.Affinity());
        if (!Config.stoneCircles) return;
        if (!DepEnsurerAPI.isPresent(MobRewindSM.MODID, "sm112")) {
            MobRewindSM.LOG.info("No Skarrier templates on this server. Skipping natural Stone Golem circles.");
            return;
        }
        try {
            GameRegistry.registerWorldGenerator(new StoneCircle(), 40);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read the Stone Golem circle", ex);
        }
    }

    public StoneCircle() throws IOException {
        try (InputStream in = DepEnsurerAPI
            .open(MobRewindSM.MODID, "sm112", "data/skarrier_mobs/structures/golem_site.nbt")) {
            if (in == null) throw new IOException("Missing golem_site.nbt");
            NBTTagCompound data = CompressedStreamTools.readCompressed(in);
            NBTTagList states = data.getTagList("palette", 10), blocks = data.getTagList("blocks", 10);
            for (int i = 0; i < blocks.tagCount(); i++) {
                NBTTagCompound cell = blocks.getCompoundTagAt(i);
                String key = states.getCompoundTagAt(cell.getInteger("state"))
                    .getString("Name");
                Block block = switch (key) {
                    case "minecraft:stone" -> Blocks.stone;
                    case "minecraft:cobblestone" -> Blocks.cobblestone;
                    case "minecraft:cobblestone_wall" -> Blocks.cobblestone_wall;
                    case "skarrier_mobs:stone_golem_unfinished_1" -> STAGES[0];
                    case "minecraft:air" -> null;
                    default -> throw new IOException("Unknown circle block " + key);
                };
                if (block == null) continue;
                NBTTagList pos = cell.getTagList("pos", 3);
                layout.add(new Cell(next(pos) - 3, next(pos), next(pos) - 3, block));
            }
        }
    }

    private static int next(NBTTagList pos) {
        return ((NBTTagInt) pos.removeTag(0)).func_150287_d();
    }

    private static final class Cell {

        final int x, y, z;
        final Block block;

        Cell(int x, int y, int z, Block block) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.block = block;
        }
    }

    @Override
    public void generate(Random ignored, int cx, int cz, World world, IChunkProvider provider, IChunkProvider chunks) {
        if (!Config.stoneGolems || world.provider.dimensionId != 0
            || !world.getWorldInfo()
                .isMapFeaturesEnabled())
            return;
        int rx = Math.floorDiv(cx, SPACING), rz = Math.floorDiv(cz, SPACING);
        Random random = new Random(world.getSeed() + 341873128712L * rx + 132897987541L * rz + 518608786L);
        if (cx != rx * SPACING + random.nextInt(SPACING - SEPARATION)
            || cz != rz * SPACING + random.nextInt(SPACING - SEPARATION)) return;
        int x = cx * 16 + 8, z = cz * 16 + 8;
        if (habitat(world.getBiomeGenForCoords(x, z))) place(world, x, z, random.nextInt(4));
    }

    static boolean habitat(BiomeGenBase biome) {
        if (biome == BiomeGenBase.plains || biome == BiomeGenBase.birchForest
            || biome == BiomeGenBase.forest
            || biome == BiomeGenBase.taiga
            || biome == BiomeGenBase.icePlains) return true;
        if (biome.biomeName == null) return false;
        return switch (biome.biomeName) {
            case "Pillow Plains Inner", "Pillow Plains Middle", "Pillow Plains Outer", "Verdant Valleys", "Silver Birch Forest", "Scarlet Sanctuary", "Forest Sinkhole", "Flowering Forest", "Fern Fissures", "Pine Taiga", "Boreal Taiga", "Snowy Meadow", "Tundra Tracks" -> true;
            default -> false;
        };
    }

    // Sample the surface before placing any stones, including stacked pillars.
    boolean place(World world, int x, int z, int turns) {
        int[] xs = new int[layout.size()], ys = new int[xs.length], zs = new int[xs.length];
        for (int i = 0; i < xs.length; i++) {
            Cell cell = layout.get(i);
            int dx = cell.x, dz = cell.z;
            for (int j = 0; j < turns; j++) {
                int old = dx;
                dx = -dz;
                dz = old;
            }
            int a = xs[i] = x + dx, c = zs[i] = z + dz;
            int y = world.getTopSolidOrLiquidBlock(a, c);
            if (y < 1 || y + cell.y >= world.getHeight()) return false;
            int b = ys[i] = y + cell.y;
            if (!world.getBlock(a, b, c)
                .isReplaceable(world, a, b, c) || world.getBlock(a, b, c)
                    .getMaterial()
                    .isLiquid()
                || world.getTileEntity(a, b, c) != null) return false;
        }
        for (int i = 0; i < xs.length; i++) world.setBlock(xs[i], ys[i], zs[i], layout.get(i).block, 0, 2);
        return true;
    }

    public static final class Unfinished extends Block {

        public int renderer;
        private final int stage;

        private Unfinished(int number) {
            super(Material.rock);
            stage = number;
            setBlockName("mobrewindsm." + name());
            setBlockTextureName("mobrewindsm:stone_golem_unfinished");
            setHardness(2.5F);
            setResistance(10);
            setLightOpacity(0);
            setHarvestLevel("pickaxe", 0);
        }

        public String name() {
            return "stone_golem_unfinished_" + stage;
        }

        @Override
        public boolean isOpaqueCube() {
            return false;
        }

        @Override
        public boolean renderAsNormalBlock() {
            return false;
        }

        @Override
        public int getRenderType() {
            return renderer;
        }

        @Override
        public int getMobilityFlag() {
            return 2;
        }

        @Override
        public Item getItemDropped(int meta, Random random, int luck) {
            return null;
        }

        @Override
        protected boolean canSilkHarvest() {
            return false;
        }

        @Override
        public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean harvest) {
            if (!Config.stoneGolems) return super.removedByPlayer(world, player, x, y, z, harvest);
            if (world.isRemote) return true;
            if (world.getBlock(x, y, z) != this) return false;
            world.playSoundEffect(x + .5, y + .5, z + .5, ModernSound.STONE_BREAK.id, 2, .5F);
            if (stage < 3) return world.setBlock(x, y, z, STAGES[stage]);
            StoneGolem golem = new StoneGolem(world);
            golem.setLocationAndAngles(x + .5, y, z + .5, world.rand.nextFloat() * 360, 0);
            golem.bind(player);
            if (!world.spawnEntityInWorld(golem)) return false;
            world.setBlockToAir(x, y, z);
            golem.playSound(ModernSound.CAST.id, 2, 1.5F);
            return true;
        }
    }
}
