package net.notaglitch.solarsim.api;

/**
 * Declares which runtime sides a mod targets.
 */
public enum ModSide {
    /** Runs only on the server/host; vanilla clients can join without installing this mod. */
    SERVER,
    /** Runs only on clients (Desktop / Android); no server installation required. */
    CLIENT,
    /** Runs on both server and client (shared content, custom packets, synced registries). */
    UNIVERSAL;

    public static ModSide parse(String raw) {
        if (raw == null || raw.isBlank()) return UNIVERSAL;
        return switch (raw.trim().toLowerCase()) {
            case "server", "dedicated" -> SERVER;
            case "client" -> CLIENT;
            case "universal", "both", "common" -> UNIVERSAL;
            default -> throw new IllegalArgumentException("Unknown ModSide: " + raw);
        };
    }
}
