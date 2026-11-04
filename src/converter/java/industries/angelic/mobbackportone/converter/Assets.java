package industries.angelic.mobbackportone.converter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Copies resources into our namespace and converts what 1.7.10 reads differently. */
final class Assets {

    private static final Pattern LANG_JSON = Pattern
        .compile("assets/" + Namespaces.TARGET_NAMESPACE + "/lang/([a-z]+)_([a-z]+)\\.json");

    private Assets() {}

    /** @return how many files were written */
    static int convert(Map<String, byte[]> entries, Map<String, byte[]> out) throws IOException {
        int written = 0;
        for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
            String name = entry.getKey();
            if (name.endsWith(".class") || skip(name)) continue;

            String path = Namespaces.mapText(name);
            byte[] content = isText(path) ? mapText(entry.getValue()) : entry.getValue();
            out.put(path, content);
            written++;

            Matcher lang = LANG_JSON.matcher(path);
            if (lang.matches()) {
                String locale = lang.group(1) + "_"
                    + lang.group(2)
                        .toUpperCase(Locale.ROOT);
                out.put("assets/" + Namespaces.TARGET_NAMESPACE + "/lang/" + locale + ".lang", toLang(content));
                written++;
            }
        }
        return written;
    }

    /** The original's mod metadata and logo, which mustn't show up as ours. */
    private static boolean skip(String name) {
        return name.startsWith("META-INF/") || name.equals("pack.mcmeta") || name.equals("logo.png");
    }

    private static boolean isText(String path) {
        return path.endsWith(".json") || path.endsWith(".mcmeta") || path.endsWith(".txt");
    }

    private static byte[] mapText(byte[] content) {
        return Namespaces.mapText(new String(content, StandardCharsets.UTF_8))
            .getBytes(StandardCharsets.UTF_8);
    }

    /** 1.7.10 reads {@code key=value} lines, one per entry. */
    private static byte[] toLang(byte[] json) throws IOException {
        StringBuilder lang = new StringBuilder();
        for (Map.Entry<String, String> entry : FlatJson.parseObject(new String(json, StandardCharsets.UTF_8))
            .entrySet()) {
            lang.append(entry.getKey())
                .append('=')
                .append(
                    entry.getValue()
                        .replace("\r", "")
                        .replace("\n", "\\n"))
                .append('\n');
        }
        return lang.toString()
            .getBytes(StandardCharsets.UTF_8);
    }
}
