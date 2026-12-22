package industries.angelic.mobrewindsm.common;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

public final class SlitherItems {

    public static final Item RAW = new Food("raw_slither", 2, 0.1F, 16);
    public static final Item COOKED = new Food("cooked_slither", 4, 0.2F, 16);
    public static final Item GLAND = new Food("leeching_sack", 6, 0.2F, 64).setAlwaysEdible();

    private SlitherItems() {}

    public static void register() {
        GameRegistry.registerItem(RAW, "raw_slither");
        GameRegistry.registerItem(COOKED, "cooked_slither");
        GameRegistry.registerItem(GLAND, "leeching_sack");
        if (Config.slithers && Config.slitherFood) GameRegistry.addSmelting(RAW, new ItemStack(COOKED), 1F);
        else {
            RAW.setCreativeTab(null);
            COOKED.setCreativeTab(null);
        }
        if (!Config.slithers || !Config.leechingGland) GLAND.setCreativeTab(null);
        egg(
            "slither",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "slither",
                -12501962,
                -9543089,
                Slither::new,
                () -> Config.spawnEggs && Config.slithers));
        egg(
            "slither_matriarch",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "slither_matriarch",
                -11258582,
                -7774926,
                SlitherMatriarch::new,
                () -> Config.spawnEggs && Config.slithers));
    }

    private static void egg(String name, ItemMobSpawnEgg egg) {
        GameRegistry.registerItem(egg, name + "_spawn_egg");
        egg.registerDispenserBehavior();
    }

    private static final class Food extends ItemFood {

        private final int ticks;

        Food(String name, int nutrition, float saturation, int ticks) {
            super(nutrition, saturation, true);
            this.ticks = ticks;
            setUnlocalizedName(MobRewindSM.MODID + "." + name);
            setTextureName(MobRewindSM.MODID + ":" + name);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!Config.slithers || !(this == GLAND ? Config.leechingGland : Config.slitherFood)) return stack;
            return super.onItemRightClick(stack, world, player);
        }

        @Override
        public int getMaxItemUseDuration(ItemStack stack) {
            return ticks;
        }

        @Override
        protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
            if (world.isRemote) return;
            if (this == COOKED && Config.slithers && Config.slitherFood)
                Achievements.award(player, Achievements.FAST_FOOD);
            if (this == RAW) player.addPotionEffect(new PotionEffect(Potion.hunger.id, 200));
            if (this == GLAND) {
                player.addPotionEffect(new PotionEffect(Config.leechingTouchPotionId, 3600));
                player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 3600, 1));
                player.addPotionEffect(new PotionEffect(Potion.weakness.id, 3600));
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            if (this == GLAND) lines.add(StatCollector.translateToLocal("item.mobrewindsm.leeching_sack.desc"));
        }
    }
}
