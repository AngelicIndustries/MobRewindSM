package industries.angelic.mobrewindsm.client;

import net.minecraft.client.audio.ISound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.anextratouch.AnExtraTouch;
import industries.angelic.anextratouch.Config;
import industries.angelic.anextratouch.handlers.client.camera.ScreenShakeManager;
import industries.angelic.anextratouch.varinstances.configcaches.SoundShakeCache;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.gore.GoreSounds;

public final class GrowlShakes {

    // After the pack's own sound rules and before AnExtraTouch applies Sound Physics attenuation.
    @SubscribeEvent(priority = EventPriority.LOW)
    public void play(PlaySoundEvent17 event) {
        if (!Config.cameraOverhaulEnabled || !Config.cameraSoundShakesEnabled
            || event.result == null
            || event.sound == null) return;
        ISound sound = event.result;
        if (sound.getVolume() <= 0) return;
        ResourceLocation id = event.sound.getPositionedSoundLocation();
        String path = id.getResourcePath();
        boolean ravager = ModernSound.DOMAIN.equals(id.getResourceDomain())
            && (ModernSound.DRAGON_ROAR.event.equals(path) || ModernSound.DRAGON_GROWL.event.equals(path)
                || ModernSound.WARDEN_AMBIENT.event.equals(path)
                || ModernSound.RAVAGER_ROAR.event.equals(path)
                || ModernSound.RAVAGER_AMBIENT.event.equals(path));
        boolean scream = ModernSound.DOMAIN.equals(id.getResourceDomain())
            && ModernSound.PHANTOM_DEATH.event.equals(path)
            && sound.getPitch() < .5F;
        boolean thump = ModernSound.DOMAIN.equals(id.getResourceDomain())
            && (ModernSound.DEBRIS.event.equals(path) || ModernSound.BASALT.event.equals(path))
            && sound.getPitch() < .6F;
        boolean tremor = ModernSound.DOMAIN.equals(id.getResourceDomain()) && ModernSound.EXPLODE.event.equals(path)
            && (Math.abs(sound.getPitch() - .65F) < .01F || sound.getPitch() <= .5F && sound.getVolume() > 1);
        if (!tremor && !scream && !thump && !ravager && !"mobrewindsm".equals(id.getResourceDomain())) return;
        SoundShakeCache rules = AnExtraTouch.vic == null ? null : AnExtraTouch.vic.soundShakes;
        if (rules != null && (rules.getSoundShake(id.toString()) != null || rules.getSoundShake(path) != null)) return;
        if (tremor) {
            shake(sound, .25F * sound.getVolume(), 16, .5F, 1.25F);
            return;
        }
        if (scream) {
            shake(sound, .35F, 16, .75F, 1);
            return;
        }
        if (thump) {
            shake(sound, .45F, 24, .65F, 1.25F);
            return;
        }
        if (ravager) {
            boolean roar = ModernSound.RAVAGER_ROAR.event.equals(path);
            shake(
                sound,
                (roar ? .15F : .08F) * sound.getVolume(),
                roar ? 32 : 20,
                roar ? 1.6F : 1F,
                roar ? 1.25F : .85F);
            return;
        }
        switch (id.toString()) {
            case GoreSounds.FIRST, GoreSounds.FIRST + "_a", GoreSounds.FIRST + "_b" -> shake(sound, .16F, 100, 4, 1);
            case GoreSounds.SECOND, GoreSounds.SECOND + "_a", GoreSounds.SECOND + "_b" -> shake(sound, .48F, 100, 5, 1);
            case "mobrewindsm:wretch_roar" -> shake(sound, .52F, 34, 1, 1);
            case "mobrewindsm:wretch_bite" -> shake(sound, .24F, 12, .4F, 1.25F);
            case GoreSounds.CHARGE -> shake(sound, .8F, 125, 6, 1);
            case GoreSounds.HIT -> shake(sound, .32F, 32, 1.5F, 1.25F);
        }
    }

    private static void shake(ISound sound, float intensity, float range, float seconds, float hzScale) {
        ScreenShakeManager.Slot shake = ScreenShakeManager.createDirect();
        shake.position.set(sound.getXPosF(), sound.getYPosF(), sound.getZPosF());
        shake.trauma = intensity;
        shake.radius = range;
        shake.lengthInSeconds = seconds;
        shake.frequency = hzScale;
    }
}
