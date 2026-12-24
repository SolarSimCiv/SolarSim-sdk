package net.notaglitch.solarsim.api.sim;

import java.util.function.Supplier;

/**
 * A mod's own version of one of the game's calculations. It must depend only on the input: the game may run it at any
 * time, more than once, and on every player's machine.
 */
@FunctionalInterface
public interface SystemReplacement<I, O> {
    /**
     * @param input   what the calculation works from
     * @param vanilla the game's own answer, worked out only when asked for
     * @return the answer to use. The game keeps its own if this is null, out of range, or throws
     */
    O run(I input, Supplier<O> vanilla);
}
