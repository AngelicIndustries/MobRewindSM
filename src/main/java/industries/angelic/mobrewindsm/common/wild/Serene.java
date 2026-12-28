package industries.angelic.mobrewindsm.common.wild;

import java.util.List;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.LightEntities;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Serene extends LightEntities.Creature {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    private static final int ACTION = 20;
    private static final byte BLESS = 61, CRAFT = 62;
    static final Behavior<Serene> BRAIN = Behavior.builder(
        Nodes.parallel(
            "serene",
            ModernGoals.<Serene>goalSelector()
                .add(1, "stroll", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(2, "player", m -> new LookGoals.LookAtPlayer<>(m, NAV, EntityPlayer.class, 12))
                .add(3, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(4, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Serene>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    private int cooldown, crafting, scan;

    public Serene(World world) {
        super(world);
        setSize(.4F, .7F);
        experienceValue = 1;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(ACTION, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.3);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        addPotionEffect(new PotionEffect(Potion.regeneration.id, Integer.MAX_VALUE, 3, true));
        return super.onSpawnWithEgg(data);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.creature : super.isCreatureType(type, false);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return Config.serenes && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        return Config.serenes && worldObj.getBlock(x, y - 1, z) == Blocks.grass
            && worldObj.getBlockLightValue(x, y, z) > 8
            && super.getCanSpawnHere();
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.ALLAY.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.ALLAY_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.ALLAY_DEATH.id;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.fall && !"lightningBolt".equals(source.damageType)
            && super.attackEntityFrom(source, amount);
    }

    @Override
    public void onStruckByLightning(net.minecraft.entity.effect.EntityLightningBolt bolt) {}

    public int actionTick() {
        return dataWatcher.getWatchableObjectByte(ACTION);
    }

    public boolean showsAura() {
        int tick = actionTick();
        return tick > 0 && tick <= 20;
    }

    private AxisAlignedBB area(double radius) {
        return AxisAlignedBB.getBoundingBox(posX, posY, posZ, posX, posY, posZ)
            .expand(radius, radius, radius);
    }

    private List<EntityPlayer> nearby() {
        return worldObj.getEntitiesWithinAABB(EntityPlayer.class, area(5));
    }

    @Override
    public void onUpdate() {
        if (!Config.serenes && !worldObj.isRemote) {
            setDead();
            return;
        }
        super.onUpdate();
        if (!isEntityAlive() || !(worldObj instanceof WorldServer world)) return;
        if (ticksExisted % 10 == 1) Tranquility.aura(this, 32, 60, true);
        craft(world);
        if (cooldown > 0) cooldown--;
        int tick = actionTick();
        if (++scan >= 100) {
            scan = 0;
            if (cooldown == 0 && tick == 0) for (EntityPlayer player : nearby()) {
                if (!player.isPotionActive(Config.tranquilityPotionId)) {
                    tick = 1;
                    break;
                }
            }
        }
        if (tick == 0) return;
        addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 8, true));
        EntityPlayer nearest = null;
        for (EntityPlayer player : nearby()) {
            if (area(4).intersectsWith(player.boundingBox)
                && (nearest == null || getDistanceSqToEntity(player) < getDistanceSqToEntity(nearest)))
                nearest = player;
            if (tick == 20 && !player.isPotionActive(Config.tranquilityPotionId))
                player.addPotionEffect(new PotionEffect(Config.tranquilityPotionId, 6000));
        }
        if (nearest != null) faceEntity(nearest, 180, 180);
        if (tick == 20) {
            world.setEntityState(this, BLESS);
            playSound(ModernSound.CAST.id, 1.5F, 2);
        }
        if (tick >= 31) {
            cooldown = 5999;
            tick = 0;
        } else tick++;
        dataWatcher.updateObject(ACTION, (byte) tick);
    }

    private void craft(WorldServer world) {
        if (!Tranquility.hasIngredients()) return;
        EntityItem closest = null;
        for (Object obj : world.getEntitiesWithinAABB(EntityItem.class, area(3))) {
            EntityItem item = (EntityItem) obj;
            if (item.isDead || !Tranquility.accepts(item.getEntityItem())) continue;
            if (closest == null || getDistanceSqToEntity(item) < getDistanceSqToEntity(closest)) closest = item;
        }
        if (closest == null) {
            crafting = 0;
            return;
        }
        world.func_147487_a("spell", closest.posX, closest.posY, closest.posZ, 1 + rand.nextInt(2), .1, .1, .1, .02);
        if (rand.nextFloat() < .02F) playSound(ModernSound.SUMMON.id, .3F, 3);
        if (++crafting < 100) return;
        crafting = 0;
        int count = closest.getEntityItem().stackSize;
        for (int i = 0; i < count; i++) {
            EntityItem output = new EntityItem(
                world,
                closest.posX,
                closest.posY + .05,
                closest.posZ,
                new ItemStack(Tranquility.HEART));
            output.delayBeforeCanPickup = 10;
            if (!world.spawnEntityInWorld(output)) break;
            closest.getEntityItem().stackSize--;
        }
        if (closest.getEntityItem().stackSize <= 0) closest.setDead();
        else closest.setEntityItemStack(closest.getEntityItem());
        world.func_147487_a("instantSpell", closest.posX, closest.posY, closest.posZ, 10, .2, .2, .2, .04);
        world.setEntityState(this, CRAFT);
        playSound(ModernSound.CAST.id, .45F, 3);
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == BLESS) {
            FloreParticles.tranquil(this, 1.1);
            for (EntityPlayer player : nearby()) FloreParticles.tranquil(player, 2.4);
        } else if (state == CRAFT) {
            for (Object obj : worldObj.getEntitiesWithinAABB(EntityItem.class, area(3))) {
                EntityItem item = (EntityItem) obj;
                if (item.getEntityItem()
                    .getItem() == Tranquility.HEART) FloreParticles.tranquil(item, .2);
            }
        } else super.handleHealthUpdate(state);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Cooldown", cooldown);
        tag.setInteger("Crafting", crafting);
        tag.setInteger("Scan", scan);
        tag.setByte("Giving", (byte) actionTick());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cooldown = tag.getInteger("Cooldown");
        crafting = tag.getInteger("Crafting");
        scan = tag.getInteger("Scan");
        dataWatcher.updateObject(ACTION, tag.getByte("Giving"));
    }
}
