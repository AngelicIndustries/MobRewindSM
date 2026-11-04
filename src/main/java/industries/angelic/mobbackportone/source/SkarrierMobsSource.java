package industries.angelic.mobbackportone.source;

import java.util.regex.Pattern;

import industries.angelic.mobbackportone.MobBackportOne;
import makamys.mclib.sloppydeploader.SloppyDepLoaderAPI;
import makamys.mclib.sloppydeploader.SloppyDependency;

/** Where the original mod comes from, and what the converted copy looks like on the classpath. */
public final class SkarrierMobsSource {

    public static final String GENERATED_PACKAGE = MobBackportOne.MODGROUP + "." + MobBackportOne.MODID + ".generated";
    /** On the classpath once the converted jar is loaded. */
    public static final String MARKER_CLASS = GENERATED_PACKAGE + ".SkarrierMobsMod";

    private SkarrierMobsSource() {}

    /**
     * Has SloppyDepLoader download the pinned release into mods/1.7.10 during pre-init, unless the converted jar is
     * already loaded. Call during construction, before {@code MCLib.init()}.
     */
    public static void registerDownload() {
        // SloppyDepLoader reads the name and version from the file name, and would take 1.20.1 as the version
        String fileNamePattern = "(skarrier_mobs)-([\\d.]+)-forge-" + Pattern.quote(SourceArtifact.MINECRAFT_VERSION)
            + "\\.jar";
        SloppyDepLoaderAPI.addDependenciesForMod(
            MobBackportOne.MODID,
            new SloppyDependency(
                SourceArtifact.DOWNLOAD_BASE_URL,
                SourceArtifact.FILE_NAME,
                MARKER_CLASS,
                null,
                fileNamePattern));
    }
}
