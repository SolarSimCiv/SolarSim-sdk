package net.notaglitch.solarsim.api.sim;

/**
 * What became of something that was ordered the way a player orders it: with the same checks, and at the same price.
 *
 * @param message what the game would tell the player. If it wasn't done, why not
 */
public record OrderResult(boolean done, String message) {}
