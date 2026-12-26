package net.notaglitch.solarsim.api.script;

import java.util.Map;

/** Values as text, the same on every platform: Java, Android and the consoles each print and read decimals their own way. */
final class ScriptText {
    private ScriptText() {}

    /** the longest text a script may make */
    static final int MAX = 65_536;

    static String kind(Object v) {
        if (v == null) return "null";
        if (v instanceof Double) return "a number";
        if (v instanceof String) return "text";
        if (v instanceof Boolean) return "true or false";
        if (v instanceof ScriptList) return "a list";
        if (v instanceof ScriptMap) return "a map";
        return v instanceof ScriptObject ? "a " + ((ScriptObject) v).kind() : "something else";
    }

    /** whole numbers in full, others with up to 6 decimals, and very large and small ones as 1.5e20 */
    static String number(double x) {
        if (x == 0) return "0";
        if (x < 0) return "-" + number(-x);
        if (x == Math.floor(x) && x < 1e15) return Long.toString((long) x);
        if (x < 1e15 && x >= 1e-6) {
            int places = x < 1e9 ? 6 : x < 1e12 ? 3 : 0;
            long unit = places == 6 ? 1_000_000 : places == 3 ? 1000 : 1;
            long all = (long) Math.floor(x * unit + 0.5);
            String out = Long.toString(all / unit);
            if (all % unit == 0) return out;
            String part = Long.toString(unit + all % unit).substring(1);
            int end = part.length();
            while (part.charAt(end - 1) == '0') end--;
            return out + "." + part.substring(0, end);
        }
        int e = 0;
        while (x >= 10) { x /= 10; e++; }
        while (x < 1) { x *= 10; e--; }
        String m = number(x);
        return m.equals("10") ? "1e" + (e + 1) : m + "e" + e;
    }

    /** null when it isn't a number, or has more digits than every platform reads alike */
    static Double parse(String s) {
        int i = 0, digits = 0, exp = 0, n = s.length();
        boolean minus = false, any = false;
        long all = 0;
        if (i < n && s.charAt(i) == '-') { minus = true; i++; }
        for (boolean point = false; i < n; i++) {
            char c = s.charAt(i);
            if (c == '.' && !point) { point = true; continue; }
            if (c < '0' || c > '9') break;
            any = true;
            if (all != 0 || c != '0') digits++;
            if (digits > 15) return null;
            all = all * 10 + (c - '0');
            if (point) exp--;
        }
        if (!any) return null;
        if (i < n && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
            i++;
            boolean down = i < n && s.charAt(i) == '-';
            if (i < n && (down || s.charAt(i) == '+')) i++;
            int e = 0, from = i;
            for (; i < n && s.charAt(i) >= '0' && s.charAt(i) <= '9' && e < 1000; i++) e = e * 10 + (s.charAt(i) - '0');
            if (i == from) return null;
            exp += down ? -e : e;
        }
        if (i < n || exp > 22 || exp < -22) return null;
        // up to 15 digits and a power of ten that is exact: one operation, rounded alike everywhere
        double ten = 1;
        for (int k = Math.abs(exp); k > 0; k--) ten *= 10;
        double v = exp < 0 ? all / ten : all * ten;
        return minus ? -v : v;
    }

    static String text(Object v) {
        if (v instanceof String) return (String) v;
        StringBuilder b = new StringBuilder();
        show(v, b, 0);
        return b.toString();
    }

    private static void show(Object v, StringBuilder b, int depth) {
        if (depth > 8 || b.length() > MAX) b.append("...");
        else if (v instanceof Double) b.append(number((Double) v));
        else if (v instanceof ScriptList) {
            b.append('[');
            String gap = "";
            for (Object o : ((ScriptList) v).items) {
                b.append(gap);
                show(o, b, depth + 1);
                gap = ", ";
            }
            b.append(']');
        } else if (v instanceof ScriptMap) {
            b.append('{');
            String gap = "";
            for (Map.Entry<String, Object> e : ((ScriptMap) v).items.entrySet()) {
                b.append(gap).append(e.getKey()).append(": ");
                show(e.getValue(), b, depth + 1);
                gap = ", ";
            }
            b.append('}');
        } else if (v instanceof ScriptObject) b.append(((ScriptObject) v).kind());
        else b.append(v);
    }

    // ---- what save() keeps: JSON, but with numbers that aren't whole written as their exact bits

    static String write(Object v) {
        StringBuilder b = new StringBuilder();
        write(v, b, 0);
        if (b.length() > MAX) throw new ScriptException("Too much to save under one name");
        return b.toString();
    }

