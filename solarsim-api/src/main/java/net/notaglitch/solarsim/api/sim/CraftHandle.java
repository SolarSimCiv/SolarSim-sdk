package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

public interface CraftHandle {
    String id();
    ModId kindId();
    /** -1 between stars. */
    int systemId();
    /** The world it orbits, or -1. */
    int targetBodyIndex();
    /** Delta-v left. */
    double fuel();
    /** A mod's craft: its hull points. The game's own craft have none and are always at 100. */
    double hull();
    /** 0 destroys the craft. Anything more only matters to craft that have hull points. */
    void setHull(double hull);
    boolean isStation();

    /** Where it is now. Empty unless its system is the one being simulated in detail: the one on screen. */
    default java.util.Optional<Motion> motion() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** The closed orbit it is on, where {@link #motion()} is known. */
    default java.util.Optional<OrbitInfo> orbit() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Changes its speed, as a burn would but without using delta-v, and frees it from the orbit it's kept on. Returns whether it could. */
    default boolean push(double dvx, double dvy) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Sets the delta-v left: 0 to 1000. */
    default void setFuel(double deltaV) { throw new UnsupportedOperationException("Needs a newer game"); }
}
