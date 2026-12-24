package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How a computer civilization behaves, from {@code data/roles/*.json}: a trader, a raider, a recluse. One without a role,
 * or whose role's mod is off, behaves as usual.
 *
 * @param species civilizations of these species may be given this role when they appear; empty for any
 * @param weight  how likely that is. A civilization with no role counts as 1; 0 gives the role only to those that ask for it by name
 * @param policy  numbers of {@link #POLICIES}; what is left out stays as usual
 * @param worlds  how much more they like each type of world to settle, by {@link WorldGenDef#WORLDS}. 0 for never
 */
public record RoleDef(ModId id, String name, String description, List<ModId> species, double weight,
                      Map<String, Double> policy, Map<String, Double> worlds) {
    /** @param usual what the game does without it */
    public record Policy(double min, double max, double usual, String meaning) {}

    public static final Map<String, Policy> POLICIES;
    static {
        Map<String, Policy> p = new LinkedHashMap<>();
        p.put("expansion", new Policy(0, 10, 1, "how often they look for a world to settle, as a multiple"));
        p.put("reach", new Policy(-10, 50, 0, "jumps added to how far they settle"));
        p.put("worlds", new Policy(0, 10, 1, "how many worlds they hold at most, as a multiple"));
        p.put("growth", new Policy(0, 10, 1, "how fast their people grow, as a multiple"));
        p.put("progress", new Policy(0, 10, 1, "how fast they advance, as a multiple"));
        p.put("fleet", new Policy(0, 10, 1, "how many warships they can have, as a multiple"));
        p.put("aggression", new Policy(0, 100, 1, "how likely they are to start a war when they have a reason, as a multiple"));
        p.put("warAttitude", new Policy(-100, 100, -60, "the attitude below which they may start a war"));
        p.put("warOdds", new Policy(0, 10, 1.5, "how much stronger than you they want to be before they start one"));
        p.put("needsRoom", new Policy(0, 1, 1, "1 if they start wars only when their worlds are full, 0 if they need no such reason"));
        p.put("attitude", new Policy(-100, 100, 0, "added to what they think of you in the long run"));
        p.put("offers", new Policy(0, 10, 1, "how often they propose something, as a multiple"));
        p.put("treaties", new Policy(-200, 200, 0, "added to the attitude they need for treaties"));
        p.put("demands", new Policy(0, 10, 1, "how often they make demands, as a multiple"));
        POLICIES = Collections.unmodifiableMap(p);
    }

    public RoleDef {
        if (id == null) throw new IllegalArgumentException("A role needs an id");
        name = name == null || name.isBlank() ? id.path() : name.trim();
        if (name.length() > 40) throw new IllegalArgumentException("Role names are at most 40 characters: " + id);
        description = description == null ? "" : description.trim();
        if (description.length() > 400) throw new IllegalArgumentException("Role descriptions are at most 400 characters: " + id);
        species = species == null ? List.of() : List.copyOf(species);
        WorldGenDef.range(weight, 0, 100, "weight");
        policy = policy == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(policy));
        for (Map.Entry<String, Double> e : policy.entrySet()) {
            Policy p = POLICIES.get(e.getKey());
            if (p == null) throw new IllegalArgumentException("Unknown policy " + e.getKey() + " (expected one of " + POLICIES.keySet() + ")");
            WorldGenDef.range(e.getValue(), p.min(), p.max(), e.getKey());
        }
        worlds = worlds == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(worlds));
        for (Map.Entry<String, Double> e : worlds.entrySet()) {
            if (!WorldGenDef.WORLDS.contains(e.getKey())) throw new IllegalArgumentException("Unknown world " + e.getKey() + " (expected one of " + WorldGenDef.WORLDS + ")");
            WorldGenDef.range(e.getValue(), 0, 100, e.getKey());
        }
    }

    /** what this role says, or what the game does without it */
    public double policy(String key) {
        Double v = policy.get(key);
        return v != null ? v : POLICIES.get(key).usual();
    }
}
