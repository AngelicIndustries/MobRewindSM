package industries.angelic.mobrewindsm.gametest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.ForgeEventFactory;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.GameTests;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.Slither;
import industries.angelic.mobrewindsm.common.SlitherItems;
import industries.angelic.mobrewindsm.common.SlitherMatriarch;
import industries.angelic.mobrewindsm.common.endorah.Body;
import industries.angelic.mobrewindsm.common.endorah.Endorah;
import industries.angelic.mobrewindsm.common.flore.Carniflore;
import industries.angelic.mobrewindsm.common.wild.Dangle;

@Mod(
    modid = "mobrewindsmgametests",
    name = "Mob Rewind: SM tests",
    version = "1",
    dependencies = "required-after:mobrewindsm")
public final class SMGameTests {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameTests.register(SMGameTests.class);
    }

    @GameTest(timeout = 220, description = "Slither finds a player, bites and gains regeneration")
    public static void hunt(TestContext t) {
        Slither mob = t.spawn(Slither::new, -4, 0);
        t.player("Hunter", 4, 0)
            .undying();
        t.check(
            "mobrewindsm.slither".equals(EntityList.getEntityString(mob)) && mob.getHealth() == 5,
            "Slither registry or attributes");
        t.sequence()
            .waitUntil("bite", () -> mob.isPotionActive(Potion.regeneration), 180)
            .then(
                () -> t.check(
                    !t.brain(mob)
                        .hasFailed(),
                    "failed brain"))
            .succeed();
    }

    @GameTest(description = "Matriarch resumes a summon from NBT and calls one brood at tick 30")
    public static void brood(TestContext t) {
        SlitherMatriarch mother = t.spawn(SlitherMatriarch::new, 0, 0);
        NBTTagCompound state = new NBTTagCompound();
        mother.writeToNBT(state);
        state.setInteger("SummonTick", 28);
        mother.readFromNBT(state);
        t.check(mother.getHealth() == 40, "Matriarch health");
        t.sequence()
            .then(() -> {
                mother.writeToNBT(state);
                t.check(state.getInteger("SummonTick") == 29 && children(mother) == 0, "early brood");
            })
            .waitTicks(1)
            .then(() -> t.check(children(mother) >= 2 && children(mother) <= 3, "wrong brood size"))
            .waitTicks(31)
            .then(() -> {
                mother.writeToNBT(state);
                t.check(state.getInteger("SummonTick") == 0 && children(mother) <= 3, "summon did not finish");
                t.check(
                    !t.brain(mother)
                        .hasFailed(),
                    "failed Matriarch brain");
            })
            .succeed();
    }

    private static int children(Slither mob) {
        return mob.worldObj.getEntitiesWithinAABB(Slither.class, mob.boundingBox.expand(12, 6, 12))
            .size() - 1;
    }

    @GameTest(description = "Slither eggs create one mob and respect the family switch")
    public static void egg(TestContext t) {
        ItemMobSpawnEgg egg = (ItemMobSpawnEgg) GameRegistry.findItem("mobrewindsm", "slither_spawn_egg");
        Slither anchor = t.spawn(Slither::new, -3, 0);
        t.check(egg.spawn(t.world(), new ItemStack(egg), t.x(0), t.y(0), t.z(0)) && children(anchor) == 1, "egg spawn");
        boolean previous = Config.slithers;
        try {
            Config.slithers = false;
            t.check(
                !egg.spawn(t.world(), new ItemStack(egg), t.x(2), t.y(0), t.z(0)) && !anchor.getCanSpawnHere(),
                "switch");
        } finally {
            Config.slithers = previous;
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Food, smelting and Leeching Touch work on a dedicated server")
    public static void food(TestContext t) {
        EntityPlayer player = t.player("Eater", 0, 0)
            .entity();
        ItemStack raw = new ItemStack(SlitherItems.RAW);
        t.check(
            FurnaceRecipes.smelting()
                .getSmeltingResult(raw)
                .getItem() == SlitherItems.COOKED,
            "recipe");
        SlitherItems.RAW.onEaten(raw, t.world(), player);
        t.check(
            player.getActivePotionEffect(Potion.hunger)
                .getDuration() == 200,
            "raw hunger");
        SlitherItems.GLAND.onEaten(new ItemStack(SlitherItems.GLAND), t.world(), player);
        t.check(
            player.isPotionActive(Config.leechingTouchPotionId) && player.isPotionActive(Potion.weakness)
                && player.getActivePotionEffect(Potion.moveSlowdown)
                    .getAmplifier() == 1,
            "gland effects");
        player.setHealth(10);
        t.spawn(Slither::new, 2, 0)
            .attackEntityFrom(DamageSource.causePlayerDamage(player), 1);
        t.check(player.getHealth() == 11, "leech heal");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Only naturally spawned Slithers form a group")
    public static void natural(TestContext t) {
        Slither first = t.spawn(Slither::new, 0, 0);
        t.check(children(first) == 0, "command spawned a group");
        t.check(
            BiomeGenBase.swampland.getSpawnableList(EnumCreatureType.monster)
                .stream()
                .anyMatch(e -> ((BiomeGenBase.SpawnListEntry) e).entityClass == Slither.class),
            "missing swamp spawns");
        ForgeEventFactory.doSpecialSpawn(first, t.world(), (float) first.posX, (float) first.posY, (float) first.posZ);
        t.check(children(first) >= 2 && children(first) <= 7, "swamp group size");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "A Matriarch bite strengthens Slithers, and each species has its own drop")
    public static void drops(TestContext t) {
        SlitherMatriarch mother = t.spawn(SlitherMatriarch::new, 0, 0);
        Slither child = t.spawn(Slither::new, -3, 0);
        EntityPlayer victim = t.player("Target", 1, 0)
            .entity();
        t.check(mother.attackEntityAsMob(victim) && child.isPotionActive(Potion.damageBoost), "missing pack strength");
        child.attackEntityFrom(DamageSource.causePlayerDamage(victim), 100);
        mother.attackEntityFrom(DamageSource.causePlayerDamage(victim), 100);
        int meat = 0, glands = 0;
        for (EntityItem item : t.world()
            .getEntitiesWithinAABB(EntityItem.class, mother.boundingBox.expand(5, 5, 5))) {
            ItemStack drop = item.getEntityItem();
            if (drop.getItem() == SlitherItems.RAW) meat += drop.stackSize;
            if (drop.getItem() == SlitherItems.GLAND) glands += drop.stackSize;
        }
        t.check(meat == 1 && glands >= 1 && glands <= 2, "meat=" + meat + ", glands=" + glands);
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Divine Barrier takes a poison hit without upsetting the game's list of effects")
    public static void barrierAgainstPoison(TestContext t) {
        Slither mob = t.spawn(Slither::new, 0, 0);
        mob.addPotionEffect(new PotionEffect(Potion.wither.id, 200, 1));
        mob.addPotionEffect(new PotionEffect(Config.divineBarrierPotionId, 100000, 1));
        t.sequence()
            .waitUntil(
                "a charge is spent",
                () -> mob.isPotionActive(Config.divineBarrierPotionId)
                    && mob.getActivePotionEffect(Potion.potionTypes[Config.divineBarrierPotionId])
                        .getAmplifier() == 0,
                60)
            .then(() -> t.check(mob.getHealth() == mob.getMaxHealth(), "it was hurt"))
            .succeed();
    }

    @GameTest(description = "Endorah keeps exactly three heads when either its chunk or a head's unloads alone")
    public static void endorahHeads(TestContext t) {
        Endorah[] body = { t.spawn(Body::new, 0, 0) };
        NBTTagCompound saved = new NBTTagCompound();
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                List<Endorah> heads = heads(body[0]);
                t.check(heads.size() == 3, "started with " + heads.size() + " heads");
                heads.get(1)
                    .setHealth(77);
                t.world()
                    .unloadEntities(Collections.singletonList(heads.get(1)));
            })
            .waitTicks(3)
            .then(() -> {
                List<Endorah> heads = heads(body[0]);
                t.check(heads.size() == 3, heads.size() + " heads after one unloaded");
                t.check(
                    heads.stream()
                        .anyMatch(h -> h.getHealth() == 77),
                    "the head came back as another");
                body[0].writeToNBT(saved);
                t.world()
                    .unloadEntities(Collections.singletonList(body[0]));
            })
            .waitTicks(1)
            .then(() -> {
                body[0] = new Body(t.world());
                body[0].readFromNBT(saved);
                t.world()
                    .spawnEntityInWorld(body[0]);
            })
            .waitTicks(3)
            .then(() -> {
                int count = heads(body[0]).size();
                body[0].setDead();
                t.check(count == 3, count + " heads after the body reloaded");
            })
            .succeed();
    }

    private static List<Endorah> heads(Endorah body) {
        List<Endorah> heads = new ArrayList<>();
        for (Endorah part : body.worldObj.getEntitiesWithinAABB(Endorah.class, body.boundingBox.expand(8, 12, 8)))
            if (part.attachedBody() != null && part.isEntityAlive()) heads.add(part);
        return heads;
    }

    @GameTest(description = "A Dangle and a Carniflore with nobody around rest instead of updating every tick")
    public static void farMobsRest(TestContext t) {
        t.levelsOfDetail();
        EntityLiving[] mobs = { t.spawn(Dangle::new, -4, 0), t.spawn(Carniflore::new, 4, 0) };
        t.sequence()
            .waitTicks(30)
            // Counts up once an update. Far below zero it can't play a sound and start over.
            .then(() -> { for (EntityLiving mob : mobs) mob.livingSoundTime = -1000; })
            .waitTicks(60)
            .then(() -> {
                for (EntityLiving mob : mobs) {
                    int updates = mob.livingSoundTime + 1000;
                    t.check(updates >= 2 && updates <= 5, mob + " updated " + updates + " times in 60 ticks");
                }
            })
            .succeed();
    }
}
