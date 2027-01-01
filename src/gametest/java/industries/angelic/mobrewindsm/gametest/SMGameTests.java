package industries.angelic.mobrewindsm.gametest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.LivingFallEvent;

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
import industries.angelic.mobrewindsm.common.endorah.DragonHead;
import industries.angelic.mobrewindsm.common.endorah.Endorah;
import industries.angelic.mobrewindsm.common.flore.Carniflore;
import industries.angelic.mobrewindsm.common.gore.TunnelGore;
import industries.angelic.mobrewindsm.common.grave.GraveConstruct;
import industries.angelic.mobrewindsm.common.trawler.TrawlerItems;
import industries.angelic.mobrewindsm.common.trawler.Workshop;
import industries.angelic.mobrewindsm.common.wild.Blare;
import industries.angelic.mobrewindsm.common.wild.Carnager;
import industries.angelic.mobrewindsm.common.wild.Crimlin;
import industries.angelic.mobrewindsm.common.wild.Dangle;
import industries.angelic.mobrewindsm.common.wild.Glowin;
import industries.angelic.mobrewindsm.common.wild.Voidfire;
import industries.angelic.mobrewindsm.common.wild.Wretch;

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

    @GameTest(description = "Poison can trigger a shell coating safely")
    public static void shellPoison(TestContext t) {
        EntityPlayer mob = t.player("Armored", 0, 0)
            .entity();
        ItemStack piece = new ItemStack(Items.iron_helmet);
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("CoatingApplied", "TrawlerShell");
        nbt.setInteger("TrawlerShellCoating", 1000);
        piece.setTagCompound(nbt);
        mob.inventory.armorInventory[3] = piece;
        mob.addPotionEffect(new PotionEffect(Potion.poison.id, 25, 0));
        mob.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 100, 0));
        mob.onEntityUpdate();
        t.check(nbt.getInteger("TrawlerShellCoating") == 999, "poison did not use one charge");
        t.sequence()
            .waitTicks(2)
            .then(() -> {
                t.check(mob.isPotionActive(Config.defenceBoostPotionId), "missing defence");
                t.check(mob.isPotionActive(Config.crumblingImmunityPotionId), "missing immunity");
            })
            .succeed();
    }

    @GameTest(description = "A Carnager revives during a poison tick")
    public static void carnagerPoison(TestContext t) {
        Carnager m = t.spawn(Carnager::new, 0, 0);
        NBTTagCompound tag = new NBTTagCompound();
        m.writeToNBT(tag);
        tag.setBoolean("HasTotem", true);
        m.readFromNBT(tag);
        m.setHealth(20);
        m.addPotionEffect(new PotionEffect(Potion.poison.id, 25, 0));
        m.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 100, 0));
        m.onUpdate();
        t.check(m.getHealth() > 30, "totem did not rescue Carnager");
        t.check(
            m.isPotionActive(Potion.regeneration) && m.isPotionActive(Potion.resistance),
            "missing revival effects");
        t.sequence()
            .waitTicks(1)
            .succeed();
    }

    @GameTest(description = "Serraxe bonuses require a melee hit")
    public static void serraxeArrow(TestContext t) {
        EntityPlayer p = t.player("Shooter", 4, 0)
            .entity();
        p.inventory.mainInventory[p.inventory.currentItem] = new ItemStack(Items.bow);
        EntityArrow arrow = new EntityArrow(t.world(), p, 1F);
        p.inventory.mainInventory[p.inventory.currentItem] = new ItemStack(
            GameRegistry.findItem("mobrewindsm", "serraxe"));
        EntityCow c = t.spawn(EntityCow::new, 0, 0);
        float hp = c.getHealth();
        c.attackEntityFrom(DamageSource.causeArrowDamage(arrow, p), 2F);
        t.check(
            hp - c.getHealth() == 2F && !c.isPotionActive(Config.hemorrhagePotionId),
            "arrow dealt " + (hp - c.getHealth())
                + " instead of 2, hemorrhage="
                + c.isPotionActive(Config.hemorrhagePotionId));
        t.sequence()
            .waitTicks(1)
            .succeed();
    }

    @GameTest(description = "Peaceful preserves the Endorah ritual")
    public static void peacefulRitual(TestContext t) {
        EnumDifficulty d = t.world().difficultySetting;
        t.onEnd(() -> t.world().difficultySetting = d);
        t.world().difficultySetting = EnumDifficulty.PEACEFUL;
        Block scale = Voidfire.BLOCK;
        t.setBlock(0, 0, 0, scale);
        t.setBlock(0, 1, 0, Blocks.beacon);
        t.setBlock(-1, 1, 0, scale);
        t.setBlock(1, 1, 0, scale);
        for (int i = -1; i <= 1; i++) t.setBlock(i, 2, 0, DragonHead.BLOCK);
        t.sequence()
            .waitTicks(18)
            .then(() -> {
                long bosses = t.world().loadedEntityList.stream()
                    .filter(e -> e instanceof Body)
                    .count();
                t.check(
                    t.world()
                        .getBlock((int) Math.floor(t.x(0)), (int) t.y(1), (int) Math.floor(t.z(0))) == Blocks.beacon,
                    "Beacon gone, remaining Endorah bodies=" + bosses + " difficulty=" + t.world().difficultySetting);
            })
            .succeed();
    }

    @GameTest(description = "Quake Boots spare dropped items")
    public static void quakeDrops(TestContext t) {
        EntityPlayer player = t.player("Jumper", 0, 0)
            .entity();
        player.inventory.armorInventory[0] = new ItemStack(GameRegistry.findItem("mobrewindsm", "quake_boots"));
        EntityItem drop = new EntityItem(t.world(), t.x(1), t.y(0), t.z(0), new ItemStack(Items.diamond, 16));
        drop.delayBeforeCanPickup = 100;
        t.world()
            .spawnEntityInWorld(drop);
        MinecraftForge.EVENT_BUS.post(new LivingFallEvent(player, 5F));
        t.check(!drop.isDead, "landing destroyed dropped diamonds");
        t.sequence()
            .waitTicks(1)
            .succeed();
    }

    @GameTest(description = "Only equipped armor resists knockback")
    public static void heldArmor(TestContext t) {
        EntityPlayer p = t.player("BootHolder", 0, 0)
            .entity();
        p.inventory.mainInventory[p.inventory.currentItem] = new ItemStack(
            GameRegistry.findItem("mobrewindsm", "quake_boots"));
        t.sequence()
            .waitTicks(4)
            .then(() -> {
                double k = p.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
                    .getAttributeValue();
                t.check(k == 0D, "held boots grant " + k + " knockback resistance");
                p.inventory.armorInventory[0] = p.getHeldItem();
                p.inventory.mainInventory[p.inventory.currentItem] = null;
            })
            .waitTicks(2)
            .then(() -> {
                double k = p.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
                    .getAttributeValue();
                t.check(Math.abs(k - .2D) < .0001, "worn boots grant " + k + " knockback resistance");
            })
            .succeed();
    }

    @GameTest(description = "One shell charge per accepted hit")
    public static void shellHit(TestContext t) {
        EntityPlayer p = t.player("Coated", 0, 0)
            .entity();
        ItemStack piece = new ItemStack(Items.iron_helmet);
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("CoatingApplied", "TrawlerShell");
        nbt.setInteger("TrawlerShellCoating", 1000);
        piece.setTagCompound(nbt);
        p.inventory.armorInventory[3] = piece;
        DamageSource hit = DamageSource.causeMobDamage(t.spawn(EntityCow::new, 0, 3));
        float before = p.getHealth();
        p.attackEntityFrom(hit, 2F);
        float expected = 2F * (25F - 2 * 1.4F) / 25F;
        t.check(Math.abs(before - p.getHealth() - expected) < .001F, "first hit dealt " + (before - p.getHealth()));
        p.attackEntityFrom(hit, 2F);
        t.check(
            nbt.getInteger("TrawlerShellCoating") == 999,
            "charges after one hit=" + nbt.getInteger("TrawlerShellCoating"));
        t.sequence()
            .waitTicks(1)
            .succeed();
    }

    @GameTest(description = "Removing armor lowers Warden's Might")
    public static void wardenArmor(TestContext t) {
        EntityPlayer p = t.player("Blinded", 0, 0)
            .entity();
        String[] keys = { "boots", "leggings", "chestplate", "helmet" };
        for (int i = 0; i < 4; i++) p.inventory.armorInventory[i] = new ItemStack(
            GameRegistry.findItem("mobrewindsm", "deep_alloy_armor_" + keys[i]));
        p.addPotionEffect(new PotionEffect(Potion.blindness.id, 500, 0));
        Potion effect = Potion.potionTypes[Config.wardensMightPotionId];
        t.sequence()
            .waitTicks(25)
            .then(() -> {
                t.check(
                    p.isPotionActive(effect) && p.getActivePotionEffect(effect)
                        .getAmplifier() == 3,
                    "initial buff missing");
                for (int i = 1; i < 4; i++) p.inventory.armorInventory[i] = null;
            })
            .waitTicks(26)
            .then(() -> {
                int level = p.getActivePotionEffect(effect)
                    .getAmplifier() + 1;
                t.check(level == 1, "single piece still gives level " + level);
            })
            .succeed();
    }

    @GameTest(description = "A second click cannot spend another shell on a full coating")
    public static void workshop(TestContext t) {
        EntityPlayer p = t.player("Crafter", 2, 0)
            .entity();
        t.setBlock(0, 0, 0, Workshop.BLOCK);
        Workshop.Inventory inventory = (Workshop.Inventory) t.world()
            .getTileEntity((int) Math.floor(t.x(0)), (int) t.y(0), (int) Math.floor(t.z(0)));
        inventory.setInventorySlotContents(0, new ItemStack(TrawlerItems.SHELL, 2));
        inventory.setInventorySlotContents(1, new ItemStack(Items.iron_helmet));
        Workshop.Menu menu = new Workshop.Menu(p, inventory);
        t.check(menu.enchantItem(p, 0), "could not coat helmet");
        t.check(!menu.enchantItem(p, 0), "reapplied full coating");
        t.check(inventory.getStackInSlot(0).stackSize == 1, "second shell lost");
        inventory.getStackInSlot(1)
            .getTagCompound()
            .setInteger("TrawlerShellCoating", 999);
        t.check(menu.enchantItem(p, 0), "could not refill a used coating");
        t.check(inventory.getStackInSlot(0) == null, "refill did not consume shell");
        t.sequence()
            .waitTicks(1)
            .succeed();
    }

    @GameTest(description = "Tamed Glowins leave the hostile cap and accept name tags")
    public static void glowinOwner(TestContext t) {
        EntityPlayer p = t.player("Owner", 1, 0)
            .entity();
        Glowin pet = t.spawn(Glowin::new, 0, 0);
        t.check(pet.isCreatureType(EnumCreatureType.monster, true), "wild Glowin missed the cap");
        pet.setTamed(true);
        pet.func_152115_b(
            p.getUniqueID()
                .toString());
        t.check(!pet.isCreatureType(EnumCreatureType.monster, true), "pet occupies a spawn slot");
        p.inventory.mainInventory[p.inventory.currentItem] = new ItemStack(Items.name_tag)
            .setStackDisplayName("Firefly");
        t.check(p.interactWith(pet) && "Firefly".equals(pet.getCustomNameTag()), "name tag intercepted");
        p.inventory.mainInventory[p.inventory.currentItem] = null;
        t.check(pet.interact(p) && pet.isSitting(), "empty hand did not change order");
        t.sequence()
            .waitTicks(1)
            .succeed();
    }

    @GameTest(description = "Grave Constructs ignore actions from a different form after reload")
    public static void graveAction(TestContext t) {
        GraveConstruct boss = t.spawn(GraveConstruct::new, 0, 0);
        NBTTagCompound saved = new NBTTagCompound();
        boss.writeToNBT(saved);
        saved.setByte("Action", (byte) GraveConstruct.Action.BIRTH.ordinal());
        boss.readFromNBT(saved);
        t.check(boss.action() == GraveConstruct.Action.IDLE, "first phase used birth clip");
        saved.setByte("Action", (byte) GraveConstruct.Action.SHOOT.ordinal());
        boss.readFromNBT(saved);
        t.check(boss.action() == GraveConstruct.Action.SHOOT, "valid attack discarded");
        t.sequence()
            .waitTicks(1)
            .succeed();
    }

    @GameTest(description = "A saved Tunnel Gore unlocks its home when guardians are disabled")
    public static void disabledGuardian(TestContext t) {
        boolean previous = Config.tunnelGores;
        t.onEnd(() -> Config.tunnelGores = previous);
        int x = (int) Math.floor(t.x(0)), y = (int) t.y(0), z = (int) Math.floor(t.z(0));
        Block bound = GameRegistry.findBlock("mobrewindsm", "wrong_deepslate_tangled");
        t.setBlock(0, 0, 0, bound);
        TunnelGore guardian = t.spawn(TunnelGore::new, 4, 0);
        NBTTagCompound saved = new NBTTagCompound();
        guardian.writeToNBT(saved);
        saved.setIntArray("TGHome", new int[] { x, y, z, 0 });
        guardian.readFromNBT(saved);
        Config.tunnelGores = false;
        guardian.onUpdate();
        t.check(guardian.isDead, "disabled guardian remained");
        Block free = GameRegistry.findBlock("mobrewindsm", "wrong_deepslate");
        t.check(
            t.world()
                .getBlock(x, y, z) == free,
            "saved chamber stayed locked");
        // Older saves can lack TGHome. The bound floor identifies these guardians.
        t.setBlock(0, 0, 0, bound);
        TunnelGore legacy = new TunnelGore(t.world());
        legacy.setPosition(x + .5, y + 1, z + .5);
        legacy.onUpdate();
        Config.tunnelGores = previous;
        t.check(legacy.isDead, "legacy guardian remained");
        t.sequence()
            .waitTicks(2)
            .then(
                () -> t.check(
                    t.world()
                        .getBlock(x, y, z) == free,
                    "legacy chamber stayed locked"))
            .succeed();
    }

    @GameTest(description = "A rejected Endorah bite does not trigger regeneration")
    public static void endorahBite(TestContext t) {
        Body body = t.spawn(Body::new, 0, 0);
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                Endorah head = heads(body).stream()
                    .filter(h -> h instanceof Endorah.Main)
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("missing main head"));
                EntityCow victim = t.spawn(EntityCow::new, 0, 4);
                victim.setPosition(head.posX, head.posY + 1, head.posZ + 4);
                NBTTagCompound data = new NBTTagCompound();
                victim.writeToNBT(data);
                data.setBoolean("Invulnerable", true);
                victim.readFromNBT(data);
                mainBite(head, victim);
                t.check(!body.isPotionActive(Potion.regeneration), "rejected hit fed Endorah");
                data.setBoolean("Invulnerable", false);
                victim.readFromNBT(data);
                mainBite(head, victim);
                t.check(body.isPotionActive(Potion.regeneration), "accepted bite did not feed Endorah");
            })
            .succeed();
    }

    private static void mainBite(Endorah head, EntityCow victim) {
        NBTTagCompound state = new NBTTagCompound();
        head.writeEntityToNBT(state);
        state.setString("EndorahAction", "MAIN_BITE");
        state.setInteger("EndorahElapsed", 63);
        head.readEntityFromNBT(state);
        head.setAttackTarget(victim);
        head.onUpdate();
    }

    @GameTest(description = "Additional vanilla habitats follow the pack setting")
    public static void jungle(TestContext t) {
        boolean extra = Config.vanillaHabitats;
        t.check(listed(BiomeGenBase.jungle, Dangle.class) == extra, "jungle Dangle");
        t.check(listed(BiomeGenBase.jungleHills, Dangle.class) == extra, "hills Dangle");
        t.check(!listed(BiomeGenBase.jungleEdge, Dangle.class), "edge Dangle");
        t.check(listed(BiomeGenBase.extremeHills, Blare.class) == extra, "hill cave Blare");
        t.check(listed(BiomeGenBase.roofedForest, Wretch.class) == extra, "forest cave Wretch");
        t.check(listed(BiomeGenBase.hell, Crimlin.class) == extra, "Nether Crimlin");
        t.sequence()
            .waitTicks(1)
            .succeed();
    }

    private static boolean listed(BiomeGenBase biome, Class<?> type) {
        for (Object spawn : biome.getSpawnableList(EnumCreatureType.monster)) {
            if (((BiomeGenBase.SpawnListEntry) spawn).entityClass == type) return true;
        }
        return false;
    }
}
