package net.notaglitch.solarsim.api.sim;

/** Where something is in its star system and how it moves, in the units of the system view. Gravity's constant is 1 there. */
public record Motion(double x, double y, double vx, double vy, double mass) {}
