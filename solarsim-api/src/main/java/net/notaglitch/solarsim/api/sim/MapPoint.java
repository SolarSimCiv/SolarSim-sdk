package net.notaglitch.solarsim.api.sim;

/**
 * A place on a world, in degrees.
 *
 * @param longitude 0 to 360, eastward from the left edge of the flat map
 * @param latitude  -90, the south pole, to 90, the north pole
 */
public record MapPoint(double longitude, double latitude) {}
