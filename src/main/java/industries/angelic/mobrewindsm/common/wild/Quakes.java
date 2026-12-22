package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

public final class Quakes {

    public static final Item BONE = new Item().setTextureName("mobrewindsm:quake_bone")
        .setUnlocalizedName("mobrewindsm.quake_bone");
    public static final QuakeBoots BOOTS = new QuakeBoots();
    public static final TremorBomb BOMB = new TremorBomb();

    private Quakes() {}

    public static boolean bombs() {
        return Config.quakes && Config.tremorBombs;
    }

    public static void register() {
        EntityRegistry.registerModEntity(Quake.class, "quake", 56, MobRewindSM.instance, 96, 3, true);
        EntityRegistry
            .registerModEntity(TremorBomb.Lit.class, "lit_tremor_bomb", 57, MobRewindSM.instance, 96, 2, true);
        Replacements.own("mobrewindsm.quake", Quake.class, Quake.BRAIN);
        WildMobs.egg(
            "quake",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "quake",
                -3887248,
                -13020592,
                Quake::new,
                () -> Config.spawnEggs && Config.quakes));
        WildMobs.egg(
            "lit_tremor_bomb",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "lit_tremor_bomb",
                -1,
                -1,
                TremorBomb.Lit::new,
                () -> Config.spawnEggs && bombs()));
        GameRegistry.registerItem(BONE, "quake_bone");
        GameRegistry.registerItem(BOOTS, "quake_boots");
        GameRegistry.registerBlock(BOMB, "tremor_bomb");
        Stomp.register();
        if (!Config.quakes) return;
        BONE.setCreativeTab(CreativeTabs.tabMaterials);
        if (Config.quakeBoots) {
            BOOTS.setCreativeTab(CreativeTabs.tabCombat);
            MinecraftForge.EVENT_BUS.register(BOOTS);
            GameRegistry.addRecipe(
                new ItemStack(BOOTS),
                "b b",
                "bib",
                "g g",
                'b',
                BONE,
                'i',
                Items.iron_boots,
                'g',
                Items.gunpowder);
        }
        if (bombs()) BOMB.setCreativeTab(CreativeTabs.tabRedstone);
    }

    public static void bombRecipe() {
        if (!bombs()) return;
        boolean found = false;
        for (Object key : Block.blockRegistry.getKeys()) {
            if (!key.toString()
                .endsWith(":observer")) continue;
            Block block = (Block) Block.blockRegistry.getObject(key);
            if (Item.getItemFromBlock(block) == null) continue;
            recipe(block);
            found = true;
        }
        if (!found) recipe(Items.comparator);
    }

    private static void recipe(Object sensor) {
        GameRegistry.addRecipe(
            new ItemStack(BOMB, 4),
            "bgb",
            "gtg",
            "bsb",
            'b',
            BONE,
            'g',
            Items.gunpowder,
            't',
            Blocks.tnt,
            's',
            sensor);
    }
}
