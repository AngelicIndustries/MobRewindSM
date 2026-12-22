package industries.angelic.mobrewindsm.common.gore;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import industries.angelic.mobrewindsm.Config;

/** Server-side pursuit for the optional damageable encounter. */
final class GoreHunt {

    private static final int MIN_RETREAT = 16, SAFE_DISTANCE = 32, MAX_RETREAT_TICKS = 60;

    private final TunnelGore mob;
    private EntityPlayer target;
    private String savedTarget;
    private ForgeDirection travel = ForgeDirection.UNKNOWN;
    private int calls, delay, stalled, distantHits, lost, contact, moving;
    private double speed, best = Double.MAX_VALUE, retreat;
    private boolean leavingChamber;

    GoreHunt(TunnelGore mob) {
        this.mob = mob;
    }

    private boolean valid(EntityPlayer player) {
        return player != null && player.worldObj == mob.worldObj
            && player.isEntityAlive()
            && mob.getDistanceSqToEntity(player) <= 144 * 144;
    }

    void attacked(EntityPlayer player) {
        if (mob.phase() == TunnelGore.Phase.RETRACTING) return;
        if (mob.getDistanceSqToEntity(player) > 64) distantHits++;
        if (!valid(target) || mob.getDistanceSqToEntity(player) < mob.getDistanceSqToEntity(target)) target = player;
    }

