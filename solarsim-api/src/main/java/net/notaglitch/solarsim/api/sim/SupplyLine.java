package net.notaglitch.solarsim.api.sim;

/** A supply line that joins two systems' stocks. {@code jumps} is how long it is, which is what it costs. */
public record SupplyLine(int fromSystem, int toSystem, int jumps) {}
