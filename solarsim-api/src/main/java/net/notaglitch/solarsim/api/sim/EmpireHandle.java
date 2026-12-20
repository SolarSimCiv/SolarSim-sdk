package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Facade over a civilization ({@code Civ}) supporting both vanilla and custom mod content. */
public interface EmpireHandle {
    String name();
    ModId speciesId();
    double day();
    boolean hasWon();

    double resource(ModId resourceId);
    void setResource(ModId resourceId, double amount);
    void addResource(ModId resourceId, double delta);
    boolean consumeResource(ModId resourceId, double amount);
    Map<ModId, Double> allResources();

    double totalPopulation();
    int colonySystems();
    List<ColonyHandle> colonies();
    List<CraftHandle> craft();

    Set<ModId> researchedTechs();
    boolean hasTech(ModId techId);
    void unlockTech(ModId techId);

    void addModifier(ModId sourceId, ModifierKey key, double multiplier);
    void removeModifier(ModId sourceId, ModifierKey key);
    double modifier(ModifierKey key);
}
