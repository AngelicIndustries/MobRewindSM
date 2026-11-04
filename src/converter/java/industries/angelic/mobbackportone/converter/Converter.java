package industries.angelic.mobbackportone.converter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.instrument.IllegalClassFormatException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;

import xyz.wagyourtail.jvmdg.ClassDowngrader;
import xyz.wagyourtail.jvmdg.cli.Flags;
import xyz.wagyourtail.jvmdg.logging.Logger;

/**
 * Turns the downloaded Skarrier Mobs jar into the cache jar the game loads: Java 8 bytecode under our package and
 * namespace, with assets converted for 1.7.10. Runs in its own classloader, so only JDK types cross its boundary.
 */
public final class Converter {

    /** Where the cache jar lists what the bridge doesn't cover yet. */
    public static final String COVERAGE = "META-INF/mobbackportone/coverage.txt";
    /** Converted Forge event subscribers: class, method, 1.20 event type and bus per line. */
    public static final String SUBSCRIBERS = "META-INF/mobbackportone/subscribers.txt";

    private Converter() {}

    /**
     * @param source      the downloaded jar
     * @param target      where to write the cache jar
     * @param apiJars     JvmDowngrader's API stubs, the same ones the game has on its classpath
     * @param bridgeIndex the lines of the mod's bridge index
     * @param log         receives progress messages
     * @return a one-line summary
     */
    public static String convert(File source, File target, List<File> apiJars, List<String> bridgeIndex,
        Consumer<String> log) throws IOException {
        long start = System.currentTimeMillis();
        Map<String, byte[]> entries = readJar(source);
        Map<String, byte[]> classes = new HashMap<>();
        for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
            if (entry.getKey()
                .endsWith(".class")) {
                String name = entry.getKey();
                classes.put(name.substring(0, name.length() - ".class".length()), entry.getValue());
            }
        }

        Map<String, byte[]> renamed = new TreeMap<>();
        downgradeAndRename(classes, apiJars, renamed);
        Bridging.Result bridged = Bridging.bridge(renamed, BridgeIndex.parse(bridgeIndex));

        Map<String, byte[]> out = new TreeMap<>();
        for (Map.Entry<String, byte[]> entry : bridged.classes.entrySet()) {
            out.put(entry.getKey() + ".class", entry.getValue());
        }
        out.put(COVERAGE, bridged.coverage.getBytes(StandardCharsets.UTF_8));
        out.put(SUBSCRIBERS, bridged.subscribers.getBytes(StandardCharsets.UTF_8));
        log.accept(
            bridged.coverage.substring(0, bridged.coverage.indexOf("\n\n"))
                .replace('\n', ' ')
                .replace("# ", ""));
        int assets = Assets.convert(entries, out);
        out.put("pack.mcmeta", packMcmeta());
        checkClassVersions(out);
        writeJar(target, out);

        return "Converted " + classes
            .size() + " classes and " + assets + " assets in " + (System.currentTimeMillis() - start) + " ms";
    }

    private static void downgradeAndRename(Map<String, byte[]> classes, List<File> apiJars, Map<String, byte[]> out)
        throws IOException {
        Flags flags = new Flags();
        flags.classVersion = Opcodes.V1_8;
        flags.api = new ArrayList<>(apiJars);
        flags.allowMaven = false;
        flags.logAnsiColors = false;
        // It can't see Minecraft or GeckoLib and reports every lookup of them, which is expected here
        flags.logLevel = Logger.Level.FATAL;

        Namespaces remapper = new Namespaces();
        try (ClassDowngrader downgrader = ClassDowngrader.downgradeTo(flags)) {
            for (Map.Entry<String, byte[]> entry : classes.entrySet()) {
                Map<String, byte[]> downgraded = downgrader
                    .downgrade(new AtomicReference<>(entry.getKey()), entry.getValue(), false, classes::get);
                if (downgraded == null) downgraded = Collections.singletonMap(entry.getKey(), entry.getValue());
                for (Map.Entry<String, byte[]> result : downgraded.entrySet()) {
                    out.put(remapper.map(result.getKey()), rename(result.getValue(), remapper));
                }
            }
        } catch (IllegalClassFormatException e) {
            throw new IOException("JvmDowngrader couldn't downgrade a class", e);
        }
    }

    private static byte[] rename(byte[] bytes, Namespaces remapper) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(0);
        reader.accept(new ClassRemapper(writer, remapper), 0);
        return writer.toByteArray();
    }

    private static void checkClassVersions(Map<String, byte[]> out) throws IOException {
        for (Map.Entry<String, byte[]> entry : out.entrySet()) {
            if (!entry.getKey()
                .endsWith(".class")) continue;
            byte[] bytes = entry.getValue();
            int major = ((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF);
            if (major > Opcodes.V1_8) {
                throw new IOException(entry.getKey() + " is still class version " + major + " after downgrading");
            }
        }
    }

    private static byte[] packMcmeta() {
        return ("{\"pack\":{\"pack_format\":1,\"description\":\"Skarrier Mobs, converted by Mob Backport 1\"}}\n")
            .getBytes(StandardCharsets.UTF_8);
    }

    static Map<String, byte[]> readJar(File file) throws IOException {
        Map<String, byte[]> entries = new TreeMap<>();
        try (ZipFile zip = new ZipFile(file)) {
            Enumeration<? extends ZipEntry> it = zip.entries();
            while (it.hasMoreElements()) {
                ZipEntry entry = it.nextElement();
                if (entry.isDirectory()) continue;
                try (InputStream in = zip.getInputStream(entry)) {
                    entries.put(entry.getName(), readAll(in));
                }
            }
        }
        return entries;
    }

    private static void writeJar(File target, Map<String, byte[]> entries) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("Couldn't create " + parent);
        }
        try (OutputStream file = new FileOutputStream(target); ZipOutputStream zip = new ZipOutputStream(file)) {
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue());
                zip.closeEntry();
            }
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = in.read(chunk)) != -1) buffer.write(chunk, 0, read);
        return buffer.toByteArray();
    }
}
