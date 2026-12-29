package industries.angelic.mobrewindsm.common.living;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.BlockCooldown;

public final class LivingEffects {

    private static final UUID PENALTY = UUID.fromString("3f86fb55-6200-4620-985c-b089ed35a9ce");
    private final Map<EntityPlayer, State> states = new WeakHashMap<>();

    private static final class State {

        int tap, dash, scatter, recovery, attack;
        boolean shooting;

        void tick(EntityPlayer player, boolean pressed, int pieces) {
            if (scatter > 0) scatter--;
            if (recovery > 0) recovery--;
            if (dash > 0) dash--;
            if (!LivingArmor.CLAWS.worn(player)) tap = 0;
            else if (pressed && dash == 0) {
                if (tap > 0 && player.onGround && !player.isRiding()) {
                    Vec3 aim = player.getLookVec();
                    player.motionX = 2 * aim.xCoord;
                    player.motionY = .5 + 1.6 * aim.yCoord;
                    player.motionZ = 2 * aim.zCoord;
                    player.velocityChanged = true;
                    player.worldObj.playSoundAtEntity(player, ModernSound.WEB_PULL.id, 1.2F, 1.2F);
                    dash = 200;
                    tap = 0;
                } else tap = 6;
            } else if (tap > 0) tap--;
            if (pieces != 4) {
                attack = 0;
                return;
            }
            if (attack == 0) return;
            if (shooting) {
                if (attack == 1 && player.worldObj instanceof net.minecraft.world.WorldServer world) {
                    world.func_147487_a(
                        "largesmoke",
                        player.posX,
                        player.posY + 1.7,
                        player.posZ,
                        1,
                        .15,
                        .25,
                        .15,
                        .06);
                    world.func_147487_a("reddust", player.posX, player.posY + 1.7, player.posZ, 0, .01, .8, 1, 1);
                }
                if (attack == 11 || attack == 20) LivingSpike.fire(player, attack == 11);
            } else if (attack == 1) MawBite.launch(player);
            else if (attack == 7) bite(player);
            if (++attack > (shooting ? 24 : 10)) attack = 0;
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.worldObj.isRemote) return;
        boolean pressed = Dash.consume(player);
        int pieces = LivingArmor.count(player);
        healthPenalty(player, pieces);
        State state = states.get(player);
        if (pieces == 0 && state == null) return;
        if (state == null) {
            state = new State();
            states.put(player, state);
        }
        if (!player.isEntityAlive()) {
            states.remove(player);
            return;
        }
        if (player.ticksExisted % 10 == 0) {
            if (LivingArmor.MAW.worn(player) && player.isPotionActive(Potion.hunger))
                player.removePotionEffect(Potion.hunger.id);
            if (LivingArmor.LEGS.worn(player)) player.addPotionEffect(
                new PotionEffect(Potion.moveSpeed.id, 10, player.getHealth() >= player.getMaxHealth() ? 2 : 4));
        }
        state.tick(player, pressed, pieces);
        if (pieces == 0 && state.dash == 0 && state.scatter == 0 && state.recovery == 0) states.remove(player);
    }

    // 1.7 applies item modifiers even while holding the item. Use one transient modifier for worn pieces only.
    private static void healthPenalty(EntityPlayer player, int pieces) {
        IAttributeInstance health = player.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        AttributeModifier old = health.getModifier(PENALTY);
        if (old != null) {
            if (old.getAmount() == -pieces) return;
            health.removeModifier(old);
        }
        if (pieces > 0) {
            health.applyModifier(new AttributeModifier(PENALTY, "Semi-Living armor", -pieces, 0).setSaved(false));
            if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
        }
    }

    @SubscribeEvent
    public void food(PlayerUseItemEvent.Finish event) {
        EntityPlayer player = event.entityPlayer;
        if (!player.worldObj.isRemote && event.item.getItem() instanceof ItemFood && LivingArmor.MAW.worn(player))
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 100, 2));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void hurt(LivingHurtEvent event) {
        EntityLivingBase target = event.entityLiving;
        if (target.worldObj.isRemote || event.ammount <= 0) return;
        if (event.source == DamageSource.fall && LivingArmor.CLAWS.worn(target)) {
            event.setCanceled(true);
            return;
        }
        if (!(event.source.getEntity() instanceof EntityPlayer player) || player == target
            || event.source.getSourceOfDamage() instanceof LivingSpike
            || !LivingArmor.BODY.worn(player)) return;
        State state = states.computeIfAbsent(player, p -> new State());
        if (state.scatter == 0) {
            state.scatter = 200;
            HealingFlesh.scatter(target);
        }
        if (state.recovery != 0 || LivingArmor.count(player) != 4) return;
        state.shooting = event.source.isProjectile() || event.source.isExplosion()
            || event.source == DamageSource.onFire
            || event.source == DamageSource.fallingBlock
            || "lightningBolt".equals(event.source.damageType);
        state.recovery = state.shooting ? 30 : 20;
        state.attack = 1;
    }

    public static boolean friendly(EntityPlayer owner, EntityLivingBase target) {
        return target == owner || !target.isEntityAlive()
            || target instanceof HealingFlesh
            || target instanceof MawBite
            || target instanceof EntityTameable pet && pet.getOwner() == owner
            || target instanceof EntityPlayer other
                && (other.capabilities.disableDamage || !owner.canAttackPlayer(other));
    }

    private static void bite(EntityPlayer player) {
        Vec3 aim = player.getLookVec();
        float power = (float) player.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .getAttributeValue();
        Set<EntityLivingBase> hit = new HashSet<>();
        for (double range : new double[] { .5, 2 }) {
            double x = player.posX + aim.xCoord * range, y = player.posY + 1 + aim.yCoord * range,
                z = player.posZ + aim.zCoord * range;
            AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x, y, z, x, y, z)
                .expand(1.5, 1.5, 1.5);
            for (EntityLivingBase target : player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
                if (friendly(player, target) || !hit.add(target)) continue;
                boolean blocking = target instanceof EntityPlayer other && other.isBlocking();
                if (!Hits.damage(target, DamageSource.causePlayerDamage(player), blocking ? power : power * 2))
                    continue;
                target.addVelocity(aim.xCoord * .05, aim.yCoord * .05, aim.zCoord * .05);
                if (blocking) BlockCooldown.interrupt((EntityPlayer) target, 120);
                else {
                    target.hurtResistantTime = 5;
                    Impact.send(target);
                    if (power * 2 >= 5) player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 30, 1));
                }
                target.playSound(ModernSound.NETHER_WART_BREAK.id, 3, .5F);
            }
        }
        player.worldObj.playSoundAtEntity(player, ModernSound.FANGS.id, 2, .2F);
    }
}
