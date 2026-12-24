package net.notaglitch.solarsim.api.scheduler;

/**
 * Sandbox-safe scheduler replacing {@code Thread}, {@code Timer}, and {@code Executors}.
 * All tasks are automatically cancelled when a mod is disabled or unloaded, as the mods a server sent are on leaving it.
 * A mod can have a limited number of tasks waiting (1024, or what the server's owner set); more throw an exception.
 */
public interface ModScheduler {
    ScheduledTask runLater(long delayTicks, Runnable task);
    ScheduledTask runRepeating(long initialDelayTicks, long periodTicks, Runnable task);
    ScheduledTask runAsync(Runnable task);
}
