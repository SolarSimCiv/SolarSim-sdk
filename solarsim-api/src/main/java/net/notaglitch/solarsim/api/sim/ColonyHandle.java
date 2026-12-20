package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

import java.util.Map;

public interface ColonyHandle {
    int systemId();
    int bodyIndex();
    String bodyName();
    double population();
    void addPopulation(double delta);
    double maxPopulation();
    double morale();
    void setMorale(double morale);
    Map<ModId, Double> customDailyRates();
    void setCustomDailyRate(ModId resourceId, double rate);
}
