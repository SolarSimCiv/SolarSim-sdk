package net.notaglitch.solarsim.api.sim;

/**
 * A closed orbit, in the units of the system view.
 *
 * @param around     the star or world it goes around
 * @param periapsis  the nearest distance from the middle of that body
 * @param apoapsis   the furthest
 * @param locked     kept on this orbit by the game: a push breaks the lock
 */
public record OrbitInfo(String around, double semiMajorAxis, double eccentricity, double periapsis, double apoapsis, boolean locked) {}
