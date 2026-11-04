package industries.angelic.mobbackportone.converter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.AfterClass;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.util.CheckClassAdapter;

/** Converts the real Skarrier Mobs jar. Skipped when no copy is available, as in CI. */
public class ConverterTest {

    private static File converted;
    private static Map<String, byte[]> entries;

    @BeforeClass
    public static void convert() throws Exception {
        String jar = System.getProperty("mobbackportone.skarrierJar", "");
        Assume.assumeTrue("No Skarrier Mobs jar to convert", !jar.isEmpty() && new File(jar).isFile());

        List<File> api = new ArrayList<>();
        for (String path : System.getProperty("mobbackportone.jvmdgApi", "")
            .split(File.pathSeparator)) {
            if (!path.isEmpty()) api.add(new File(path));
        }
        List<String> index = java.nio.file.Files
            .readAllLines(new File(System.getProperty("mobbackportone.bridgeIndex")).toPath(), StandardCharsets.UTF_8);
        converted = File.createTempFile("mobbackportone-cache", ".jar");
        Converter.convert(new File(jar), converted, api, index, message -> {});
        entries = Converter.readJar(converted);
        String report = System.getProperty("mobbackportone.coverageReport", "");
        if (!report.isEmpty()) java.nio.file.Files.write(new File(report).toPath(), entries.get(Converter.COVERAGE));
    }

    @AfterClass
    public static void cleanUp() {
        if (converted != null && !converted.delete()) converted.deleteOnExit();
    }

    @Test
    public void classesAreJava8() {
        for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
            if (!entry.getKey()
                .endsWith(".class")) continue;
            byte[] bytes = entry.getValue();
            assertTrue(entry.getKey(), (((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF)) <= 52);
        }
    }

    @Test
    public void classesAreWellFormed() {
        for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
            if (!entry.getKey()
                .endsWith(".class")) continue;
            new ClassReader(entry.getValue()).accept(new CheckClassAdapter(new ClassWriter(0), false), 0);
        }
    }

    @Test
    public void nothingPointsAtTheOriginal() {
        for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
            String name = entry.getKey();
            assertFalse(name, name.contains("skarrier") || name.startsWith("net/mcreator/"));
            if (name.endsWith(".png") || name.endsWith(".ogg") || name.endsWith(".nbt")) continue;
            String content = new String(entry.getValue(), StandardCharsets.ISO_8859_1);
            assertFalse(name, content.contains("skarrier_mobs") || content.contains("net/mcreator/skarriermobs"));
        }
    }

    @Test
    public void noJava9StringConcatenation() {
        for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
            if (!entry.getKey()
                .endsWith(".class")) continue;
            String content = new String(entry.getValue(), StandardCharsets.ISO_8859_1);
            assertFalse(entry.getKey(), content.contains("java/lang/invoke/StringConcatFactory"));
        }
    }

    @Test
    public void modClassMoved() {
        assertTrue(entries.containsKey("industries/angelic/mobbackportone/generated/SkarrierMobsMod.class"));
    }

    @Test
    public void langConverted() {
        byte[] lang = entries.get("assets/mobbackportone/lang/en_US.lang");
        assertTrue("en_US.lang missing", lang != null);
        String text = new String(lang, StandardCharsets.UTF_8);
        assertTrue(text.contains("entity.mobbackportone.gorger=Gorger\n"));
        assertTrue(text.contains("entity.mobbackportone.gorger.name=Gorger\n"));
        assertTrue(text.contains("item.mobbackportone.raw_slither.name=Raw Slither\n"));
        assertFalse(text.contains("item.mobbackportone.raw_slither=Raw Slither\n"));
        assertEquals(-1, text.indexOf('\r'));
    }

    @Test
    public void coverageReported() {
        assertTrue(entries.containsKey(Converter.COVERAGE));
    }

    @Test
    public void originalMetadataDropped() {
        assertFalse(entries.containsKey("META-INF/mods.toml"));
        assertFalse(entries.containsKey("logo.png"));
        assertTrue(entries.containsKey("pack.mcmeta"));
    }
}
