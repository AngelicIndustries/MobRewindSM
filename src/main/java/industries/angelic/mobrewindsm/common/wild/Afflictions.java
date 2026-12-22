package industries.angelic.mobrewindsm.common.wild;

import java.util.ArrayList;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.living.Impact;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

/** Effects available through commands in 1.1.2. All five count towards Contagion damage. */
public final class Afflictions {

    private static final int SLUDGED = 83, ENDERBLIGHT = 84, CHTHONIC_DISEASE = 85, ANNIHILATION = 86,
        ABYSSAL_TOUCH = 87;

    // Optional items may only be registered after this mod's pre-init.
    private static final class Cures {

        static final Item HONEY = GameRegistry.findItem("etfuturum", "honey_bottle");
        static final Item TOTEM = GameRegistry.findItem("etfuturum", "totem_of_undying");
    }

    static void register() {
        new ShellEffects.Effect(CHTHONIC_DISEASE, "chthonic_disease", 0x0dfaac, true);
        new ShellEffects.Effect(ANNIHILATION, "annihilation", 0xff0064, true);
        new ShellEffects.Effect(ABYSSAL_TOUCH, "abyssal_touch", 0xc11313, true);
        new ShellEffects.Effect(ENDERBLIGHT, "enderblight", 0xe912ee, true);
        new ShellEffects.Effect(SLUDGED, "sludged", 0x244e48, true)
            .func_111184_a(SharedMonsterAttributes.movementSpeed, "d6a869d3-986d-329e-84be-3cb5f339aedc", -.1, 1);
        MinecraftForge.EVENT_BUS.register(new Afflictions());
    }

    private static int level(EntityLivingBase target, int id) {
        PotionEffect effect = target.getActivePotionEffect(Potion.potionTypes[id]);
        return effect == null ? 0 : effect.getAmplifier() + 1;
    }

    private static void cure(EntityLivingBase target, int id, Item item) {
        PotionEffect effect = target.getActivePotionEffect(Potion.potionTypes[id]);
        if (effect == null || effect.getCurativeItems()
            .isEmpty()) return;
        if (item != null && effect.getCurativeItems()
            .get(0)
            .getItem() == item) return;
        effect.setCurativeItems(new ArrayList<>());
        if (item != null) effect.addCurativeItem(new ItemStack(item));
    }

    @SubscribeEvent
    public void update(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase e = event.entityLiving;
        int gravity = level(e, SLUDGED);
        if (gravity > 0 && !e.onGround
            && !e.isInWater()
            && !e.handleLavaMovement()
            && !e.isOnLadder()
            && e.ridingEntity == null
            && (!(e instanceof net.minecraft.entity.player.EntityPlayer p) || !p.capabilities.isFlying)) {
            e.motionY -= .016 * gravity;
        }
        if (e.worldObj.isRemote) return;
        if (e.isPotionActive(ANNIHILATION)) cure(e, ANNIHILATION, null);
        if (e.isPotionActive(ABYSSAL_TOUCH)) {
            cure(e, ABYSSAL_TOUCH, Cures.TOTEM);
        }
        if (e.isPotionActive(CHTHONIC_DISEASE)) {
            cure(e, CHTHONIC_DISEASE, Cures.HONEY);
        }
    }

    private static boolean triggers(DamageSource source) {
        return switch (source.getDamageType()) {
            case "player", "mob", "mobrewindsm.sonic", "generic", "dragonBreath", "fall", "mobrewindsm.stalactite", "fallingBlock", "witherSkull", "fireball", "thrown", "lightningBolt", "magic", "lava", "cactus", "hotFloor", "indirectMagic", "arrow", "explosion", "mobrewindsm.voidfire", "mobrewindsm.flore" -> true;
            default -> false;
        };
    }

    @SubscribeEvent
    public void hurt(LivingHurtEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (!(e.worldObj instanceof WorldServer world)) return;
        int disease = level(e, CHTHONIC_DISEASE);
        if (disease > 0) e.hurtResistantTime = Math.max(0, 10 - 2 * disease);
        int sludge = level(e, SLUDGED);
        if (sludge > 0 && (event.source == DamageSource.inFire || "hotFloor".equals(event.source.getDamageType()))) {
            e.setFire(1 + sludge * 2);
            e.playSound(ModernSound.SLIME_BREAK.id, .75F, .5F);
            e.playSound(ModernSound.FIRE_CHARGE.id, .75F, .5F);
            world.func_147487_a(
                "flame",
                e.posX,
                e.posY + e.height * .8,
                e.posZ,
                5 + world.rand.nextInt(5),
                .2,
                .2,
                .2,
                .02);
        }
        if (triggers(event.source)) {
            if (e.isPotionActive(ABYSSAL_TOUCH)) {
                e.setHealth(1);
                e.setAbsorptionAmount(0);
                e.removePotionEffect(ABYSSAL_TOUCH);
                Impact.affliction(e, Impact.FLASH);
                e.playSound(ModernSound.WITHER_DEATH.id, .8F, .1F);
            }
            if (e.isPotionActive(ENDERBLIGHT)) displace(world, e);
        }
        int annihilation = level(e, ANNIHILATION);
        if (annihilation > 0 && e.getHealth() <= .1 * e.getMaxHealth() * annihilation) {
            // Keep the original damage source. Recursing into LivingHurtEvent can retrigger the finisher.
            event.ammount = 9999;
            e.playSound(ModernSound.DRAGON_BLAST.id, 1.5F, .6F);
            Impact.affliction(e, Impact.ANNIHILATE);
        }
    }

    private static void displace(WorldServer world, EntityLivingBase e) {
        int dx = world.rand.nextInt(21) - 10, dy = world.rand.nextInt(7) - 3, dz = world.rand.nextInt(21) - 10;
        int x = MathHelper.floor_double(e.posX) + dx, y = MathHelper.floor_double(e.boundingBox.minY) + dy,
            z = MathHelper.floor_double(e.posZ) + dz;
        if (y < 1 || y + 2 >= world.getHeight()
            || !world.blockExists(x, y, z)
            || !world.getBlock(x, y - 1, z)
                .isOpaqueCube())
            return;
        for (int i = 0; i < 3; i++) if (world.getBlock(x, y + i, z)
            .isOpaqueCube()) return;
        if (!world.getCollidingBoundingBoxes(e, e.boundingBox.getOffsetBoundingBox(dx, dy, dz))
            .isEmpty()) return;
        Impact.affliction(e, Impact.BLIGHT);
        e.playSound(ModernSound.ENDER_TELEPORT.id, .6F, 1);
        e.setPositionAndUpdate(e.posX + dx, e.posY + dy, e.posZ + dz);
    }
}
