package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

/**
 * Gives a mod's technologies a dwarf galaxy of their own in the Technology Atlas, beside the game's galaxy and drawn the same way.
 * Without one they circle the game's galaxy. A mod has at most one, in {@code data/research/}. It changes only where
 * technologies are drawn, not what they need.
 *
 * @param name  shown at its center
 * @param color of its core, lanes and researched technologies
 */
public record ResearchGalaxyDef(ModId id, String name, int color) {
    public ResearchGalaxyDef {
        if (id == null) throw new IllegalArgumentException("A research galaxy needs an id");
        name = name == null || name.isBlank() ? id.path() : name.trim();
        if (name.length() > 40) throw new IllegalArgumentException("Names are at most 40 characters: " + id);
        color |= 0xFF000000;
    }
}