    private static void write(Object v, StringBuilder b, int depth) {
        if (depth > 16) throw new ScriptException("Can't save lists in lists that deep");
        if (b.length() > MAX) return;
        if (v == null || v instanceof Boolean) b.append(v);
        else if (v instanceof Double) {
            double d = (Double) v;
            if (d == Math.floor(d) && Math.abs(d) < 1e15) b.append((long) d);
            else {
                String hex = Long.toHexString(Double.doubleToLongBits(d));
                b.append("\"~");
                for (int i = hex.length(); i < 16; i++) b.append('0');
                b.append(hex).append('"');
            }
        } else if (v instanceof String) quote((String) v, b);
        else if (v instanceof ScriptList) {
            b.append('[');
            boolean more = false;
            for (Object o : ((ScriptList) v).items) {
                if (more) b.append(',');
                more = true;
                write(o, b, depth + 1);
            }
            b.append(']');
        } else if (v instanceof ScriptMap) {
            b.append('{');
            boolean more = false;
            for (Map.Entry<String, Object> e : ((ScriptMap) v).items.entrySet()) {
                if (more) b.append(',');
                more = true;
                quote(e.getKey(), b);
                b.append(':');
                write(e.getValue(), b, depth + 1);
            }
            b.append('}');
        } else throw new ScriptException("Can't save " + kind(v) + "; save its name or number");
    }

    /** a text that starts with ~ gets another, so it isn't taken for a number */
    private static void quote(String s, StringBuilder b) {
        b.append('"');
        if (s.startsWith("~")) b.append('~');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c == '\n') b.append("\\n");
            else if (c < 32) b.append(' ');
            else b.append(c);
        }
        b.append('"');
    }

    /** what write() made; anything else, such as what a mod's Java code kept, is text */
    static Object read(String s) {
        int[] at = {0};
        try {
            Object v = read(s, at, 0);
            if (at[0] == s.length()) return v;
        } catch (RuntimeException notOurs) {
            // kept by something else
        }
        return s;
    }

    private static RuntimeException bad() { return new IllegalArgumentException(); }

    private static Object read(String s, int[] at, int depth) {
        if (depth > 16) throw bad();
        char c = s.charAt(at[0]);
        if (s.startsWith("null", at[0])) { at[0] += 4; return null; }
        if (s.startsWith("true", at[0])) { at[0] += 4; return Boolean.TRUE; }
        if (s.startsWith("false", at[0])) { at[0] += 5; return Boolean.FALSE; }
        if (c == '"') {
            String t = string(s, at);
            if (!t.startsWith("~")) return t;
            if (t.startsWith("~~")) return t.substring(1);
            if (t.length() != 17) throw bad();
            long bits = 0;
            for (int i = 1; i < 17; i++) {
                int d = Character.digit(t.charAt(i), 16);
                if (d < 0) throw bad();
                bits = bits << 4 | d;
            }
            double d = Double.longBitsToDouble(bits);
            if (Double.isNaN(d) || Double.isInfinite(d)) throw bad();
            return d;
        }
        if (c == '[') {
            ScriptList l = new ScriptList();
            at[0]++;
            while (s.charAt(at[0]) != ']') {
                if (!l.items.isEmpty() && s.charAt(at[0]++) != ',') throw bad();
                l.add(read(s, at, depth + 1));
            }
            at[0]++;
            return l;
        }
        if (c == '{') {
            ScriptMap m = new ScriptMap();
            at[0]++;
            while (s.charAt(at[0]) != '}') {
                if (!m.items.isEmpty() && s.charAt(at[0]++) != ',') throw bad();
                String k = string(s, at);
                if (k.startsWith("~~")) k = k.substring(1);
                if (s.charAt(at[0]++) != ':') throw bad();
                m.put(k, read(s, at, depth + 1));
            }
            at[0]++;
            return m;
        }
        int from = at[0];
        if (c == '-') at[0]++;
        while (at[0] < s.length() && s.charAt(at[0]) >= '0' && s.charAt(at[0]) <= '9') at[0]++;
        Double d = parse(s.substring(from, at[0]));
        if (d == null) throw bad();
        return d;
    }

    private static String string(String s, int[] at) {
        if (s.charAt(at[0]++) != '"') throw bad();
        StringBuilder b = new StringBuilder();
        for (char c; (c = s.charAt(at[0]++)) != '"'; ) {
            if (c == '\\') {
                c = s.charAt(at[0]++);
                if (c == 'n') c = '\n';
            }
            b.append(c);
        }
        return b.toString();
    }
}
