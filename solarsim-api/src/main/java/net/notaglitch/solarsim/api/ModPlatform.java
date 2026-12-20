package net.notaglitch.solarsim.api;

import java.util.List;
import java.util.Locale;

/**
 * Identifies the host runtime platform executing the mod.
 */
public enum ModPlatform {
    ANDROID,
    DESKTOP,
    SERVER;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ModPlatform parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Platform cannot be null or blank");
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "android" -> ANDROID;
            case "desktop" -> DESKTOP;
            case "server" -> SERVER;
            default -> throw new IllegalArgumentException(
                    "Unknown platform '" + raw + "' (expected: android, desktop, or server)");
        };
    }

    public static List<ModPlatform> defaultForSide(ModSide side) {
        if (side == null || side == ModSide.UNIVERSAL) {
            return List.of(ANDROID, DESKTOP, SERVER);
        }
        return switch (side) {
            case SERVER -> List.of(SERVER);
            case CLIENT -> List.of(ANDROID, DESKTOP);
            case UNIVERSAL -> List.of(ANDROID, DESKTOP, SERVER);
        };
    }
}
