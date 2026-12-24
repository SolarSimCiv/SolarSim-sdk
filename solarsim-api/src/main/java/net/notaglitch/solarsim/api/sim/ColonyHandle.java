package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

import java.util.Map;

public interface ColonyHandle {
    int systemId();
    int bodyIndex();
    String bodyName();
    /** Millions. */
    double population();
    /** Between 1 and the room there is. */
    void addPopulation(double delta);
    double maxPopulation();
    /** How well supplied the people are, 0 to 1. The game has no separate morale. */
    double morale();
    void setMorale(double morale);
    /** The daily amounts this mod has set here. */
    Map<ModId, Double> customDailyRates();
    /** What this colony adds to (or takes from) the empire's stock every day while this mod is on. 0 removes it. */
    void setCustomDailyRate(ModId resourceId, double rate);
}
