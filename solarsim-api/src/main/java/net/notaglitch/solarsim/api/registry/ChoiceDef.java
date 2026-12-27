package net.notaglitch.solarsim.api.registry;

import java.util.Map;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.ModifierKey;

/**
 * One way to do something before space travel, from {@code data/choices/*.json}: a government, a belief. Of each group a
 * civilization has at most one at a time.
 *
 * @param group    such as {@code government}. When a people overthrows its rulers, {@code government} is what has to change
 * @param age      from this age on
 * @param lastAge  until the end of this one, or null for as long as there are ages
 * @param requires a technology, or null
 * @param home     what it changes, as in {@link HomeStats}
 * @param legacy   what it leaves behind in the space ages: {@link ModifierKey}s at 0.9 to 1.1
 */
public record ChoiceDef(ModId id, String group, String name, String description, ModId age, ModId lastAge, ModId requires,
                        Map<String, Double> home, Map<ModifierKey, Double> legacy) {
    public ChoiceDef {
        if (id == null) throw new IllegalArgumentException("A choice needs an id");
        if (group == null || !group.matches("[a-z0-9_]{1,40}")) throw new IllegalArgumentException("A choice needs a group in small letters: " + id);
        WorldGenDef.label(name);
        description = description == null ? "" : description.trim();
        if (description.length() > 400) throw new IllegalArgumentException("Descriptions are at most 400 characters: " + id);
        home = HomeStats.of(home);
        legacy = legacy(legacy);
    }

    public static Map<ModifierKey, Double> legacy(Map<ModifierKey, Double> in) {
        if (in == null || in.isEmpty()) return Map.of();
        for (Map.Entry<ModifierKey, Double> e : in.entrySet()) WorldGenDef.range(e.getValue(), 0.9, 1.1, "legacy " + e.getKey());
        return Map.copyOf(in);
    }
}
