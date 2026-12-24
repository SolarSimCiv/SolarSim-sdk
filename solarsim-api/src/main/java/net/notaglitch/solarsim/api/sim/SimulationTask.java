package net.notaglitch.solarsim.api.sim;

/** Work a mod does on a day of the galaxy's calendar. See {@link SimulationHandle#onScheduled}. */
@FunctionalInterface
public interface SimulationTask {
    /** @param day the day it was set for, which may be a little before now */
    void run(double day);
}