    private EntityPlayer detect() {
        EntityPlayer nearest = null;
        double distance = Double.MAX_VALUE;
        for (Object obj : mob.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) obj;
            if (!valid(player)) continue;
            double d = mob.getDistanceSqToEntity(player);
            if (d < distance && (d <= 24 * 24 || mob.insideTunnel(player, 5))) {
                nearest = player;
                distance = d;
            }
        }
        return nearest;
    }

    void tick() {
        if (savedTarget != null) {
            for (Object obj : mob.worldObj.playerEntities) {
                EntityPlayer p = (EntityPlayer) obj;
                if (savedTarget.equals(
                    p.getUniqueID()
                        .toString()))
                    target = p;
            }
            savedTarget = null;
        }
        if (mob.phase() == TunnelGore.Phase.RETRACTING) {
            retreatTick();
            return;
        }
        if (mob.phase() == TunnelGore.Phase.RESET) {
            if (--delay <= 0) {
                if (valid(target)) {
                    // Recovery between bites does not count as a new detection.
                    travel = ForgeDirection.UNKNOWN;
                    contact = stalled = distantHits = 0;
                    best = Double.MAX_VALUE;
                    mob.enter(TunnelGore.Phase.CHARGING);
                    GoreSounds.bossCall(mob, target, 3);
                } else reset();
            }
            return;
        }
        // The rest timer runs even if the player leaves before the next warning.
        if (mob.phase() == TunnelGore.Phase.WAITING && calls == 0 && delay > 0 && --delay > 0) return;
        if (!valid(target)) target = detect();
        if (target == null) {
            if (mob.phase() == TunnelGore.Phase.CHARGING) {
                if (++lost >= 40) escape();
            } else if (calls > 0) reset();
            return;
        }
        lost = 0;
        if (mob.phase() == TunnelGore.Phase.WAITING) {
            if (calls > 0 && delay > 0 && --delay > 0) return;
            if (calls < Config.tunnelGoreWarnings) {
                int level = Math.min(++calls, 2);
                mob.announce(level);
                delay = GoreSounds.bossCall(mob, target, level);
                if (calls == Config.tunnelGoreWarnings) delay += Config.tunnelGoreChargeDelay;
                return;
            }
            leavingChamber = mob.home != null && GoreTerrain.tangledFloor(mob);
            mob.announce(2);
            mob.enter(TunnelGore.Phase.CHARGING);
            GoreSounds.bossCall(mob, target, 3);
        }
        double distance = mob.getDistanceToEntity(target);
        if (distance < best - 1) {
            best = distance;
            stalled = 0;
            if (distance < 8) distantHits = 0;
        } else stalled++;
        if (stalled >= 80 || distantHits >= 4 && stalled >= 20) {
            escape();
            return;
        }
        double dx = Math.floor(target.posX) + .5 - mob.posX;
        double dy = Math.floor(target.boundingBox.minY) - mob.posY;
        double dz = Math.floor(target.posZ) + .5 - mob.posZ;
        if (Math.abs(dx) <= 3 && Math.abs(dz) <= 3 && dy >= -1 && dy <= 4) {
            if (++contact >= 12) {
                mob.enter(TunnelGore.Phase.RESET);
                delay = 30;
            }
            return;
        }
        contact = 0;
        chooseDirection(dx, dy, dz);
    }

    private void chooseDirection(double dx, double dy, double dz) {
        // Clear the entire shell, including the rear half of the body, before turning.
        if (leavingChamber && mob.home != null) {
            ForgeDirection out = TunnelGore.direction(mob.entrance);
            double fromEntrance = projection(out, mob.posX - mob.home.posX - .5, 0, mob.posZ - mob.home.posZ - .5);
            if (fromEntrance < 9 && possible(out)) {
                travel = out;
                return;
            }
        }
        leavingChamber = false;
        // Follow one axis to the target block, then turn to keep each bore five blocks wide.
        if (travel != ForgeDirection.UNKNOWN && projection(travel, dx, dy, dz) > .05 && possible(travel)) return;
        ForgeDirection next = ForgeDirection.UNKNOWN;
        double largest = .05;
        for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS) {
            double remaining = projection(d, dx, dy, dz);
            if (remaining > largest && possible(d)) {
                largest = remaining;
                next = d;
            }
        }
        travel = next;
    }

    private boolean possible(ForgeDirection d) {
        return (d != ForgeDirection.UP || GoreTerrain.canClimb(mob)) && GoreTerrain.bore(mob, d, 1, false);
    }

    private static double projection(ForgeDirection d, double x, double y, double z) {
        return x * d.offsetX + y * d.offsetY + z * d.offsetZ;
    }

    void move() {
        boolean fleeing = mob.phase() == TunnelGore.Phase.RETRACTING;
        if (travel == ForgeDirection.UNKNOWN
            || !fleeing && (mob.phase() != TunnelGore.Phase.CHARGING || target == null || contact > 0)) {
            speed = 0;
            return;
        }
        if (travel == ForgeDirection.UP && !GoreTerrain.canClimb(mob)) {
            travel = ForgeDirection.UNKNOWN;
            return;
        }
        speed = Math.min(1, speed + .09);
        double step = speed;
        if (!fleeing) {
            double gap = projection(
                travel,
                Math.floor(target.posX) + .5 - mob.posX,
                Math.floor(target.boundingBox.minY) - mob.posY,
                Math.floor(target.posZ) + .5 - mob.posZ);
            if (gap > .05) step = Math.min(step, gap);
        }
        if (!GoreTerrain.bore(mob, travel, step, true)) {
            travel = ForgeDirection.UNKNOWN;
            speed = 0;
            return;
        }
        mob.aim(travel);
        double x = mob.posX, y = mob.posY, z = mob.posZ;
        mob.moveEntity(step * travel.offsetX, step * travel.offsetY, step * travel.offsetZ);
        double moved = projection(travel, mob.posX - x, mob.posY - y, mob.posZ - z);
        if (moved < .001) {
            travel = ForgeDirection.UNKNOWN;
            speed = 0;
        } else {
            if (fleeing) retreat += moved;
            GoreSounds.rumble(mob, ++moving % 30 == 0);
        }
    }

    private void escape() {
        mob.enter(TunnelGore.Phase.RETRACTING);
        mob.playSound(GoreSounds.HIT, 1, .8F);
        retreat = 0;
        stalled = 0;
        chooseExit();
    }

    private void retreatTick() {
        boolean inTunnel = travel != ForgeDirection.UNKNOWN && GoreTerrain.sheltered(mob, travel, 0);
        boolean clear = mob.worldObj.getClosestPlayerToEntity(mob, SAFE_DISTANCE) == null;
        // Stay inside a short tunnel instead of running out the far end to gain a few more blocks.
        boolean atEnd = inTunnel && retreat >= 7
            && (!GoreTerrain.sheltered(mob, travel, 1) || !GoreTerrain.bore(mob, travel, 1, false));
        if (++stalled >= MAX_RETREAT_TICKS || atEnd || inTunnel && retreat >= MIN_RETREAT && clear) {
            EntityPlayer pursued = target;
            ForgeDirection back = travel.getOpposite();
            reset();
            if (valid(pursued)) target = pursued;
            if (back != ForgeDirection.UNKNOWN) mob.aim(back);
            delay = 100 + mob.getRNG()
                .nextInt(101);
            return;
        }
        if (stalled % 10 == 0 && !inTunnel) chooseExit();
    }

    private void chooseExit() {
        double score = -Double.MAX_VALUE;
        ForgeDirection route = ForgeDirection.UNKNOWN;
        for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS) {
            if (!possible(d) || !GoreTerrain.bore(mob, d, 7, false)) continue;
            double away = valid(target)
                ? projection(d, mob.posX - target.posX, mob.posY - target.posY, mob.posZ - target.posZ)
                : 0;
            // Prefer a passage that already exists. Never run back through the attacker for cover.
            if (away < -3) continue;
            double rank = away;
            if (GoreTerrain.sheltered(mob, d, 7)) {
                rank += 500;
                if (mob.worldObj.func_147461_a(mob.boundingBox.addCoord(7 * d.offsetX, 7 * d.offsetY, 7 * d.offsetZ))
                    .isEmpty()) rank += 200;
            }
            if (rank > score) {
                score = rank;
                route = d;
            }
        }
        travel = route;
    }

    private void reset() {
        target = null;
        calls = delay = stalled = distantHits = lost = contact = moving = 0;
        best = Double.MAX_VALUE;
        speed = retreat = 0;
        travel = ForgeDirection.UNKNOWN;
        mob.aim(mob.forward());
        mob.announce(0);
        mob.enter(TunnelGore.Phase.WAITING);
    }

    void write(NBTTagCompound tag) {
        if (target != null) tag.setString(
            "TGTarget",
            target.getUniqueID()
                .toString());
        tag.setBoolean("TGLeaving", leavingChamber);
        tag.setInteger("TGContact", contact);
        tag.setInteger("TGLost", lost);
        tag.setInteger("TGHunt", travel.ordinal());
        tag.setInteger("TGCalls", calls);
        tag.setInteger("TGDelay", delay);
        tag.setInteger("TGStalled", stalled);
        tag.setInteger("TGDistantHits", distantHits);
        tag.setDouble("TGRetreat", retreat);
        tag.setDouble("TGPursuitSpeed", speed);
        tag.setDouble("TGBestDistance", best);
    }

    void read(NBTTagCompound tag) {
        if (tag.hasKey("TGTarget")) savedTarget = tag.getString("TGTarget");
        leavingChamber = tag.getBoolean("TGLeaving");
        contact = tag.getInteger("TGContact");
        lost = tag.getInteger("TGLost");
        travel = ForgeDirection.getOrientation(tag.getInteger("TGHunt"));
        if (travel != ForgeDirection.UNKNOWN) mob.aim(travel);
        calls = tag.getInteger("TGCalls");
        delay = tag.getInteger("TGDelay");
        stalled = tag.getInteger("TGStalled");
        distantHits = tag.getInteger("TGDistantHits");
        retreat = tag.getDouble("TGRetreat");
        speed = tag.getDouble("TGPursuitSpeed");
        best = tag.getDouble("TGBestDistance");
    }
}
