package net.notaglitch.solarsim.api.json;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal, pure-Java, zero-dependency JSON parser and serializer for SolarSim mods.
 * Safe for both JVM 17–25 and Android API 21–36 inside the bytecode sandbox.
 */
public final class ModJson {
    private ModJson() {}

    public static Object parse(String json) {
        if (json == null) throw new IllegalArgumentException("JSON input cannot be null");
        Parser p = new Parser(json);
        Object val = p.readValue();
        p.skipWs();
        if (!p.eof()) {
            throw new IllegalArgumentException("Unexpected trailing JSON content at index " + p.pos);
        }
        return val;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        Object v = parse(json);
        if (v instanceof Map<?, ?> m) {
            return (Map<String, Object>) m;
        }
        throw new IllegalArgumentException("Expected JSON object");
    }

    @SuppressWarnings("unchecked")
    public static List<Object> parseArray(String json) {
        Object v = parse(json);
        if (v instanceof List<?> l) {
            return (List<Object>) l;
        }
        throw new IllegalArgumentException("Expected JSON array");
    }

    public static String stringify(Object value) {
        StringBuilder sb = new StringBuilder();
        writeValue(sb, value, -1, 0);
        return sb.toString();
    }

    public static String stringifyPretty(Object value) {
        StringBuilder sb = new StringBuilder();
        writeValue(sb, value, 0, 2);
        return sb.toString();
    }

    public static String getString(Map<String, Object> obj, String key, String def) {
        Object v = obj.get(key);
        return v instanceof String s ? s : def;
    }

    public static double getDouble(Map<String, Object> obj, String key, double def) {
        Object v = obj.get(key);
        if (v instanceof Number n) return n.doubleValue();
        if (v instanceof String s) {
            try { return Double.parseDouble(s); } catch (NumberFormatException ignored) {}
        }
        return def;
    }

    public static int getInt(Map<String, Object> obj, String key, int def) {
        return (int) Math.round(getDouble(obj, key, def));
    }

    public static long getLong(Map<String, Object> obj, String key, long def) {
        Object v = obj.get(key);
        if (v instanceof Number n) return n.longValue();
        if (v instanceof String s) {
            try { return Long.parseLong(s); } catch (NumberFormatException ignored) {}
        }
        return def;
    }

