package net.notaglitch.solarsim.api.registry;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * What life on the homeworld before space travel is measured in. For a building these are amounts each second at normal
 * speed; for a technology or a choice, shares of everything there is (0.1 is 10% more). {@code stability} and
 * {@code health} are points wherever they stand. {@code housing} and {@code defense} are points for a building, and percent
 * for a technology or a choice (10 is 10% more).
 */
public final class HomeStats {
    private HomeStats() {}

    /** {@code materials} are the game's structurals, {@code wealth} its credits and {@code knowledge} its science */
    public static final Set<String> KEYS = Set.of("food", "materials", "wealth", "knowledge", "growth", "stability", "health", "housing", "defense");

    public static Map<String, Double> of(Map<String, Double> in) {
        if (in == null || in.isEmpty()) return Map.of();
        for (Map.Entry<String, Double> e : in.entrySet()) {
            if (!KEYS.contains(e.getKey())) throw new IllegalArgumentException("Unknown part of life at home " + e.getKey() + " (expected one of " + KEYS + ")");
            WorldGenDef.range(e.getValue(), -1000, 1000, e.getKey());
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(in));
    }
}
