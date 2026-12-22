package industries.angelic.mobrewindsm.common.grave;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

public final class GraveRitual {

    private static final Block BONE = new Block(Material.rock) {}.setBlockName("mobrewindsm.bone_block")
        .setBlockTextureName("quartz_block_side")
        .setHardness(2)
        .setResistance(2);
    public static final Item FLESH = new Item().setUnlocalizedName("mobrewindsm.semi_living_flesh")
        .setTextureName("mobrewindsm:semi_living_flesh");
    public static final Item BLANK = new Item().setUnlocalizedName("mobrewindsm.blank_template")
        .setTextureName("mobrewindsm:blank_template");
    private static Block bone;

    private GraveRitual() {}

    public static void register() {
        EntityRegistry
            .registerModEntity(GraveConstruct.class, "grave_construct", 14, MobRewindSM.instance, 96, 3, true);
        Replacements.own("mobrewindsm.grave_construct", GraveConstruct.class, GraveConstruct.brain(1.3));
        ItemMobSpawnEgg boss = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "grave_construct",
            -9890539,
            -4023965,
            GraveConstruct::new,
            () -> Config.spawnEggs && Config.graveConstructs);
        GameRegistry.registerItem(boss, "grave_construct_spawn_egg");
        boss.registerDispenserBehavior();
        EntityRegistry.registerModEntity(
            GraveConstruct.Melee.class,
            "grave_construct_phase_melee",
            15,
            MobRewindSM.instance,
            96,
            3,
            true);
        Replacements
            .own("mobrewindsm.grave_construct_phase_melee", GraveConstruct.Melee.class, GraveConstruct.brain(1.2));
        ItemMobSpawnEgg melee = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "grave_construct_phase_melee",
            -5763313,
            -602213,
            GraveConstruct.Melee::new,
            () -> Config.spawnEggs && Config.graveConstructs);
        GameRegistry.registerItem(melee, "grave_construct_phase_melee_spawn_egg");
        melee.registerDispenserBehavior();
        EntityRegistry.registerModEntity(
            GraveConstruct.Ranged.class,
            "grave_construct_phase_ranged",
            16,
            MobRewindSM.instance,
            96,
            3,
            true);
        Replacements
            .own("mobrewindsm.grave_construct_phase_ranged", GraveConstruct.Ranged.class, GraveConstruct.brain(1.1));
        ItemMobSpawnEgg ranged = new ItemMobSpawnEgg(
            MobRewindSM.MODID,
            "grave_construct_phase_ranged",
            -5763313,
            -602213,
            GraveConstruct.Ranged::new,
            () -> Config.spawnEggs && Config.graveConstructs);
        GameRegistry.registerItem(ranged, "grave_construct_phase_ranged_spawn_egg");
        ranged.registerDispenserBehavior();
        EntityRegistry.registerModEntity(GraveTotem.class, "grave_totem", 17, MobRewindSM.instance, 96, 3, true);
        EntityRegistry
            .registerModEntity(GraveTotem.Melee.class, "grave_totem_melee", 18, MobRewindSM.instance, 96, 3, true);
        EntityRegistry
            .registerModEntity(GraveTotem.Ranged.class, "grave_totem_ranged", 19, MobRewindSM.instance, 96, 3, true);
        EntityRegistry.registerModEntity(GraveHazard.class, "grave_skull", 20, MobRewindSM.instance, 96, 1, true);
        EntityRegistry
            .registerModEntity(GraveHazard.Big.class, "grave_skull_big", 21, MobRewindSM.instance, 96, 1, true);
        EntityRegistry.registerModEntity(GraveHazard.Spike.class, "grave_spike", 22, MobRewindSM.instance, 96, 1, true);
        EntityRegistry.registerModEntity(GraveBullet.class, "grave_bullet", 23, MobRewindSM.instance, 96, 1, true);
        GameRegistry.registerBlock(BONE, "bone_block");
        GameRegistry.registerItem(FLESH, "semi_living_flesh");
        GameRegistry.registerItem(BLANK, "blank_template");
        if (Config.graveConstructs) FLESH.setCreativeTab(CreativeTabs.tabMaterials);
        if (Config.invulnerite && Config.graveConstructs) BLANK.setCreativeTab(CreativeTabs.tabMaterials);
    }

    public static Block boneBlock() {
        return bone;
    }

    public static void recipes() {
        bone = GameRegistry.findBlock("etfuturum", "bone");
        if (bone == null) {
            bone = BONE;
            if (!Config.graveConstructs) return;
            BONE.setCreativeTab(CreativeTabs.tabBlock);
            OreDictionary.registerOre("blockBone", BONE);
            GameRegistry.addRecipe(new ItemStack(BONE), "bbb", "bbb", "bbb", 'b', new ItemStack(Items.dye, 1, 15));
            GameRegistry.addShapelessRecipe(new ItemStack(Items.dye, 9, 15), BONE);
        }
        if (!Config.invulnerite || !Config.graveConstructs) return;
        Block stone = GameRegistry.findBlock("etfuturum", "polished_deepslate");
        GameRegistry.addRecipe(
            new ItemStack(BLANK),
            "aba",
            "cdc",
            " b ",
            'a',
            FLESH,
            'b',
            stone == null ? net.minecraft.init.Blocks.stonebrick : stone,
            'c',
            Items.rotten_flesh,
            'd',
            new ItemStack(bone, 1, OreDictionary.WILDCARD_VALUE));
    }

    // Offsets from the base, with the arms along X. The last three positions are skulls.
    private static final int[][] SHAPE = { { 0, 0, 0 }, { -1, 0, 0 }, { 1, 0, 0 }, { 0, 0, 1 }, { 0, 0, -1 },
        { 0, 1, 0 }, { 0, 2, 0 }, { 1, 2, 0 }, { -1, 2, 0 }, { -2, 2, 0 }, { 2, 2, 0 }, { 0, 3, 0 } };

    static boolean summon(World world, int x, int y, int z, boolean rotate) {
        if (world.difficultySetting == EnumDifficulty.PEACEFUL
            || !world.checkChunksExist(x - 2, y, z - 2, x + 2, y + 3, z + 2)) return false;
        for (int i = 0; i < SHAPE.length; i++) {
            int[] offset = SHAPE[i];
            Block block = world.getBlock(x + offset[rotate ? 2 : 0], y + offset[1], z + offset[rotate ? 0 : 2]);
            if (i >= 9 ? block != BreacherSkull.BLOCK : block != bone && block != BONE) return false;
        }
        GraveConstruct boss = new GraveConstruct(world);
        boss.setLocationAndAngles(x + .5, y, z + .5, rotate ? 90 : 0, 0);
        if (!world.spawnEntityInWorld(boss)) return false;
        for (int[] offset : SHAPE) {
            int bx = x + offset[rotate ? 2 : 0], by = y + offset[1], bz = z + offset[rotate ? 0 : 2];
            world.playAuxSFX(2001, bx, by, bz, Block.getIdFromBlock(world.getBlock(bx, by, bz)));
            world.setBlockToAir(bx, by, bz);
        }
        world.setEntityState(boss, (byte) 41);
        return true;
    }
}
