package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.ModifierKey;

import java.util.List;
import java.util.Map;

/** Definition of a researchable technology node in SolarSim's Tech Tree. */
public record TechDef(
        ModId id,
        String name,
        String description,
        int era,
        double scienceCost,
        List<ModId> prerequisites,
        Map<ModifierKey, Double> modifiers,
        List<ModId> unlocksCraft,
        String iconPath,
        /** the {@link AgeDef} it belongs to, for a technology from before space travel; or null */
        ModId age,
        /** what it changes in those ages, as in {@link HomeStats} */
        Map<String, Double> home
) {
    public TechDef(ModId id, String name, String description, int era, double scienceCost, List<ModId> prerequisites, Map<ModifierKey, Double> modifiers,
                   List<ModId> unlocksCraft, String iconPath) {
        this(id, name, description, era, scienceCost, prerequisites, modifiers, unlocksCraft, iconPath, null, null);
    }

    public TechDef {
        if (id == null) throw new IllegalArgumentException("Tech id cannot be null");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Tech name is required");
        description = description == null ? "" : description;
        era = Math.max(0, era);
        scienceCost = Math.max(1, scienceCost);
        prerequisites = prerequisites == null ? List.of() : List.copyOf(prerequisites);
        modifiers = modifiers == null ? Map.of() : Map.copyOf(modifiers);
        unlocksCraft = unlocksCraft == null ? List.of() : List.copyOf(unlocksCraft);
        home = HomeStats.of(home);
    }
}
