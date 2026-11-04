package industries.angelic.mobbackportone.core;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.SequenceInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.launchwrapper.Launch;

/**
 * Runs the converter from the nested jars under {@code META-INF/mobbackportone/converter}, in a classloader that only
 * sees the JDK. That keeps its ASM 9 and JvmDowngrader away from FML's ASM 5.
 */
final class ConverterLauncher {

    private static final String ROOT = "/META-INF/mobbackportone/converter/";
    private static final String BRIDGE_INDEX = "/META-INF/mobbackportone/bridge-index.txt";
    private static final String CONVERTER_CLASS = "industries.angelic.mobbackportone.converter.Converter";
    /** A JvmDowngrader stub every API jar has, used to find the jar GTNHLib loaded. */
    private static final String API_STUB = "xyz/wagyourtail/jvmdg/j9/stub/java_base/J_U_List.class";

    private ConverterLauncher() {}

    /** Changes whenever the converter, its libraries or the bridge change, so the cache jar gets rebuilt. */
    static String fingerprint() throws IOException {
        List<InputStream> parts = new ArrayList<>();
        try {
            for (String name : index()) parts.add(resource(name));
            parts.add(absoluteResource(BRIDGE_INDEX));
            return SourceBootstrap.sha256(new SequenceInputStream(Collections.enumeration(parts)))
                .substring(0, 12);
        } finally {
            for (InputStream part : parts) part.close();
        }
    }

    static void convert(File source, File target, File minecraftDir, File home) throws Exception {
        List<File> apiJars = findApiJars(minecraftDir);
        File libDir = new File(home, "tmp/converter-" + System.nanoTime());
        if (!libDir.mkdirs()) throw new IOException("Couldn't create " + libDir);
        try {
            List<URL> urls = new ArrayList<>();
            for (String name : index()) {
                File lib = new File(libDir, name);
                try (InputStream in = resource(name)) {
                    Files.copy(in, lib.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                urls.add(
                    lib.toURI()
                        .toURL());
            }
            try (URLClassLoader loader = new URLClassLoader(urls.toArray(new URL[0]), jdkOnlyParent())) {
                Method convert = Class.forName(CONVERTER_CLASS, true, loader)
                    .getMethod("convert", File.class, File.class, List.class, List.class, Consumer.class);
                Consumer<String> log = SourceBootstrap.LOG::info;
                SourceBootstrap.LOG.info(convert.invoke(null, source, target, apiJars, bridgeIndex(), log));
            } catch (InvocationTargetException e) {
                throw e.getCause() instanceof Exception ? (Exception) e.getCause() : e;
            }
        } finally {
            deleteRecursively(libDir);
        }
    }

    /** The JvmDowngrader API stubs GTNHLib put on the classpath. Converted classes call into them. */
    private static List<File> findApiJars(File minecraftDir) throws IOException {
        URL stub = Launch.classLoader.findResource(API_STUB);
        if (stub != null && "jar".equals(stub.getProtocol())) {
            String path = stub.getPath();
            try {
                return Collections.singletonList(new File(new URI(path.substring(0, path.indexOf("!/")))));
            } catch (URISyntaxException e) {
                throw new IOException("Unexpected location for JvmDowngrader's API stubs: " + stub, e);
            }
        }
        File[] downloaded = new File(minecraftDir, "falsepattern")
            .listFiles((dir, name) -> name.contains("jvmdowngrader-java-api") && name.endsWith(".jar"));
        if (downloaded != null && downloaded.length > 0) {
            List<File> jars = new ArrayList<>();
            Collections.addAll(jars, downloaded);
            return jars;
        }
        throw new FileNotFoundException(
            "JvmDowngrader's API stubs aren't loaded. GTNHLib normally provides them; is it installed?");
    }

    private static List<String> index() throws IOException {
        List<String> names = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(new ByteArrayInputStream(readAll(resource("index.txt"))), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim()
                    .isEmpty()) names.add(line.trim());
            }
        }
        return names;
    }

    private static List<String> bridgeIndex() throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(absoluteResource(BRIDGE_INDEX), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) lines.add(line);
        }
        return lines;
    }

    private static InputStream resource(String name) throws IOException {
        return absoluteResource(ROOT + name);
    }

    private static InputStream absoluteResource(String path) throws IOException {
        InputStream in = ConverterLauncher.class.getResourceAsStream(path);
        if (in == null) throw new FileNotFoundException("Missing converter file " + path);
        return in;
    }

    /** The platform loader on Java 9 and later, the bootstrap loader (null) on Java 8. */
    private static ClassLoader jdkOnlyParent() {
        try {
            return (ClassLoader) ClassLoader.class.getMethod("getPlatformClassLoader")
                .invoke(null);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        try (InputStream input = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) out.write(buffer, 0, read);
            return out.toByteArray();
        }
    }

    private static void deleteRecursively(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteRecursively(child);
        if (!file.delete()) file.deleteOnExit();
    }
}
