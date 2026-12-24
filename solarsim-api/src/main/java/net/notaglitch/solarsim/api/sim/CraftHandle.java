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
}
