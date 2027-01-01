package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

import java.util.Map;

public interface ColonyHandle {
    /** The largest of those that grew by themselves first, then those that were founded. None before space travel: ask the empire for its settlements. */
    default java.util.List<CityHandle> cities() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** What founding the next city here costs. */
    default java.util.Map<ModId, Double> cityCost() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** The nearest place to a point where a city can be founded. */
    default java.util.Optional<MapPoint> findCityPlace(MapPoint near) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Founds a city as a player does, who pays for it. It is the last of {@link #cities()} then. */
    default OrderResult foundCity(MapPoint place) { throw new UnsupportedOperationException("Needs a newer game"); }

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

    /** Whether people live here; a mine alone has none. */
    default boolean isSettled() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Whether it shares the empire's stock. One that doesn't lives off its own. */
    default boolean isSupplied() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Its own stock of one of the game's goods while it isn't supplied. */
    default double localStock(ModId resourceId) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** What it made less what it used of one of the game's resources, a day, when last worked out. */
    default double dailyNet(ModId resourceId) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** 0 to 1 */
    default double pollution() { throw new UnsupportedOperationException("Needs a newer game"); }

    /**
     * The level of a building: {@code solarsim:mine}, {@code solarsim:farm}, {@code solarsim:spaceport},
     * {@code solarsim:telescope}, {@code solarsim:dockyard}, or one a mod added. 0 is none.
     */
    default int buildingLevel(ModId buildingId) { throw new UnsupportedOperationException("Needs a newer game"); }
    /**
     * Sets it without charging anything, from 0 to {@link #maxBuildingLevel}. Dockyards can only be read.
     * Farms, spaceports and mods' buildings need a settled world.
     */
    default void setBuildingLevel(ModId buildingId, int level) { throw new UnsupportedOperationException("Needs a newer game"); }
    default int maxBuildingLevel(ModId buildingId) { throw new UnsupportedOperationException("Needs a newer game"); }
}
