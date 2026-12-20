package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.Map;

/** Definition of a buildable spacecraft or orbital structure. */
public record CraftDef(
        ModId id,
        String name,
        String description,
        Map<ModId, Double> buildCosts,
        Map<ModId, Double> dailyUpkeep,
        ModId requiredTech,
        double hull,
        double speed,
        boolean orbitalStation,
        Map<ModId, Double> dailyProduction,
        String iconPath
) {
    public CraftDef {
        if (id == null) throw new IllegalArgumentException("Craft id cannot be null");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Craft name is required");
        description = description == null ? "" : description;
        buildCosts = buildCosts == null ? Map.of() : Map.copyOf(buildCosts);
        dailyUpkeep = dailyUpkeep == null ? Map.of() : Map.copyOf(dailyUpkeep);
        dailyProduction = dailyProduction == null ? Map.of() : Map.copyOf(dailyProduction);
        hull = Math.max(1, hull);
        speed = Math.max(0.1, speed);
    }
}
