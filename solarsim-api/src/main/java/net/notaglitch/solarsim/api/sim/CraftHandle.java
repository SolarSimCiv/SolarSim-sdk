package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

public interface CraftHandle {
    String id();
    ModId kindId();
    int systemId();
    int targetBodyIndex();
    double fuel();
    double hull();
    void setHull(double hull);
    boolean isStation();
}
