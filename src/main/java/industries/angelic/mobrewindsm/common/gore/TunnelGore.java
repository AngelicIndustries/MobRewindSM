package industries.angelic.mobrewindsm.common.gore;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizons.angelica.api.BlockLightProvider;
import com.gtnewhorizons.angelica.dynamiclights.config.EntityLightConfig;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.core.Agent;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.core.node.Status;
import industries.angelic.behavioral.core.node.Task;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.RenderTunnelGore;

public final class TunnelGore extends EntityCreature {

    public static final Behavior<TunnelGore> BRAIN = Behavior
        .builder(Nodes.<TunnelGore>action("patrol tunnel", Controller::new))
        .rotationOwnedByMob()
        .headAlongBody()
        .fullDetail()
        .build();

    private static final class Controller extends Task<TunnelGore> {

        Controller(String path) {
            super(path);
        }

        @Override
        protected Status onTick(Agent<TunnelGore> agent) {
            agent.host()
                .advance();
            return Status.RUNNING;
        }
    }

    public enum Phase {
        WAITING,
        CHARGING,
        RETRACTING,
        RESET
    }

    private static final int STATE = 20, START = 21, HIT = 22;
    private static final int TUNNEL_LENGTH = 140;
    private static final DamageSource DEATH = new DamageSource("mobrewindsm.tunnel_gore_death")
        .setDamageBypassesArmor();
    private static final DamageSource BITE = new DamageSource("mobrewindsm.tunnel_gore_bite");
    private static final ForgeDirection[] DIRECTIONS = { ForgeDirection.SOUTH, ForgeDirection.WEST,
        ForgeDirection.NORTH, ForgeDirection.EAST };
    private static final Phase[] PHASES = Phase.values();
    private int direction = -1, stage, timer, threshold, hits, steps, hitAge, roar, alignmentTicks;
    private double speed;
    private boolean struck, fatalImpact;
    private Phase phase = Phase.WAITING;
    private final GoreHunt hunt = new GoreHunt(this);
    ChunkCoordinates home;
    int entrance;
    private int incline;
    private double falling;

    @SideOnly(Side.CLIENT)
    private volatile Vec3 eyeOffset;
    @SideOnly(Side.CLIENT)
    private volatile int eyeRGB;

    public TunnelGore(World world) {
        super(world);
        setSize(4.8F, 4.8F);
        stepHeight = 0;
        isImmuneToFire = true;
        func_110163_bv();
        threshold = 140 + rand.nextInt(101);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(STATE, 32);
        dataWatcher.addObject(START, 0);
        dataWatcher.addObject(HIT, 0);
    }

    private static int baseHealth() {
        return Config.tunnelGoreBoss ? Config.tunnelGoreBossHealth : 1000;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(baseHealth());
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(10);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public boolean allowLeashing() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected void collideWithNearbyEntities() {}

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (!Config.tunnelGoreBoss) return source == DEATH && super.attackEntityFrom(source, damage);
        if (!super.attackEntityFrom(source, damage)) return false;
        if (!worldObj.isRemote && isEntityAlive()) {
            if (source.getEntity() instanceof EntityPlayer player) hunt.attacked(player);
            flinch();
        }
        return true;
    }

    private void flinch() {
        hitAge = 1;
        dataWatcher.updateObject(HIT, (int) worldObj.getTotalWorldTime());
        sync();
    }

    @Override
    protected String getDeathSound() {
        return GoreSounds.SECOND;
    }

    @Override
    public void onDeath(DamageSource source) {
        if (dead) return;
        super.onDeath(source);
        if (dead && !worldObj.isRemote) GoreTerrain.release(this);
    }

    public Phase phase() {
        return PHASES[dataWatcher.getWatchableObjectInt(STATE) & 3];
    }

    public int warning() {
        return (dataWatcher.getWatchableObjectInt(STATE) >> 2) & 3;
    }

    public boolean damaged() {
        return (dataWatcher.getWatchableObjectInt(STATE) & 16) != 0;
    }

