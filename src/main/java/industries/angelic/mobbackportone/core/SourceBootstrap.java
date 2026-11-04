package industries.angelic.mobbackportone.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

import net.minecraft.launchwrapper.Launch;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.relauncher.IFMLCallHook;
import industries.angelic.mobbackportone.source.SourceArtifact;

/**
 * Runs as the coremod's setup hook, before FML looks for mods. Finds the downloaded Skarrier Mobs jar, checks it,
 * converts it into the cache jar if that's missing, moves it out of the mods folder and puts the cache jar on the
 * classpath. Any failure leaves the content off instead of stopping the game.
 */
public class SourceBootstrap implements IFMLCallHook {

    public enum Status {
        /** First launch, or the download failed: SloppyDepLoader fetches it during pre-init. */
        NOT_DOWNLOADED,
        /** The file didn't match the pinned SHA-256 and was deleted, so it gets downloaded again. */
        WRONG_HASH,
        /** Converting or loading failed, see the log. */
        FAILED,
        READY
    }

    static final Logger LOG = LogManager.getLogger("mobbackportone");

    private static volatile Status status = Status.NOT_DOWNLOADED;
    private static volatile File cacheJar;

    private File minecraftDir;

    public static Status getStatus() {
        return status;
    }

    /** The converted jar on the classpath, or null unless {@link Status#READY}. */
    public static File getCacheJar() {
        return cacheJar;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        minecraftDir = (File) data.get("mcLocation");
    }

    @Override
    public Void call() {
        try {
            prepare();
        } catch (Throwable t) {
            status = Status.FAILED;
            LOG.error("Couldn't prepare Skarrier Mobs {}, so its content stays off", SourceArtifact.VERSION, t);
        }
        return null;
    }

    private void prepare() throws Exception {
        File home = new File(minecraftDir, "mobbackportone");
        File sourceDir = new File(home, "source");
        File cacheDir = new File(home, "cache");

        File source = findSource(sourceDir);
        if (source == null) {
            LOG.info(
                "Skarrier Mobs {} isn't downloaded yet. It downloads during this launch; restart the game afterwards",
                SourceArtifact.VERSION);
            return;
        }

        String hash = sha256(source);
        if (!hash.equalsIgnoreCase(SourceArtifact.SHA256)) {
            status = Status.WRONG_HASH;
            LOG.error(
                "{} has SHA-256 {}, expected {}. Deleting it so it downloads again",
                source,
                hash,
                SourceArtifact.SHA256);
            if (!source.delete()) source.deleteOnExit();
            return;
        }

        File cache = new File(
            cacheDir,
            "converted-" + SourceArtifact.VERSION
                + "-"
                + hash.substring(0, 12)
                + "-"
                + ConverterLauncher.fingerprint()
                + ".jar");
        if (!cache.isFile()) {
            LOG.info("Converting Skarrier Mobs {} for 1.7.10 into {}", SourceArtifact.VERSION, cache);
            File partial = new File(cacheDir, cache.getName() + ".tmp");
            ConverterLauncher.convert(source, partial, minecraftDir, home);
            Files.move(partial.toPath(), cache.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        deleteOtherCaches(cacheDir, cache);

        if (!source.getParentFile()
            .equals(sourceDir)) {
            if (!sourceDir.isDirectory() && !sourceDir.mkdirs()) throw new IOException("Couldn't create " + sourceDir);
            // Out of the mods folder, so FML doesn't scan a jar it can't use
            Files.move(
                source.toPath(),
                new File(sourceDir, source.getName()).toPath(),
                StandardCopyOption.REPLACE_EXISTING);
        }

        Launch.classLoader.addURL(
            cache.toURI()
                .toURL());
        cacheJar = cache;
        status = Status.READY;
    }

    private File findSource(File sourceDir) {
        File[] candidates = { new File(sourceDir, SourceArtifact.FILE_NAME),
            new File(minecraftDir, "mods/1.7.10/" + SourceArtifact.FILE_NAME),
            new File(minecraftDir, "mods/" + SourceArtifact.FILE_NAME) };
        for (File candidate : candidates) {
            if (candidate.isFile()) return candidate;
        }
        return null;
    }

    private static void deleteOtherCaches(File cacheDir, File keep) {
        File[] files = cacheDir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (!file.equals(keep) && file.isFile() && !file.delete()) file.deleteOnExit();
        }
    }

    static String sha256(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            return sha256(in);
        }
    }

    static String sha256(InputStream in) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) digest.update(buffer, 0, read);
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) hex.append(String.format("%02x", b));
        return hex.toString();
    }
}
