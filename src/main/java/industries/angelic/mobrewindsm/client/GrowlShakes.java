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
        if (!ModernSound.DOMAIN.equals(id.getResourceDomain())) return;
        String path = id.getResourcePath();
        boolean roar = ModernSound.RAVAGER_ROAR.event.equals(path);
        if (!roar && !ModernSound.RAVAGER_AMBIENT.event.equals(path)) return;
        SoundShakeCache rules = AnExtraTouch.vic == null ? null : AnExtraTouch.vic.soundShakes;
        if (rules != null && (rules.getSoundShake(id.toString()) != null || rules.getSoundShake(path) != null)) return;
        ScreenShakeManager.Slot shake = ScreenShakeManager.createDirect();
        shake.position.set(sound.getXPosF(), sound.getYPosF(), sound.getZPosF());
        shake.trauma = (roar ? .15F : .08F) * sound.getVolume();
        shake.radius = roar ? 32 : 20;
        shake.lengthInSeconds = roar ? 1.6F : 1F;
        shake.frequency = roar ? 1.25F : .85F;
    }
}
