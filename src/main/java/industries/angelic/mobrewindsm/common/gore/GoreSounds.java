package industries.angelic.mobrewindsm.common.gore;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import industries.angelic.mobrewindsm.common.ModernSound;

public final class GoreSounds {

    public static final String FIRST = "mobrewindsm:devourer_warning1", SECOND = "mobrewindsm:devourer_warning2",
        CHARGE = "mobrewindsm:devourer_charging", HIT = "mobrewindsm:devourer_charge_roars";
    private static final String[] WARNING = { FIRST, SECOND, CHARGE };
    private static final float[] VOLUME = { .3F, .8F, 1.4F }, TWINKLE = { .3F, .7F, 1 };

    private GoreSounds() {}

    // Long tunnels can extend well beyond vanilla's sound packet range.
    private static void local(EntityPlayer player, String id, float volume, float pitch) {
        if (player instanceof EntityPlayerMP mp && mp.playerNetServerHandler != null) mp.playerNetServerHandler
            .sendPacket(new S29PacketSoundEffect(id, player.posX, player.posY, player.posZ, volume, pitch));
    }

    // Pick the clip on the server so every listener hears the same cue before movement begins.
    static int bossCall(TunnelGore gore, EntityPlayer target, int level) {
        boolean second = gore.getRNG()
            .nextBoolean();
        String sound = WARNING[level - 1] + (level == 3 ? "" : second ? "_b" : "_a");
        for (Object obj : gore.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) obj;
            if (player != target && !near(player, gore, 32) && !gore.insideTunnel(player, 4)) continue;
            local(player, sound, VOLUME[level - 1], 1);
            local(player, ModernSound.TWINKLE.id, TWINKLE[level - 1], .1F);
        }
        // Duration in ticks, rounded up from the four 1.1.2 warning clips.
        return level == 1 ? (second ? 130 : 127) : (second ? 190 : 135);
    }

    static void warn(TunnelGore gore, int level) {
        for (Object obj : gore.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) obj;
            if (gore.insideTunnel(player, level == 3 ? 3.5 : 4)) {
                local(player, WARNING[level - 1], VOLUME[level - 1], 1);
                local(player, ModernSound.TWINKLE.id, TWINKLE[level - 1], .1F);
            }
            // Darkness has no vanilla 1.7.10 equivalent. The last warning also applies Blindness.
            if (level == 3 && near(player, gore, 125))
                player.addPotionEffect(new PotionEffect(Potion.blindness.id, 40, 0, true));
        }
    }

    private static boolean near(EntityPlayer player, TunnelGore gore, double radius) {
        return Math.abs(player.posX - gore.posX) <= radius && Math.abs(player.posY - gore.posY) <= radius
            && Math.abs(player.posZ - gore.posZ) <= radius;
    }

    static void rumble(TunnelGore gore, boolean roar) {
        if (roar) gore.playSound(ModernSound.WITHER.id, .8F, .1F);
        for (Object obj : gore.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) obj;
            if (!near(player, gore, 100)) continue;
            if (gore.getRNG()
                .nextDouble() < .2) local(player, ModernSound.EXPLODE.id, .5F, .15F);
            if (near(player, gore, 25) && gore.getRNG()
                .nextDouble() < .25) local(player, ModernSound.EXPLODE.id, .1F, .25F);
            if (near(player, gore, 12.5) && gore.getRNG()
                .nextDouble() < .35) local(player, ModernSound.EXPLODE.id, .35F, .35F);
        }
    }
}
