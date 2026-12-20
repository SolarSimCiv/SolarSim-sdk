package net.notaglitch.solarsim.api;

/**
 * Logger scoped to a single mod, routed to the host game/server log file and console.
 */
public interface ModLogger {
    void debug(String message);
    void info(String message);
    void warn(String message);
    void error(String message);
    void error(String message, Throwable error);
}
