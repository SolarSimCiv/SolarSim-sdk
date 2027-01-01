package net.notaglitch.solarsim.api.sim;

/**
 * A piece of building land along a road of a city.
 *
 * @param id       the same as long as the lot is there
 * @param column   its block, counted from the middle of the city: 0 is the first to the east of it, -1 the first to the west
 * @param row      0 is the first block south of the middle, -1 the first north of it
 * @param side     where in the block it is, and which road it looks at: {@code north}, {@code south}, {@code east} or {@code west}
 * @param district the number of the city's district it belongs to, or -1 beyond the city, at a road the player drew
 * @param zone     what it is for: one of {@link net.notaglitch.solarsim.api.registry.MapRules#DISTRICTS}, {@code any} if it
 *                 chooses for itself, or "" while nobody has decided
 * @param built    how far the zone is built, 0 to 1
 */
public record CityLot(int id, int column, int row, String side, int district, String zone, double built) {}
