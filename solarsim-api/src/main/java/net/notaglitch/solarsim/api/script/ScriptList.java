package net.notaglitch.solarsim.api.script;

import java.util.ArrayList;

/** A list in a script. */
public final class ScriptList {
    static final int MAX = 10_000;
    final ArrayList<Object> items = new ArrayList<>();
    /** part of a top-level value, which stays as it was written */
    boolean fixed;

    ScriptList() {}

    static ScriptList of(Iterable<?> all) {
        ScriptList l = new ScriptList();
        for (Object o : all) l.add(o);
        return l;
    }

    void add(Object o) {
        change();
        if (items.size() >= MAX) throw new ScriptException("A list holds at most " + MAX + " things");
        items.add(o);
    }

    void change() { if (fixed) throw new ScriptException("Values made outside a function can't be changed; keep what changes with save()"); }

    int index(double i) {
        if (i != Math.floor(i) || i < 0 || i >= items.size()) throw new ScriptException("The list has no place " + ScriptText.number(i) + ": it holds " + items.size());
        return (int) i;
    }
}
