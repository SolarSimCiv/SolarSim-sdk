package net.notaglitch.solarsim.api.script;

import java.util.LinkedHashMap;

/** Values by name in a script, in the order they were added. */
public final class ScriptMap {
    final LinkedHashMap<String, Object> items = new LinkedHashMap<>();
    boolean fixed;

    ScriptMap() {}

    ScriptMap put(String key, Object value) {
        if (fixed) throw new ScriptException("Values made outside a function can't be changed; keep what changes with save()");
        if (items.size() >= ScriptList.MAX && !items.containsKey(key)) throw new ScriptException("A map holds at most " + ScriptList.MAX + " things");
        items.put(key, value);
        return this;
    }
}