    public static boolean getBoolean(Map<String, Object> obj, String key, boolean def) {
        Object v = obj.get(key);
        if (v instanceof Boolean b) return b;
        if (v instanceof String s) return Boolean.parseBoolean(s);
        return def;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> getObject(Map<String, Object> obj, String key) {
        Object v = obj.get(key);
        return v instanceof Map<?, ?> m ? (Map<String, Object>) m : Collections.emptyMap();
    }

    @SuppressWarnings("unchecked")
    public static List<Object> getArray(Map<String, Object> obj, String key) {
        Object v = obj.get(key);
        return v instanceof List<?> l ? (List<Object>) l : Collections.emptyList();
    }

    public static List<String> getStringList(Map<String, Object> obj, String key) {
        List<Object> raw = getArray(obj, key);
        if (raw.isEmpty()) return Collections.emptyList();
        List<String> out = new ArrayList<>(raw.size());
        for (Object item : raw) {
            if (item != null) out.add(String.valueOf(item));
        }
        return out;
    }

    public static Map<String, Object> objectOf() {
        return new LinkedHashMap<>();
    }

    private static void writeValue(StringBuilder sb, Object value, int depth, int indentStep) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof Boolean b) {
            sb.append(b.booleanValue() ? "true" : "false");
        } else if (value instanceof Number n) {
            double d = n.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                sb.append("null");
            } else if (value instanceof Integer || value instanceof Long || value instanceof Short || value instanceof Byte) {
                sb.append(n.longValue());
            } else if (d == Math.rint(d) && Math.abs(d) < 1e15) {
                sb.append(n.longValue());
            } else {
                sb.append(n);
            }
        } else if (value instanceof CharSequence s) {
            writeString(sb, s.toString());
        } else if (value instanceof Map<?, ?> map) {
            sb.append('{');
            if (!map.isEmpty()) {
                boolean first = true;
                for (Map.Entry<?, ?> e : map.entrySet()) {
                    if (!first) sb.append(',');
                    first = false;
                    if (depth >= 0) {
                        sb.append('\n');
                        appendIndent(sb, (depth + 1) * indentStep);
                    }
                    writeString(sb, String.valueOf(e.getKey()));
                    sb.append(depth >= 0 ? ": " : ":");
                    writeValue(sb, e.getValue(), depth >= 0 ? depth + 1 : -1, indentStep);
                }
                if (depth >= 0) {
                    sb.append('\n');
                    appendIndent(sb, depth * indentStep);
                }
            }
            sb.append('}');
        } else if (value instanceof Iterable<?> it) {
            sb.append('[');
            boolean first = true;
            for (Object item : it) {
                if (!first) sb.append(',');
                first = false;
                if (depth >= 0) {
                    sb.append('\n');
                    appendIndent(sb, (depth + 1) * indentStep);
                }
                writeValue(sb, item, depth >= 0 ? depth + 1 : -1, indentStep);
            }
            if (!first && depth >= 0) {
                sb.append('\n');
                appendIndent(sb, depth * indentStep);
            }
            sb.append(']');
        } else {
            writeString(sb, String.valueOf(value));
        }
    }

    private static void appendIndent(StringBuilder sb, int spaces) {
        for (int i = 0; i < spaces; i++) sb.append(' ');
    }

    private static void writeString(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        String hex = Integer.toHexString(c);
                        sb.append("\\u0000", 0, 6 - hex.length()).append(hex);
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }

    private static final class Parser {
        private final String src;
        private int pos;
        private int depth;

        Parser(String src) {
            this.src = src;
            if (!src.isEmpty() && src.charAt(0) == '\uFEFF') this.pos = 1;
        }

        boolean eof() {
            return pos >= src.length();
        }

        void skipWs() {
            while (pos < src.length()) {
                char c = src.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\r' || c == '\n') pos++;
                else break;
            }
        }

        Object readValue() {
            if (++depth > 64) throw new IllegalArgumentException("JSON nesting exceeds maximum depth of 64");
            try {
                skipWs();
                if (eof()) throw new IllegalArgumentException("Unexpected end of JSON at " + pos);
                char c = src.charAt(pos);
                return switch (c) {
                    case '{' -> readObject();
                    case '[' -> readArray();
                    case '"' -> readString();
                    case 't' -> readLiteral("true", Boolean.TRUE);
                    case 'f' -> readLiteral("false", Boolean.FALSE);
                    case 'n' -> readLiteral("null", null);
                    default -> {
                        if (c == '-' || (c >= '0' && c <= '9')) yield readNumber();
                        throw new IllegalArgumentException("Unexpected character '" + c + "' at index " + pos);
                    }
                };
            } finally {
                depth--;
            }
        }

        private Map<String, Object> readObject() {
            pos++; // '{'
            Map<String, Object> map = new LinkedHashMap<>();
            skipWs();
            if (!eof() && src.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWs();
                if (eof() || src.charAt(pos) != '"') {
                    throw new IllegalArgumentException("Expected string key at index " + pos);
                }
                String key = readString();
                skipWs();
                if (eof() || src.charAt(pos) != ':') {
                    throw new IllegalArgumentException("Expected ':' at index " + pos);
                }
                pos++;
                Object val = readValue();
                map.put(key, val);
                skipWs();
                if (eof()) throw new IllegalArgumentException("Unterminated JSON object");
                char next = src.charAt(pos++);
                if (next == '}') return map;
                if (next != ',') throw new IllegalArgumentException("Expected ',' or '}' at index " + (pos - 1));
            }
        }

        private List<Object> readArray() {
            pos++; // '['
            List<Object> list = new ArrayList<>();
            skipWs();
            if (!eof() && src.charAt(pos) == ']') {
                pos++;
                return list;
            }
            while (true) {
                list.add(readValue());
                skipWs();
                if (eof()) throw new IllegalArgumentException("Unterminated JSON array");
                char next = src.charAt(pos++);
                if (next == ']') return list;
                if (next != ',') throw new IllegalArgumentException("Expected ',' or ']' at index " + (pos - 1));
            }
        }

        private String readString() {
            pos++; // '"'
            StringBuilder sb = new StringBuilder();
            while (pos < src.length()) {
                char c = src.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (eof()) throw new IllegalArgumentException("Unterminated escape sequence");
                    char e = src.charAt(pos++);
                    switch (e) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (pos + 4 > src.length()) throw new IllegalArgumentException("Invalid unicode escape");
                            int code = Integer.parseInt(src.substring(pos, pos + 4), 16);
                            sb.append((char) code);
                            pos += 4;
                        }
                        default -> throw new IllegalArgumentException("Unknown escape '\\" + e + "'");
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated JSON string");
        }

        private Object readLiteral(String literal, Object value) {
            if (!src.startsWith(literal, pos)) {
                throw new IllegalArgumentException("Expected '" + literal + "' at index " + pos);
            }
            pos += literal.length();
            return value;
        }

        private Number readNumber() {
            int start = pos;
            if (src.charAt(pos) == '-') pos++;
            boolean isFloat = false;
            while (pos < src.length()) {
                char c = src.charAt(pos);
                if (c >= '0' && c <= '9') pos++;
                else if (c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                    isFloat = true;
                    pos++;
                } else break;
            }
            String num = src.substring(start, pos);
            if (!isFloat) {
                try {
                    long l = Long.parseLong(num);
                    if (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) return (int) l;
                    return l;
                } catch (NumberFormatException ignored) {}
            }
            return Double.parseDouble(num);
        }
    }
}
