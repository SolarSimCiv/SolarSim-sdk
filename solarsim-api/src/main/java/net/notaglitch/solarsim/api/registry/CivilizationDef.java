package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

/**
 * A computer civilization with a name and a start of its own, from {@code data/civilizations/*.json}. It takes the place of
 * one the game would have made up, or comes on top when there are more of them.
 *
 * @param name      its people, as in "the Velari"
 * @param polity    what follows the name, as in "Velari Concord"; empty for the game's own
 * @param speciesId one of the game's species
 * @param argbColor its color on the map, or 0 for one of the game's
 * @param role      a {@link RoleDef}, or null
 */
public record CivilizationDef(ModId id, String name, String polity, ModId speciesId, int argbColor, ModId role, Start start, Spawn spawn) {
    public CivilizationDef {
        if (id == null) throw new IllegalArgumentException("A civilization needs an id");
        WorldGenDef.label(name);
        polity = polity == null ? "" : polity.trim();
        if (!polity.isEmpty()) WorldGenDef.label(polity);
        if (!VanillaIds.SP_AQUATIC.equals(speciesId) && !VanillaIds.SP_TERRESTRIAL.equals(speciesId) && !VanillaIds.SP_ROBOTIC.equals(speciesId))
            throw new IllegalArgumentException("Computer civilizations are aquatic, terrestrial or robotic: " + id);
        start = start == null ? new Start(0, 1, 0, null) : start;
        spawn = spawn == null ? new Spawn(1, 0, 0, 2, false) : spawn;
    }

    /**
     * @param population millions on the homeworld, or 0 for the usual number
     * @param techAge    1 to 6
     * @param attitude   what they think of the player, -100 to 100, or null to leave it to chance
     */
    public record Start(double population, double techAge, double warships, Double attitude) {
        public Start {
            WorldGenDef.range(population, 0, 1e6, "population");
            WorldGenDef.range(techAge, 1, 6, "techAge");
            WorldGenDef.range(warships, 0, 1e4, "warships");
            if (attitude != null) WorldGenDef.range(attitude, -100, 100, "attitude");
        }
    }

    /**
     * @param chance    how likely it is to be in a galaxy, 0 to 1
     * @param day       0 to be there from the start, or the day it appears
     * @param minStars  not in galaxies with fewer stars
     * @param distance  at least this many jumps from the player, if there is room
     * @param only      never by itself: only a quest, an event or a mod's code brings it
     */
    public record Spawn(double chance, int day, int minStars, int distance, boolean only) {
        public Spawn {
            WorldGenDef.range(chance, 0, 1, "chance");
            WorldGenDef.range(day, 0, 1e6, "day");
            WorldGenDef.range(minStars, 0, 2000, "minStars");
            WorldGenDef.range(distance, 1, 50, "distance");
        }
    }
}
