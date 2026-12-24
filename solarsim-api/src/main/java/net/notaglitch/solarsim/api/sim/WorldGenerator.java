package net.notaglitch.solarsim.api.sim;

/**
 * A mod's own code for making galaxies. It runs once, when the host creates a galaxy with the {@code WorldGenDef} it belongs
 * to, before anyone's homeworld is chosen. What it changed is saved with the galaxy and sent to everyone who joins, consoles
 * included, so it never runs again for that galaxy. If it throws, the galaxy stays as the definition alone made it.
 */
@FunctionalInterface
public interface WorldGenerator {
    /** @param random follows from the galaxy's seed: use nothing else that depends on chance */
    void generate(GalaxyDraft galaxy, SimRandom random);
}
