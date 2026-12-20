package net.notaglitch.solarsim.api.event;

/** Listener execution ordering (LOWEST runs first, MONITOR runs last for read-only observation). */
public enum EventPriority {
    LOWEST,
    LOW,
    NORMAL,
    HIGH,
    HIGHEST,
    MONITOR
}
