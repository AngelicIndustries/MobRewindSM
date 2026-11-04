package industries.angelic.mobbackportone.bridge.runtime;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import industries.angelic.mobbackportone.MobBackportOne;
import industries.angelic.mobbackportone.core.SourceBootstrap;

/** Reads JSON from the converted jar directly, which also works on a dedicated server. */
public final class ConvertedData {

    private ConvertedData() {}

    /** The JSON at the path, or null when the jar has no such file. */
    public static JsonElement json(String path) {
        try (ZipFile zip = new ZipFile(SourceBootstrap.getCacheJar())) {
            ZipEntry entry = zip.getEntry(path);
            if (entry == null) return null;
            try (Reader reader = new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8)) {
                return new JsonParser().parse(reader);
            }
        } catch (IOException | RuntimeException e) {
            MobBackportOne.LOG.error("Couldn't read {} from the converted jar", path, e);
            return null;
        }
    }
}
