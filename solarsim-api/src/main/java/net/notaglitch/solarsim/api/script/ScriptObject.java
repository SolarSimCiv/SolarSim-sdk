package net.notaglitch.solarsim.api.script;

/** Something of the game's as scripts see it: named properties and methods. Uses no reflection, so it is the same on every platform. */
abstract class ScriptObject {
    /** what {@link #get} and {@link #call} answer for a name they don't have */
    static final Object UNKNOWN = new Object();

    /** what it is, for messages */
    abstract String kind();
    abstract Object get(String name);
    Object call(String name, ScriptArgs a) { return UNKNOWN; }
    /** two with the same key are the same thing */
    String key() { return null; }

    final boolean same(ScriptObject o) { return this == o || key() != null && kind().equals(o.kind()) && key().equals(o.key()); }
}
