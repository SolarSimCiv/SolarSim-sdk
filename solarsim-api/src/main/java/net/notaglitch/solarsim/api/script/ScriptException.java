package net.notaglitch.solarsim.api.script;

/** Something wrong in a script: its text can't be read, or what it does isn't possible. Says the file and line. */
public final class ScriptException extends RuntimeException {
    private final String file;
    private final int line;

    public ScriptException(String file, int line, String what) {
        super(file == null ? what : file + ":" + line + ": " + what);
        this.file = file;
        this.line = line;
    }

    /** a problem that gets its place from the machine it happens in */
    ScriptException(String what) { this(null, 0, what); }

    /** null when it isn't known */
    public String file() { return file; }
    public int line() { return line; }
}
