package industries.angelic.mobbackportone.bridge.runtime;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import industries.angelic.mobbackportone.MobBackportOne;

/** Debug aid: loads and links every converted class and logs the ones that fail, with the reason. */
public final class LinkageCheck {

    private static final String GENERATED = "industries/angelic/mobbackportone/generated/";

    private LinkageCheck() {}

    public static void run(File cacheJar, String... skipPrefixes) {
        List<String> names = new ArrayList<>();
        try (ZipFile zip = new ZipFile(cacheJar)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                String name = entries.nextElement()
                    .getName();
                if (name.startsWith(GENERATED) && name.endsWith(".class") && !name.startsWith(GENERATED + "missing/")) {
                    names.add(
                        name.substring(0, name.length() - ".class".length())
                            .replace('/', '.'));
                }
            }
        } catch (IOException e) {
            MobBackportOne.LOG.error("Couldn't list the converted classes", e);
            return;
        }
        int failed = 0;
        for (String name : names) {
            if (skip(name, skipPrefixes)) continue;
            try {
                Class.forName(name, true, LinkageCheck.class.getClassLoader());
            } catch (Throwable t) {
                failed++;
                Throwable root = t;
                while (root.getCause() != null && root.getCause() != root) root = root.getCause();
                MobBackportOne.LOG.warn(
                    "Linkage: {} -> {}: {}",
                    name,
                    root.getClass()
                        .getSimpleName(),
                    root.getMessage());
            }
        }
        MobBackportOne.LOG.info("Linkage check: {} of {} converted classes failed to load", failed, names.size());
    }

    private static boolean skip(String name, String[] prefixes) {
        for (String prefix : prefixes) {
            if (name.startsWith(prefix)) return true;
        }
        return false;
    }
}
