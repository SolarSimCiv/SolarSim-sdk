package net.notaglitch.solarsim.api.sim;

/**
 * A piece of road between two crossings that lie next to each other. The crossing in the middle of a city is column 0, row 0.
 *
 * @param across whether it runs eastward from the crossing, to the next column; otherwise southward, to the next row
 * @param column the crossing it begins at, counted eastward, -13 to 13
 * @param row    counted southward, -13 to 13
 */
public record CityRoad(boolean across, int column, int row) {}
