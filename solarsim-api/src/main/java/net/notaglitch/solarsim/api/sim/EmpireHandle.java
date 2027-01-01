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

    /** What came in less what went out of one of the game's resources, a day, when last worked out. */
    default double dailyRate(ModId resourceId) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Credits a unit of food, structurals, volatiles or exotics is worth on the market, before fees. */
    default double marketPrice(ModId resourceId) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Between a tenth and ten times the usual price. It drifts back to the usual one. */
    default void setMarketPrice(ModId resourceId, double price) { throw new UnsupportedOperationException("Needs a newer game"); }
    default List<SupplyLine> supplyLines() { throw new UnsupportedOperationException("Needs a newer game"); }
    default List<CargoShip> cargoShips() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Sends a docked cargo ship back and forth to a system, or with -1 keeps it home. Returns whether it could. */
    default boolean sendCargoShip(String name, int systemId) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Settles a world nobody lives on, without charging anything. Empty if it can't be lived on or is taken. */
    default java.util.Optional<ColonyHandle> foundColony(int systemId, int bodyIndex, double population) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** What is being researched now. */
    default java.util.Optional<ResearchStatus> research() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Adds work-days to the current research. */
    default void addResearchWork(double workDays) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** Warships, in fleet units. */
    default double warships() { throw new UnsupportedOperationException("Needs a newer game"); }
    default void setWarships(double fleet) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** What the galaxy thinks of the empire, 0 to 100. */
    default double reputation() { throw new UnsupportedOperationException("Needs a newer game"); }
    default void setReputation(double reputation) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** Which of the game's goals are done, by number. */
    default Set<Integer> completedGoals() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** How much of the Ascension Gate is built, 0 to 1. */
    default double gateProgress() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Wins the game now. */
    default void declareVictory() { throw new UnsupportedOperationException("Needs a newer game"); }

    /** Who leads it. Empty for other civilizations. */
    default java.util.Optional<Person> commander() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** The family that leads before space travel. Empty where there is none. */
    default java.util.Optional<FamilyHandle> family() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** The cities of all its colonies, or before space travel its settlements. */
    default List<CityHandle> cities() { throw new UnsupportedOperationException("Needs a newer game"); }
}
