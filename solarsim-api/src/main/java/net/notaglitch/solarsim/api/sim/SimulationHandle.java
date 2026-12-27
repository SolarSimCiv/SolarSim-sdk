package net.notaglitch.solarsim.api.sim;

import java.util.Optional;

/**
 * The running simulation. Use it, and the handles it gives, from events, commands, scheduled tasks and screens;
 * never from {@code ModScheduler.runAsync}, where every call throws {@link IllegalStateException}.
 */
public interface SimulationHandle {
    /** The open galaxy. Empty on the title screen, and up to 0.8.8c8.7-snapshot6 in Versus. */
    Optional<GalaxyHandle> galaxy();

    /**
     * The empire played here. Empty whenever {@link #galaxy()} is. In Versus it is the player's own; on a dedicated Versus
     * server it is only there while a mod handles something about one player, and is that player's.
     */
    Optional<EmpireHandle> empire();

    /**
     * Whether what this mod changes counts: single player, the host of a co-op game, and everyone's own empire in Versus. For a player who has joined a co-op game,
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

    /**
     * Names work this mod can plan for a day of the galaxy's calendar. Only possible during {@code onLoad}. The plans are
     * saved with the galaxy, so a mod gives the same names every time it loads.
     *
     * @param task 1 to 64 letters, digits, dots, dashes or underscores
     */
    default void onScheduled(String task, SimulationTask work) { throw new UnsupportedOperationException("Needs a newer game"); }

    /**
     * Plans named work. Everything due runs once, in order of day, then of mod id, then of name, at any game speed.
     * Planning the same name again replaces the plan.
     *
     * @param day       of the galaxy's calendar. A day that has gone by means the next moment
     * @param everyDays 0 for once, or how long after that it comes again, from 0.25
     */
    default void schedule(String task, double day, double everyDays) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** Whether there was a plan to cancel. */
    default boolean unschedule(String task) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** The day each of this mod's plans comes next, by name. */
    default java.util.Map<String, Double> scheduled() { throw new UnsupportedOperationException("Needs a newer game"); }

    /** This mod's stream of the galaxy's random numbers with that name. */
    default SimRandom random(String stream) { throw new UnsupportedOperationException("Needs a newer game"); }

    /**
     * Says which version of its galaxy metadata this mod writes, and how to bring older ones up to it. Only possible during
     * {@code onLoad}. When a galaxy opens, before any event, the game gives the steps all of the mod's metadata as one object
     * of strings, and keeps the result only if every step succeeds. A galaxy that has no version counts as 0.
     * If a step fails, or the galaxy was written by a newer version of the mod, its metadata stays as it was and
     * can't be read or changed: {@link #stateProblem()} says why.
     *
     * @param schema 1 or more
     * @param steps  by the version they start from
     */
    default void stateSchema(int schema, java.util.Map<Integer, net.notaglitch.solarsim.api.contract.StateMigration.Step> steps) { throw new UnsupportedOperationException("Needs a newer game"); }

    /**
     * Gives one of this mod's {@code WorldGenDef}s code of its own. Only possible during {@code onLoad}, once for each.
     *
     * @see WorldGenerator
     */
    default void worldGenerator(net.notaglitch.solarsim.api.ModId worldGen, WorldGenerator generator) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** Why this mod's metadata in the open galaxy can't be used, or empty. */
    default Optional<String> stateProblem() { throw new UnsupportedOperationException("Needs a newer game"); }
}
