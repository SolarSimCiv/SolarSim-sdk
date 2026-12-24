package net.notaglitch.solarsim.api.sim;

/**
 * Random numbers that belong to the galaxy: they follow from its seed, the mod and the stream's name, and where the stream
 * has got to is saved. Playing the same galaxy the same way gives the same numbers. For a player who has joined, drawing
 * a number doesn't move the stream on.
 */
@FunctionalInterface
public interface SimRandom {
    long nextLong();

    /** 0 up to, but not including, 1 */
    default double nextDouble() { return (nextLong() >>> 11) * 0x1.0p-53; }

    /** 0 up to, but not including, {@code bound} */
    default int nextInt(int bound) {
        if (bound <= 0) throw new IllegalArgumentException("The bound must be above 0");
        return (int) Math.min(bound - 1L, (long) (nextDouble() * bound));
    }

    /** true this share of the time */
    default boolean chance(double probability) { return nextDouble() < probability; }
}
