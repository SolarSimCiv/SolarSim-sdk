package net.notaglitch.solarsim.api.script;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A mod's portable code: every {@code scripts/*.solar} of its archive, compiled together. The same compiler and machine, in
 * plain Java, run on every platform, so a script does the same everywhere. It can reach only what the game gives it, and
 * every call may take only so many steps.
 */
public final class Script {
    /** the version of the language and of what scripts can use; goes up when something is added */
    public static final int VERSION = 1;
    public static final String FOLDER = "scripts/", SUFFIX = ".solar";
    public static final int MAX_FILES = 64, MAX_CHARS = 256 * 1024;

    /** one function: its instructions, and the line each came from */
    static final class Code {
        final String file, name;
        final int params;
        int slots, room;
        int[] ops, lines;
        Code(String file, String name, int params) {
            this.file = file;
            this.name = name;
            this.params = params;
        }
    }

    /** something the game calls: on, replace, task, screen or display */
    static final class Hook {
        final String kind, name, about, file;
        final int code, line;
        Hook(String kind, String name, String about, int code, String file, int line) {
            this.kind = kind;
            this.name = name;
            this.about = about;
            this.code = code;
            this.file = file;
            this.line = line;
        }
    }

    final List<Code> codes = new ArrayList<>();
    final List<Hook> hooks = new ArrayList<>();
    final List<Object> constants = new ArrayList<>();
    final List<String> globals = new ArrayList<>();
    /** works out the top-level values */
    int start;

    Script() {}

    public static boolean isScript(String path) { return path.startsWith(FOLDER) && path.endsWith(SUFFIX); }

    /**
     * @param files the text of each file by its path; they share one set of names, whatever their order
     * @throws ScriptException saying the file and line of the first mistake
     */
    public static Script compile(Map<String, String> files) {
        if (files.size() > MAX_FILES) throw new ScriptException(null, 0, "At most " + MAX_FILES + " script files");
        long all = 0;
        for (String s : files.values()) all += s.length();
        if (all > MAX_CHARS) throw new ScriptException(null, 0, "Scripts are at most " + MAX_CHARS / 1024 + " KB together");
        return new ScriptCompiler().compile(new TreeMap<>(files));
    }

    /** what it listens to, replaces and plans, as "on day", "replace upkeep" and "task harvest" */
    public List<String> hooks() {
        List<String> out = new ArrayList<>();
        for (Hook h : hooks) out.add(h.kind + " " + h.name);
        return Collections.unmodifiableList(out);
    }

    /** the functions every script has, by name: how few and how many values each takes */
    static final Map<String, int[]> BUILT_IN = new HashMap<>();
    static final List<String> BUILT_IN_NAMES = new ArrayList<>();
    private static void has(String name, int least, int most) {
        BUILT_IN.put(name, new int[]{BUILT_IN_NAMES.size(), least, most});
        BUILT_IN_NAMES.add(name);
    }
    static {
        has("abs", 1, 1); has("floor", 1, 1); has("ceil", 1, 1); has("round", 1, 1); has("sqrt", 1, 1);
        has("exp", 1, 1); has("log", 1, 1); has("sin", 1, 1); has("cos", 1, 1);
        has("pow", 2, 2); has("atan2", 2, 2); has("min", 2, 16); has("max", 2, 16); has("clamp", 3, 3);
        has("text", 1, 1); has("number", 1, 1); has("range", 1, 2); has("size", 1, 1);
        has("say", 1, 1); has("print", 1, 1); has("save", 2, 2); has("load", 1, 2);
        has("plan", 2, 3); has("unplan", 1, 1); has("random", 0, 2); has("chance", 1, 1); has("supports", 1, 1);
    }
    /** what is there without being made */
    static final List<String> OBJECTS = List.of("galaxy", "empire", "mod", "screens");
}
