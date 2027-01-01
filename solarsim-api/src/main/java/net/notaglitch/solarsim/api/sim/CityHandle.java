package net.notaglitch.solarsim.api.sim;

import java.util.Collection;
import java.util.List;

/**
 * A city of the empire played here, or before space travel one of its settlements. Everything that changes it goes through
 * the same checks as when a player does it, and costs the same.
 */
public interface CityHandle {
    /** no other city of the same world is called that */
    String name();
    int systemId();
    /** the world it stands on */
    String bodyName();
    MapPoint place();
    /** the country it lies in, or "" on a colony */
    String country();
    boolean capital();
    /** whether a player or a mod founded it. On a colony, such a city waits for its zones; all others are balanced to begin with */
    boolean founded();
    /** millions; 0 once the city is gone */
    double population();
    /** {@code camp}, {@code village}, {@code town}, {@code city} or {@code great_city} */
    String size();

    /** false before space travel until the age that a game mode's {@code zones} names */
    boolean canBeZoned();
    /**
     * What its districts are for, from the middle outward by turns to the east and the west: one of
     * {@link net.notaglitch.solarsim.api.registry.MapRules#DISTRICTS} each, or "" while nobody has decided. More come as it grows.
     */
    List<String> districts();
    /** Zones whole districts, in the same order. "" leaves one as it is, and those left out too. At most 10. */
    OrderResult zoneDistricts(List<String> zones);
    /** As if nobody had decided anything: such a city changes no number. */
    OrderResult balance();

    List<CityLot> lots();
    /** Zones single lots, by {@link CityLot#id()}. {@code any} only for those beyond the city. */
    OrderResult zoneLots(String zone, Collection<Integer> lots);

    /** The roads the player drew. The city makes the others itself. */
    List<CityRoad> drawnRoads();
    /** How many roads may be drawn at its size. */
    int roadLimit();
    /** Draws all of them, or none if one can't be. Every road has to hang together with the city's own. */
    OrderResult drawRoads(List<CityRoad> roads);
    /** Takes away roads that were drawn. */
    OrderResult removeRoads(List<CityRoad> roads);
}
