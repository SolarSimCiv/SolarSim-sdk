package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.ModifierKey;

import java.util.List;
import java.util.Map;

/**
 * Definition of a playable species / civilization biology archetype.
 *
 * @param homeworld the type of world it starts on, by {@link #HOMEWORLDS}, or null for a living world. The game treats the
 *                  homeworld as living whatever its type: it has open farms from the first day
 * @param people    optional appearance id from {@code data/people/*.json}, or null for the default look
 */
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
        int accentArgb,
        String homeworld,
        ModId people
) {
    /** what a homeworld can be: every type with ground to settle */
    public static final List<String> HOMEWORLDS = List.of("bio", "rocky", "desert", "ocean", "terran", "ice", "lava", "toxic");

    /** A species that starts on a living world. */
    public SpeciesDef(ModId id, String name, String description, double oceanFit, double landFit, double rockFit,
                      Map<String, Double> worldTypeFit, Map<ModifierKey, Double> passiveModifiers,
                      Map<ModId, String> resourceNameOverrides, int accentArgb) {
        this(id, name, description, oceanFit, landFit, rockFit, worldTypeFit, passiveModifiers, resourceNameOverrides, accentArgb, null, null);
    }

    /** A species with a custom starting world type and default people look. */
    public SpeciesDef(ModId id, String name, String description, double oceanFit, double landFit, double rockFit,
                      Map<String, Double> worldTypeFit, Map<ModifierKey, Double> passiveModifiers,
                      Map<ModId, String> resourceNameOverrides, int accentArgb, String homeworld) {
        this(id, name, description, oceanFit, landFit, rockFit, worldTypeFit, passiveModifiers, resourceNameOverrides, accentArgb, homeworld, null);
    }

    public SpeciesDef {
        if (id == null) throw new IllegalArgumentException("Species id cannot be null");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Species name is required");
        description = description == null ? "" : description;
        worldTypeFit = worldTypeFit == null ? Map.of() : Map.copyOf(worldTypeFit);
        passiveModifiers = passiveModifiers == null ? Map.of() : Map.copyOf(passiveModifiers);
        resourceNameOverrides = resourceNameOverrides == null ? Map.of() : Map.copyOf(resourceNameOverrides);
        homeworld = homeworld == null || homeworld.isBlank() ? "bio" : homeworld.trim();
        if (!HOMEWORLDS.contains(homeworld)) throw new IllegalArgumentException("Homeworlds are one of " + HOMEWORLDS + ", not \"" + homeworld + "\": " + id);
    }
}
