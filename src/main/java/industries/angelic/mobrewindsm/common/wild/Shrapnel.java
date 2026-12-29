package industries.angelic.mobrewindsm.common.wild;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.Hits;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Shrapnel extends EntityArrow {

    public static final Item ARROW = item("shrapnel_arrow"), LIGHT = item("shrapnel_shard"),
        HEAVY = item("shrapnel_shard2");
    private EntityLivingBase struck;
    private Hits.Before before;

    private static Item item(String key) {
        return new Item().setUnlocalizedName("mobrewindsm." + key)
            .setTextureName("mobrewindsm:" + key);
    }

    static void register() {
        EntityRegistry.registerModEntity(Shrapnel.class, "shrapnel_arrow", 77, MobRewindSM.instance, 96, 1, true);
        EntityRegistry.registerModEntity(Shard.class, "shrapnel_projectile_1", 78, MobRewindSM.instance, 64, 1, true);
        EntityRegistry.registerModEntity(Heavy.class, "shrapnel_projectile_2", 79, MobRewindSM.instance, 64, 1, true);
        GameRegistry.registerItem(ARROW, "shrapnel_arrow");
        GameRegistry.registerItem(LIGHT, "shrapnel_shard");
        GameRegistry.registerItem(HEAVY, "shrapnel_shard2");
        if (!Config.shrapnelArrows) return;
        ARROW.setCreativeTab(CreativeTabs.tabCombat);
        Item a = Items.arrow;
        if (Config.bowlders) GameRegistry
            .addShapelessRecipe(new net.minecraft.item.ItemStack(ARROW, 8), a, a, a, a, ToolCoatings.DUST, a, a, a, a);
    }

    public Shrapnel(World world) {
        super(world);
    }

    Shrapnel(EntityPlayer owner, float draw) {
        super(owner.worldObj, owner, draw * 2);
        canBePickedUp = 0;
        setIsCritical(draw == 1);
    }

    void strike(EntityLivingBase victim) {
        struck = victim;
        before = new Hits.Before(victim);
    }

    private static void crumble(EntityLivingBase target) {
        target.hurtResistantTime = 0;
        target.addPotionEffect(new PotionEffect(Config.armorCrumblingPotionId, 200, 0));
    }

    @Override
    public void onUpdate() {
        if (!Config.shrapnelArrows) {
            setDead();
            return;
        }
        double x = posX, y = posY, z = posZ, dx = motionX, dy = motionY, dz = motionZ;
        super.onUpdate();
        if (worldObj.isRemote) return;
        if (struck != null) {
            if (isDead) struck.setArrowCountInEntity(Math.max(0, struck.getArrowCountInEntity() - 1));
            if (before.damaged(struck)) crumble(struck);
        } else if (arrowShake > 0) {
            Vec3 start = Vec3.createVectorHelper(x, y, z);
            // The vanilla impact position stops just outside the block face.
            MovingObjectPosition hit = worldObj.func_147447_a(start, start.addVector(dx, dy, dz), false, true, false);
            x = (hit == null ? MathHelper.floor_double(posX) : hit.blockX) + .5;
            y = (hit == null ? MathHelper.floor_double(posY) : hit.blockY) + 1.2;
            z = (hit == null ? MathHelper.floor_double(posZ) : hit.blockZ) + .5;
        } else return;
        for (int i = 0; i < 3; i++) {
            scatter(new Shard(worldObj), x, y, z, false);
            scatter(new Heavy(worldObj), x, y, z, true);
        }
        playSound(ModernSound.WEB_PULL.id, 1.2F, 2);
        setDead();
    }

    private void scatter(Shard shard, double x, double y, double z, boolean heavy) {
        shard.shootingEntity = shootingEntity;
        shard.setPosition(x, y, z);
        double vertical = struck == null ? .15 + .25 * rand.nextDouble()
            : heavy ? -.15 + .4 * rand.nextDouble() : .35 * rand.nextDouble();
        float speed = struck == null ? (heavy ? .4F : .3F) : (heavy ? .35F : .15F);
        shard.setThrowableHeading(rand.nextDouble() * .5 - .25, vertical, rand.nextDouble() * .5 - .25, speed, 10);
        worldObj.spawnEntityInWorld(shard);
    }

    // Vanilla arrows stop at the first impact. Piercing I shards can cross two distinct targets.
    public static class Shard extends EntityArrow {

        private final Set<Integer> pierced = new HashSet<>();

        public Shard(World world) {
            super(world);
            setDamage(3);
            setIsCritical(true);
            canBePickedUp = 0;
            setSize(.25F, .25F);
        }

        @Override
        public void onUpdate() {
            onEntityUpdate();
            if (!Config.shrapnelArrows || ticksExisted > 25) {
                setDead();
                return;
            }
            Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
            Vec3 end = start.addVector(motionX, motionY, motionZ);
            MovingObjectPosition block = worldObj.rayTraceBlocks(start, end);
            if (!worldObj.isRemote) {
                Vec3 limit = block == null ? end : block.hitVec;
                while (pierced.size() < 2) {
                    EntityLivingBase nearest = null;
                    double distance = Double.MAX_VALUE;
                    for (EntityLivingBase e : worldObj.getEntitiesWithinAABB(
                        EntityLivingBase.class,
                        boundingBox.addCoord(motionX, motionY, motionZ)
                            .expand(1, 1, 1))) {
                        if (!e.canBeCollidedWith() || pierced.contains(e.getEntityId())
                            || e == shootingEntity && ticksExisted <= 5) continue;
                        if (e instanceof EntityPlayer target && (target.capabilities.disableDamage
                            || shootingEntity instanceof EntityPlayer player && !player.canAttackPlayer(target)))
                            continue;
                        net.minecraft.util.AxisAlignedBB box = e.boundingBox.expand(.3, .3, .3);
                        MovingObjectPosition contact = box.calculateIntercept(start, limit);
                        double d = box.isVecInside(start) ? 0
                            : contact == null ? Double.MAX_VALUE : start.squareDistanceTo(contact.hitVec);
                        if (d < distance) {
                            distance = d;
                            nearest = e;
                        }
                    }
                    if (nearest == null) break;
                    pierced.add(nearest.getEntityId());
                    int base = MathHelper.ceiling_double_int(
                        getDamage() * Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ));
                    if (Hits.damage(
                        nearest,
                        DamageSource.causeArrowDamage(this, shootingEntity == null ? this : shootingEntity),
                        base + rand.nextInt(base / 2 + 2))) crumble(nearest);
                }
            }
            if (pierced.size() == 2 || block != null) {
                setDead();
                return;
            }
            setPosition(end.xCoord, end.yCoord, end.zCoord);
            double drag = isInWater() ? .6 : .99;
            motionX *= drag;
            motionY = motionY * drag - .05;
            motionZ *= drag;
        }

        @Override
        public boolean writeToNBTOptional(NBTTagCompound tag) {
            return false;
        }
    }

    public static final class Heavy extends Shard {

        public Heavy(World world) {
            super(world);
        }
    }
}