    // Angelica adds the dynamic light interface to Entity. Sample the pose on the client tick,
    // never on the chunk workers that query the light for Supernova.
    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public void angelica$dynamicLightTick() {
        if (!isEntityAlive() || isInvisible() || (warning() == 0 && phase() != Phase.CHARGING)) {
            eyeRGB = 0;
            return;
        }
        eyeOffset = RenderTunnelGore.eyeOffset(this);
        eyeRGB = phase() == Phase.CHARGING ? BlockLightProvider.packRGB(15, 14, 11)
            : warning() == 2 ? BlockLightProvider.packRGB(12, 11, 8) : BlockLightProvider.packRGB(9, 8, 6);
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminanceRGB() {
        return Config.dynamicLights && eyeRGB != 0 && EntityLightConfig.isEntityTypeEnabled(TunnelGore.class) ? eyeRGB
            : 0;
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminance() {
        return BlockLightProvider.unpackR(angelica$getLuminanceRGB());
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public double angelica$getDynamicLightX() {
        return posX + (eyeOffset == null ? 0 : eyeOffset.xCoord);
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public double angelica$getDynamicLightY() {
        return posY + (eyeOffset == null ? getEyeHeight() : eyeOffset.yCoord);
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public double angelica$getDynamicLightZ() {
        return posZ + (eyeOffset == null ? 0 : eyeOffset.zCoord);
    }

    public int animationTicks(boolean hit) {
        return Math.max(0, (int) worldObj.getTotalWorldTime() - dataWatcher.getWatchableObjectInt(hit ? HIT : START));
    }

    public int incline() {
        return ((dataWatcher.getWatchableObjectInt(STATE) >> 5) & 3) - 1;
    }

    void aim(ForgeDirection dir) {
        if (dir.offsetY == 0) {
            for (int i = 0; i < 4; i++) if (DIRECTIONS[i] == dir) face(i);
        }
        if (incline != dir.offsetY) {
            incline = dir.offsetY;
            sync();
        }
    }

    void announce(int level) {
        stage = level;
        sync();
    }

    private void sync() {
        dataWatcher.updateObject(STATE, phase.ordinal() | (stage << 2) | (hitAge > 0 ? 16 : 0) | ((incline + 1) << 5));
    }

    void enter(Phase next) {
        phase = next;
        steps = 0;
        dataWatcher.updateObject(START, (int) worldObj.getTotalWorldTime());
        sync();
    }

    void anchor(int heading, int elapsed, int delay) {
        face(heading);
        entrance = direction;
        home = new ChunkCoordinates(x(), y(), z());
        timer = elapsed;
        if (delay > 0) threshold = delay;
    }

    public void face(int heading) {
        direction = heading & 3;
        rotationYaw = rotationYawHead = renderYawOffset = direction * 90F;
        rotationPitch = 0;
    }

    static ForgeDirection direction(int index) {
        return DIRECTIONS[index];
    }

    ForgeDirection forward() {
        return DIRECTIONS[direction & 3];
    }

    int x() {
        return MathHelper.floor_double(posX);
    }

    int y() {
        return MathHelper.floor_double(posY);
    }

    int z() {
        return MathHelper.floor_double(posZ);
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !Config.tunnelGores) {
            // A disabled guardian never dies normally. Unlock its lair without dropping loot.
            if (home != null || GoreTerrain.tangledFloor(this)) GoreTerrain.release(this);
            setDead();
            return;
        }
        super.onUpdate();
        // A death event halts the Behavioral agent. Dispatch it once its tick has returned.
        if (fatalImpact) {
            fatalImpact = false;
            attackEntityFrom(DEATH, 2000);
        }
        if (!worldObj.isRemote && direction >= 0) face(direction);
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        motionX = motionY = motionZ = 0;
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (!GoreTerrain.supported(this)) {
            speed = 0;
            falling = (falling - .08) * .98;
            moveEntity(0, falling, 0);
            if (isCollidedVertically) falling = 0;
            return;
        }
        falling = 0;
        fallDistance = 0;
        if (direction < 0 || worldObj.difficultySetting == EnumDifficulty.PEACEFUL) return;
        if (Config.tunnelGoreBoss) {
            hunt.move();
            return;
        }
        ForgeDirection d = forward();
        if (phase == Phase.CHARGING && steps > 0) speed += .1;
        else if (phase == Phase.RETRACTING && steps > 0) speed -= .05;
        else speed = 0;
        if (speed != 0) {
            moveEntity(speed * d.offsetX, 0, speed * d.offsetZ);
            speed = isCollidedHorizontally ? 0 : speed * .91F;
        }
    }

    private void advance() {
        if (!isEntityAlive() || worldObj.isRemote || worldObj.difficultySetting == EnumDifficulty.PEACEFUL) return;
        if (direction < 0) face(MathHelper.floor_double(rotationYaw / 90F + .5F));
        if (hitAge > 0 && ++hitAge >= 16) {
            hitAge = 0;
            sync();
        }
        if (home == null && ticksExisted <= 1 && GoreTerrain.tangledFloor(this)) {
            home = new ChunkCoordinates(x(), y(), z());
            entrance = direction;
        }
        if (Config.tunnelGoreBoss) {
            hunt.tick();
            if (phase == Phase.CHARGING && ticksExisted % 5 == 0) bite();
            return;
        }
        if (stage == 0 && phase == Phase.WAITING && alignmentTicks++ % 60 == 0) GoreTerrain.align(this);
        if (ticksExisted % 5 == 0) {
            clearActivePotions();
            if (!step()) return;
            bite();
            GoreTerrain.clearObstructions(this);
        }
        if ((phase == Phase.CHARGING || phase == Phase.RETRACTING) && steps > 0 && GoreTerrain.supported(this)) {
            if (phase == Phase.CHARGING && GoreTerrain.excavate(this, true)) {
                struck = true;
                flinch();
                enter(Phase.RETRACTING);
                speed = 0;
                playSound(GoreSounds.HIT, forward().offsetX != 0 ? .85F : .75F, .9F);
                ((WorldServer) worldObj).func_147487_a("crit", posX, posY + 2, posZ, 10, 3.5, 3.5, 3.5, .02);
            } else if (phase == Phase.RETRACTING && hitAge == 0) GoreTerrain.excavate(this, false);
            if (steps > 0) GoreSounds.rumble(this, roar == 6);
            if (roar == 6) roar = 0;
        }
    }

    // The encounter's timers count five-tick intervals. Motion and impact detection run every tick.
    private boolean step() {
        timer++;
        if (++roar > 6) roar = 1;
        switch (phase) {
            case WAITING -> {
                boolean detected = false;
                for (Object obj : worldObj.playerEntities) {
                    EntityPlayer player = (EntityPlayer) obj;
                    if (!player.isEntityAlive() || !insideTunnel(player, 4)) continue;
                    detected = true;
                    if (GoreMining.consume(player)) timer += 8 + rand.nextInt(9);
                }
                if (!detected || timer < threshold) break;
                timer = 0;
                stage++;
                GoreSounds.warn(this, stage);
                if (stage == 3) {
                    stage = 2;
                    enter(Phase.CHARGING);
                } else {
                    threshold = (stage == 1 ? 160 : 120) + rand.nextInt(41);
                    sync();
                }
            }
            case CHARGING -> {
                if (++steps >= 26) enter(Phase.RETRACTING);
            }
            case RETRACTING -> {
                if (++steps >= 64 || GoreTerrain.tangledFloor(this)
                    || home != null && getDistanceSq(home.posX + .5, home.posY, home.posZ + .5) <= 9)
                    enter(Phase.RESET);
            }
            case RESET -> {
                if (++steps < 3) break;
                stage = 0;
                threshold = 140 + rand.nextInt(101);
                enter(Phase.WAITING);
                if (struck && ++hits >= 3) {
                    fatalImpact = true;
                    return false;
                }
                struck = false;
            }
        }
        return true;
    }

    boolean insideTunnel(EntityPlayer player, double radius) {
        ForgeDirection d = forward();
        // Sweep the original detection box to the last sample, preserving the padding at both ends.
        AxisAlignedBB tunnel = AxisAlignedBB
            .getBoundingBox(posX - radius, posY - radius, posZ - radius, posX + radius, posY + radius, posZ + radius)
            .addCoord(d.offsetX * TUNNEL_LENGTH, 0, d.offsetZ * TUNNEL_LENGTH);
        return player.boundingBox.intersectsWith(tunnel);
    }

    private void bite() {
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(posX - 3, posY - 1, posZ - 3, posX + 3, posY + 5, posZ + 3);
        for (Entity entity : worldObj.getEntitiesWithinAABBExcludingEntity(this, area.expand(1, 1, 1))) {
            if (entity instanceof EntityFishHook) {
                entity.setDead();
                continue;
            }
            if (entity instanceof EntityItem || entity instanceof EntityDragon
                || entity instanceof EntityWither
                || !area.intersectsWith(entity.boundingBox)) continue;
            entity.attackEntityFrom(BITE, Config.tunnelGoreBoss ? Config.tunnelGoreBiteDamage : 350);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound n) {
        super.writeEntityToNBT(n);
        if (home != null) n.setIntArray("TGHome", new int[] { home.posX, home.posY, home.posZ, entrance });
        n.setDouble("TGFalling", falling);
        if (Config.tunnelGoreBoss) hunt.write(n);
        n.setInteger("TGDirection", direction);
        n.setInteger("TGPhase", phase.ordinal());
        n.setInteger("TGWarningLevel", stage);
        n.setInteger("TGActionTimer", timer);
        n.setInteger("TGWarningTimeRandom", threshold);
        n.setInteger("TGSteps", steps);
        n.setInteger("TGDamageCounter", hits);
        n.setBoolean("IsHit", struck);
        n.setInteger("TGHitAnimTimer", hitAge);
        n.setInteger("TGRoarTimer", roar);
        n.setDouble("TGSpeed", speed);
        n.setInteger("TGAnimationAge", animationTicks(false));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound n) {
        super.readEntityFromNBT(n);
        // Vanilla's saved Attributes include the old maximum, even when the pack changed modes.
        float previous = getMaxHealth();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(baseHealth());
        if (previous > 0 && previous != getMaxHealth()) setHealth(getHealth() / previous * getMaxHealth());
        int[] origin = n.getIntArray("TGHome");
        if (origin.length >= 3) {
            home = new ChunkCoordinates(origin[0], origin[1], origin[2]);
            entrance = (origin.length == 4 ? origin[3] : n.getInteger("TGDirection")) & 3;
        }
        falling = n.getDouble("TGFalling");
        if (n.hasKey("TGDirection") && n.getInteger("TGDirection") >= 0) face(n.getInteger("TGDirection"));
        phase = PHASES[n.getInteger("TGPhase") & 3];
        stage = MathHelper.clamp_int(n.getInteger("TGWarningLevel"), 0, 2);
        timer = n.getInteger("TGActionTimer");
        if (n.hasKey("TGWarningTimeRandom")) threshold = n.getInteger("TGWarningTimeRandom");
        steps = n.getInteger("TGSteps");
        hits = n.getInteger("TGDamageCounter");
        struck = n.getBoolean("IsHit");
        hitAge = n.getInteger("TGHitAnimTimer");
        roar = n.getInteger("TGRoarTimer");
        speed = n.getDouble("TGSpeed");
        // Older snapshots could save a guardian invisible after retreating.
        if (n.getInteger("TGHidden") > 0) setInvisible(false);
        if (Config.tunnelGoreBoss != n.hasKey("TGHunt")) {
            phase = Phase.WAITING;
            stage = steps = hits = 0;
            struck = false;
            speed = 0;
        } else if (Config.tunnelGoreBoss) hunt.read(n);
        dataWatcher.updateObject(START, (int) worldObj.getTotalWorldTime() - n.getInteger("TGAnimationAge"));
        dataWatcher.updateObject(HIT, (int) worldObj.getTotalWorldTime() - hitAge);
        sync();
    }
}
