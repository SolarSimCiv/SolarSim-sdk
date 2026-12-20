package net.notaglitch.solarsim.api.scheduler;

/**
 * Sandbox-safe scheduler replacing {@code Thread}, {@code Timer}, and {@code Executors}.
 * All tasks are automatically cancelled when a mod is disabled/unloaded or a server session ends.
 */
public interface ModScheduler {
    ScheduledTask runLater(long delayTicks, Runnable task);
    ScheduledTask runRepeating(long initialDelayTicks, long periodTicks, Runnable task);
    ScheduledTask runAsync(Runnable task);
}
