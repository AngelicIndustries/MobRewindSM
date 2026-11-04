package industries.angelic.mobbackportone.converter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reads a JSON object whose values are all strings, like a lang file. The converter has no JSON library. */
final class FlatJson {

    private final String text;
    private int pos;

    private FlatJson(String text) {
        this.text = text;
    }

    static Map<String, String> parseObject(String text) throws IOException {
        FlatJson json = new FlatJson(text);
        Map<String, String> values = new LinkedHashMap<>();
        json.skipWhitespace();
        json.expect('{');
        json.skipWhitespace();
        if (json.peek() == '}') return values;
        while (true) {
            json.skipWhitespace();
            String key = json.readString();
            json.skipWhitespace();
            json.expect(':');
            json.skipWhitespace();
            values.put(key, json.readString());
            json.skipWhitespace();
            char next = json.next();
            if (next == '}') return values;
            if (next != ',') throw json.error("expected ',' or '}'");
        }
    }

    private String readString() throws IOException {
        expect('"');
        StringBuilder value = new StringBuilder();
        while (true) {
            char c = next();
            if (c == '"') return value.toString();
            if (c != '\\') {
                value.append(c);
                continue;
            }
            char escaped = next();
            switch (escaped) {
                case 'n':
                    value.append('\n');
                    break;
                case 't':
                    value.append('\t');
                    break;
                case 'r':
                    value.append('\r');
                    break;
                case 'b':
                    value.append('\b');
                    break;
                case 'f':
                    value.append('\f');
                    break;
                case 'u':
                    if (pos + 4 > text.length()) throw error("short \\u escape");
                    value.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                    pos += 4;
                    break;
                default:
                    value.append(escaped);
            }
        }
    }

    private void skipWhitespace() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) pos++;
    }

    private char peek() throws IOException {
        if (pos >= text.length()) throw error("unexpected end");
        return text.charAt(pos);
    }

    private char next() throws IOException {
        char c = peek();
        pos++;
        return c;
    }

    private void expect(char expected) throws IOException {
        if (next() != expected) throw error("expected '" + expected + "'");
    }

    private IOException error(String message) {
        return new IOException("Invalid lang JSON at " + pos + ": " + message);
    }
}
