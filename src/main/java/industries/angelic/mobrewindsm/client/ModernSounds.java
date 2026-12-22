package industries.angelic.mobrewindsm.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindsm.common.ModernSound;
import makamys.mclib.core.MCLib;
import makamys.mclib.ext.assetdirector.ADConfig;
import makamys.mclib.ext.assetdirector.AssetDirectorAPI;

public final class ModernSounds {

    private final Map<ResourceLocation, ResourceLocation> fallbacks = new HashMap<>();

    /** Register before MCLib collects all mods' requests at pre-init. */
    public ModernSounds() {
        MCLib.init();
        ADConfig config = new ADConfig();
        config.addJar(ModernFrame.VERSION);
        for (ModernSound sound : ModernSound.values()) {
            config.addSoundEvent(ModernSound.VERSION, sound.event, sound.category);
            fallbacks.put(new ResourceLocation(sound.id), new ResourceLocation(sound.fallback));
        }
        AssetDirectorAPI.register(config);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onMissingSound(PlaySoundEvent17 event) {
        ISound sound = event.sound;
        if (event.category != null || sound == null || event.result != sound) return;
        ResourceLocation replacement = fallbacks.get(sound.getPositionedSoundLocation());
        if (replacement == null) return;
        event.result = new PositionedSoundRecord(
            replacement,
            sound.getVolume(),
            sound.getPitch(),
            sound.getXPosF(),
            sound.getYPosF(),
            sound.getZPosF());
    }
}
