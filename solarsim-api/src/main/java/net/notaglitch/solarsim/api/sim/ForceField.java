package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

/**
 * A lasting pull, push or drag on craft that fly freely through a star system. It comes on top of the game's own gravity
 * and is part of every predicted path and autopilot flight. Craft locked in an orbit, and stars and worlds, don't feel it.
 *
 * @param id       in the mod's own namespace; setting the same id in the same system replaces the field
 * @param bodyName the star or world the field goes along with, or null for one that stays at {@code x}, {@code y}
 * @param x        from the body, or from the middle of the system
 * @param y        likewise
 * @param pull     as strong as the gravity of this much mass; below 0 pushes away. -1,000,000 to 1,000,000
 * @param drag     the share of its speed, relative to the field, a craft loses in a unit of time. 0 to 2
 * @param radius   nothing is felt further away than this. Above 0, up to 1,000,000
 */
public record ForceField(ModId id, int systemId, String bodyName, double x, double y, double pull, double drag, double radius) {
    public ForceField {
        if (id == null) throw new IllegalArgumentException("A field needs an id");
        if (systemId < 0) throw new IllegalArgumentException("No such system");
        if (bodyName != null && (bodyName.isBlank() || bodyName.length() > 200)) throw new IllegalArgumentException("Bad body name");
        if (!(Math.abs(x) <= 1e6) || !(Math.abs(y) <= 1e6)) throw new IllegalArgumentException("Bad position");
        if (!(Math.abs(pull) <= 1e6)) throw new IllegalArgumentException("Bad pull");
        if (!(drag >= 0 && drag <= 2)) throw new IllegalArgumentException("Bad drag");
        if (!(radius > 0 && radius <= 1e6)) throw new IllegalArgumentException("Bad radius");
    }
}
