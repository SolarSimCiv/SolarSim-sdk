package net.notaglitch.solarsim.api.scheduler;

public interface ScheduledTask {
    void cancel();
    boolean isCancelled();
}
