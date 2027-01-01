package net.notaglitch.solarsim.api.script;

import net.notaglitch.solarsim.api.ModId;

/** What a script gave a function, checked. */
final class ScriptArgs {
    private final String of, mod;
    private final Object[] v;

    ScriptArgs(String of, String mod, Object[] v) {
        this.of = of;
        this.mod = mod;
        this.v = v;
    }

    int count() { return v.length; }

    ScriptArgs count(int least, int most) {
        if (v.length < least || v.length > most)
            throw new ScriptException(of + "() takes " + (least == most ? "" + least : least + " to " + most) + (most == 1 ? " value" : " values") + ", not " + v.length);
        return this;
    }

    Object any(int i) { return v[i]; }

    private ScriptException bad(int i, String wanted) {
        return new ScriptException(of + "() needs " + wanted + " as value " + (i + 1) + ", not " + ScriptText.kind(v[i]));
    }

    double num(int i) {
        if (!(v[i] instanceof Double)) throw bad(i, "a number");
        return (Double) v[i];
    }

    int whole(int i) {
        double d = num(i);
        if (d != Math.floor(d) || Math.abs(d) > 1e9) throw bad(i, "a whole number");
        return (int) d;
    }

    /** any int: the game made the number up */
    int number(int i) {
        double d = num(i);
        if (d != (int) d) throw bad(i, "an id");
        return (int) d;
    }

    String text(int i) {
        if (!(v[i] instanceof String)) throw bad(i, "text");
        return (String) v[i];
    }

    boolean bool(int i) {
        if (!(v[i] instanceof Boolean)) throw bad(i, "true or false");
        return (Boolean) v[i];
    }

    /** a name without a namespace is one of the mod's own */
    ModId id(int i) {
        String s = text(i), full = s.indexOf(':') < 0 ? mod + ":" + s : s;
        if (!ModId.isValid(full)) throw new ScriptException("Not an id: \"" + s + "\"");
        return ModId.of(full);
    }
}
