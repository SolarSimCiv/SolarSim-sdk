package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.ModifierKey;

import java.util.Map;

/** Definition of a playable species / civilization biology archetype. */
public record SpeciesDef(
        ModId id,
        String name,
        String description,
        double oceanFit,
        double landFit,
        double rockFit,
        Map<String, Double> worldTypeFit,
        Map<ModifierKey, Double> passiveModifiers,
        Map<ModId, String> resourceNameOverrides,
        int accentArgb
) {
    public SpeciesDef {
        if (id == null) throw new IllegalArgumentException("Species id cannot be null");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Species name is required");
        description = description == null ? "" : description;
        worldTypeFit = worldTypeFit == null ? Map.of() : Map.copyOf(worldTypeFit);
        passiveModifiers = passiveModifiers == null ? Map.of() : Map.copyOf(passiveModifiers);
        resourceNameOverrides = resourceNameOverrides == null ? Map.of() : Map.copyOf(resourceNameOverrides);
    }
}
