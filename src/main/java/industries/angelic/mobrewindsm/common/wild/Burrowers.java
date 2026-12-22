package industries.angelic.mobrewindsm.common.wild;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

public final class Burrowers {

    public static final Item BILE = new AcidicBile();

    private Burrowers() {}

    public static void register() {
        GameRegistry.registerItem(BILE, "acidic_bile");
        EntityRegistry.registerModEntity(Burrower.Eater.class, "eater", 31, MobRewindSM.instance, 64, 3, true);
        EntityRegistry.registerModEntity(Burrower.Gorger.class, "gorger", 32, MobRewindSM.instance, 96, 3, true);
        EntityRegistry.registerModEntity(AcidShot.class, "gorger_acid_shot", 33, MobRewindSM.instance, 64, 1, true);
        Replacements.own("mobrewindsm.eater", Burrower.Eater.class, Burrower.BRAIN);
        Replacements.own("mobrewindsm.gorger", Burrower.Gorger.class, Burrower.BRAIN);
        WildMobs.egg(
            "eater",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "eater",
                -8038321,
                -12965607,
                Burrower.Eater::new,
                () -> Config.spawnEggs && Config.eaters));
        WildMobs.egg(
            "gorger",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "gorger",
                -8632505,
                -13484014,
                Burrower.Gorger::new,
                () -> Config.spawnEggs && Config.gorgers));
        MinecraftForge.EVENT_BUS.register(new Burrowers());
    }

    @SubscribeEvent
    public void detonate(ExplosionEvent.Detonate event) {
        if (!(event.world instanceof WorldServer server)) return;
        Explosion e = event.explosion;
        double x = e.explosionX, y = e.explosionY, z = e.explosionZ;
        AxisAlignedBB bounds = AxisAlignedBB.getBoundingBox(x, y, z, x, y, z)
            .expand(32, 32, 32);
        for (Object obj : server.getEntitiesWithinAABB(Burrower.class, bounds)) {
            Burrower mob = (Burrower) obj;
            if (mob.buried()) {
                mob.attackEntityFrom(DamageSource.setExplosionSource(e), 12);
                server.func_147487_a("largesmoke", mob.posX, mob.posY + .2, mob.posZ, 5, .2, .4, .2, .02);
            }
        }
    }

    private static ItemStack copper() {
        for (ItemStack stack : OreDictionary.getOres("oreCopper")) {
            if (stack.getItemDamage() != OreDictionary.WILDCARD_VALUE
                && Block.getBlockFromItem(stack.getItem()) != Blocks.air) return stack.copy();
        }
        return null;
    }

    static void drop(Burrower mob, Random rand) {
        boolean large = mob.large();
        if (large) mob.dropItem(BILE, 1 + rand.nextInt(5));
        if (large || rand.nextFloat() < .65F) {
            ItemStack copper = copper();
            int count = large ? 3 + rand.nextInt(4) : 1 + rand.nextInt(3);
            for (int i = 0; i < count; i++) {
                int ore = rand.nextInt(copper == null ? 2 : 3);
                ItemStack stack = ore == 2 ? copper.copy()
                    : new ItemStack(ore == 0 ? Blocks.coal_ore : Blocks.redstone_ore);
                stack.stackSize = 1;
                mob.entityDropItem(stack, .5F);
            }
        }
        if (rand.nextFloat() < (large ? .5F : .25F)) {
            int count = large ? 2 + rand.nextInt(4) : 1 + rand.nextInt(2);
            for (int i = 0; i < count; i++)
                mob.entityDropItem(new ItemStack(rand.nextBoolean() ? Blocks.iron_ore : Blocks.lapis_ore), .5F);
        }
        if (rand.nextFloat() < (large ? .25F : .1F)) {
            int count = large ? 2 + rand.nextInt(3) : 1;
            for (int i = 0; i < count; i++) {
                int ore = rand.nextInt(3);
                mob.entityDropItem(
                    new ItemStack(ore == 0 ? Blocks.gold_ore : ore == 1 ? Blocks.diamond_ore : Blocks.emerald_ore),
                    .5F);
            }
        }
        if (!large && rand.nextFloat() < .05F
            && WildMobs
                .biome(
                    mob.worldObj,
                    MathHelper.floor_double(mob.posX),
                    MathHelper.floor_double(mob.posY),
                    MathHelper.floor_double(mob.posZ))
                .endsWith("dripstone_caves")) {
            Item egg = GameRegistry.findItem("etfuturum", "sniffer_egg");
            if (egg != null) mob.dropItem(egg, 1);
        }
    }
}
