package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerPickupXpEvent;
import net.minecraftforge.event.world.BlockEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class IstukanEffects {

    private static final String BARRIER_HITS = "mobrewindsm:barrierHits";

    static void register() {
        new ShellEffects.Effect(Config.blessingOfTheBuilderPotionId, "blessing_of_the_builder", 0x7e552d, false);
        new ShellEffects.Effect(Config.blessingOfTheGiverPotionId, "blessing_of_the_giver", 0xe11a1a, false);
        new ShellEffects.Effect(Config.gildedTouchPotionId, "gilded_touch", 0xfac025, false);
        new ShellEffects.Effect(Config.divineBarrierPotionId, "divine_barrier", 0x30cfba, false);
        new ShellEffects.Effect(Config.curseOfTheHarmPotionId, "curse_of_the_harm", 0x200511, true);
        new ShellEffects.Effect(Config.curseOfTheDrowningPotionId, "curse_of_the_drowning", 0x25273d, true);
        new ShellEffects.Effect(Config.curseOfUndeathPotionId, "curse_of_undeath", 0x30432c, true);
        new ShellEffects.Effect(Config.curseOfTheLightningPotionId, "curse_of_the_lightning", 0x7ae0ef, true);
        new ShellEffects.Effect(Config.mindburnPotionId, "mindburn", 0x22ba7e, true);
        if (Config.istukans) MinecraftForge.EVENT_BUS.register(new IstukanEffects());
    }

    static void grant(EntityPlayer player, boolean positive) {
        int id = switch (player.getRNG()
            .nextInt(8)) {
            case 0, 1 -> positive ? Config.tranquilityPotionId : Config.curseOfTheHarmPotionId;
            case 2, 3 -> positive ? Config.blessingOfTheBuilderPotionId : Config.curseOfTheDrowningPotionId;
            case 4, 5 -> positive ? Config.blessingOfTheGiverPotionId : Config.curseOfUndeathPotionId;
            case 6 -> positive ? Config.gildedTouchPotionId : Config.curseOfTheLightningPotionId;
            default -> positive ? Config.divineBarrierPotionId : Config.mindburnPotionId;
        };
        PotionEffect effect = new PotionEffect(id, 18000, id == Config.divineBarrierPotionId ? 4 : 0);
        if (!positive || id == Config.divineBarrierPotionId) effect.getCurativeItems()
            .clear();
        player.addPotionEffect(effect);
        if (id == Config.curseOfTheLightningPotionId) {
            WorldInfo info = player.worldObj.getWorldInfo();
            int duration = 6000 + player.getRNG()
                .nextInt(12000);
            info.setRaining(true);
            info.setThundering(true);
            info.setRainTime(duration);
            info.setThunderTime(duration);
        }
    }

    // 1.7 rebuilds the milk cure list when loading active effects from NBT.
    @SubscribeEvent
    public void restore(EntityJoinWorldEvent event) {
        if (event.entity instanceof EntityLivingBase e && !event.world.isRemote) {
            for (Object o : e.getActivePotionEffects()) {
                PotionEffect effect = (PotionEffect) o;
                int id = effect.getPotionID();
                if (id == Config.divineBarrierPotionId || id == Config.curseOfTheHarmPotionId
                    || id == Config.curseOfTheDrowningPotionId
                    || id == Config.curseOfUndeathPotionId
                    || id == Config.curseOfTheLightningPotionId
                    || id == Config.mindburnPotionId)
                    effect.getCurativeItems()
                        .clear();
            }
        }
    }

    @SubscribeEvent
    public void hurt(LivingHurtEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (!(e.worldObj instanceof WorldServer world)) return;
        if (event.source == DamageSource.fall && e.isPotionActive(Config.blessingOfTheBuilderPotionId))
            event.ammount = 0;
        if (event.ammount <= 0 || !e.isPotionActive(Config.divineBarrierPotionId)) return;
        // Poison hurts while the game goes through the effects, so the charges it took come off at the next tick.
        int hits = e.getEntityData()
            .getInteger(BARRIER_HITS);
        if (hits > level(e, Config.divineBarrierPotionId)) return;
        event.ammount = 0;
        e.getEntityData()
            .setInteger(BARRIER_HITS, hits + 1);
        e.playSound(ModernSound.CAST.id, 1, 1.5F);
        world.func_147487_a("instantSpell", e.posX, e.posY + e.height * .85, e.posZ, 6, .2, .2, .2, .05);
    }

    private static void spendCharges(EntityLivingBase e) {
        int hits = e.getEntityData()
            .getInteger(BARRIER_HITS);
        if (hits == 0) return;
        e.getEntityData()
            .removeTag(BARRIER_HITS);
        if (!e.isPotionActive(Config.divineBarrierPotionId)) return;
        int remaining = level(e, Config.divineBarrierPotionId) - hits;
        e.removePotionEffect(Config.divineBarrierPotionId);
        if (remaining < 0) return;
        PotionEffect charges = new PotionEffect(Config.divineBarrierPotionId, Integer.MAX_VALUE, remaining);
        charges.getCurativeItems()
            .clear();
        e.addPotionEffect(charges);
    }

    private static int level(EntityLivingBase e, int id) {
        return e.getActivePotionEffect(Potion.potionTypes[id])
            .getAmplifier();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void xp(PlayerPickupXpEvent event) {
        EntityPlayer player = event.entityPlayer;
        if (!player.worldObj.isRemote && player.isPotionActive(Config.mindburnPotionId)) player
            .attackEntityFrom(new DamageSource("mobrewindsm.mindburn"), 1 + level(player, Config.mindburnPotionId));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void mine(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        if (!(event.world instanceof WorldServer world) || player == null
            || !player.isPotionActive(Config.gildedTouchPotionId)) return;
        if (world.rand.nextDouble() >= .04 + .02 * level(player, Config.gildedTouchPotionId)) return;
        ItemStack gold = new ItemStack(Items.gold_nugget);
        if (world.rand.nextFloat() >= .95F) {
            Item raw = GameRegistry.findItem("etfuturum", "raw_ore");
            gold = raw == null ? new ItemStack(Items.gold_ingot) : new ItemStack(raw, 1, 2);
        }
        double x = event.x + .5, y = event.y + .5, z = event.z + .5;
        EntityItem drop = new EntityItem(world, x, y, z, gold);
        drop.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(drop);
        world.func_147487_a("spell", x, y, z, 8, .2, .2, .2, .05);
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (!(e.worldObj instanceof WorldServer world) || !e.isEntityAlive()) return;
        spendCharges(e);
        if (e.isPotionActive(Config.blessingOfTheGiverPotionId)) aura(e, Config.blessingOfTheGiverPotionId, true);
        if (e.isPotionActive(Config.curseOfTheHarmPotionId)) aura(e, Config.curseOfTheHarmPotionId, false);
        if (e.isPotionActive(Config.curseOfTheDrowningPotionId) && e.ticksExisted % 10 == 0
            && e.isInsideOfMaterial(Material.water)) {
            e.attackEntityFrom(DamageSource.drown, 1);
            e.setAir(0);
            world.func_147487_a(
                "bubble",
                e.posX,
                e.posY + e.height * .9,
                e.posZ,
                world.rand.nextInt(3),
                .2,
                .2,
                .2,
                .02);
        }
        if (e.isPotionActive(Config.curseOfUndeathPotionId) && world.isDaytime() && !e.isWet() && sky(world, e))
            e.setFire(2);
        if (e.isPotionActive(Config.curseOfTheLightningPotionId) && e.ticksExisted % 20 == 0
            && (world.isRaining() || world.isThundering())
            && sky(world, e)
            && world.rand.nextDouble() < .08 + .03 * level(e, Config.curseOfTheLightningPotionId)) {
            world.addWeatherEffect(
                new EntityLightningBolt(world, Math.floor(e.posX) + .5, Math.floor(e.posY), Math.floor(e.posZ) + .5));
            world.func_147487_a("fireworksSpark", e.posX, e.posY, e.posZ, 10 + world.rand.nextInt(11), .3, .1, .3, .02);
        }
    }

    private static boolean sky(WorldServer world, EntityLivingBase e) {
        if (world.provider.hasNoSky) return false;
        int x = MathHelper.floor_double(e.posX), y = MathHelper.floor_double(e.boundingBox.minY),
            z = MathHelper.floor_double(e.posZ);
        while (y < world.getHeight() && world.getBlock(x, y, z)
            .getMaterial() == Material.water) y++;
        return world.canBlockSeeTheSky(x, y, z);
    }

    private static void aura(EntityLivingBase e, int id, boolean heal) {
        double r = 5 + level(e, id);
        AxisAlignedBB area = AxisAlignedBB
            .getBoundingBox(e.posX - r, e.posY - r, e.posZ - r, e.posX + r, e.posY + r, e.posZ + r);
        for (EntityCreature target : e.worldObj.getEntitiesWithinAABB(EntityCreature.class, area)) {
            if (target == e || !heal && !(target instanceof EntityAnimal)) continue;
            // Regeneration heals every 50 ticks of its time, so it has to run rather than be renewed each tick.
            if (!heal) target.addPotionEffect(new PotionEffect(Potion.wither.id, 40, 0));
            else if (!target.isPotionActive(Potion.regeneration))
                target.addPotionEffect(new PotionEffect(Potion.regeneration.id, 100, 0));
        }
    }
}
