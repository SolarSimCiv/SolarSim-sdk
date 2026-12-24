package net.notaglitch.solarsim.api.sim;

import java.util.Optional;

/**
 * The running simulation. Use it, and the handles it gives, from events, commands, scheduled tasks and screens;
 * never from {@code ModScheduler.runAsync}, where every call throws {@link IllegalStateException}.
 */
public interface SimulationHandle {
    /** The open galaxy. Empty on the title screen and in Versus. */
    Optional<GalaxyHandle> galaxy();

    /** The empire played here. Empty whenever {@link #galaxy()} is. */
    Optional<EmpireHandle> empire();

    /**
     * Whether what this mod changes counts: single player, and the host of a co-op game. For a player who has joined one,
     * the handles only read, and calls that would change something do nothing.
     */
    boolean authoritative();

    /**
     * Offers this mod's version of one of the game's calculations. Only possible during {@code onLoad}, once per system.
     * It takes effect in a galaxy when its owner allows it, and asks again when the mod's file changes.
     *
     * @param description what it changes, shown to the player who decides
     */
    <I, O> void replace(SimulationSystem<I, O> system, String description, SystemReplacement<I, O> replacement);

    /** Whether this mod's version of the system is the one in use in the open galaxy. */
    boolean replaces(SimulationSystem<?, ?> system);
}
