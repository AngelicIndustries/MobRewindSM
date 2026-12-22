package industries.angelic.mobrewindsm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import industries.angelic.anextratouch.Config;
import industries.angelic.anextratouch.handlers.client.camera.DecoupledCameraHandler;
import industries.angelic.mobrewindsm.common.wild.Quake;

public final class QuakeCamera {

    // After AET transforms movement, before vanilla sends the mounted look and input packets.
    @SubscribeEvent
    public void steer(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.side.isClient()) return;
        EntityPlayer player = event.player;
        Minecraft mc = Minecraft.getMinecraft();
        if (player != mc.thePlayer || mc.currentScreen != null
            || !(player.ridingEntity instanceof Quake quake)
            || !quake.canBeSteered()
            || !DecoupledCameraHandler.isActive()) return;

        float side = player.moveStrafing, forward = player.moveForward;
        float speed = MathHelper.sqrt_float(side * side + forward * forward);
        if (speed == 0) return;
        // The server discards individual axes outside [-1, 1] after a diagonal is rotated.
        if (speed > 1) {
            player.moveStrafing /= speed;
            player.moveForward /= speed;
        }
        // Older AET builds rotate the input but only turn riders on horses. Keep the same
        // world direction as the rider turns, and leave AET's own turns and aim locks alone.
        if (player.rotationYaw != player.prevRotationYaw || DecoupledCameraHandler.isFreeLooking()
            || DecoupledCameraHandler.isAiming()
            || DecoupledCameraHandler.isAimFirstPerson()
            || DecoupledCameraHandler.isTurningLocked()) return;
        float angle = MathHelper.wrapAngleTo180_float((float) Math.toDegrees(Math.atan2(-side, forward)));
        float turn = angle * Config.decoupledCameraPlayerTurnSpeed;
        player.rotationYaw += turn;
        float remaining = (float) Math.toRadians(angle - turn);
        speed = Math.min(1, speed);
        player.moveStrafing = -MathHelper.sin(remaining) * speed;
        player.moveForward = MathHelper.cos(remaining) * speed;
    }
}
