package net.notaglitch.solarsim.api;

import java.util.List;
import java.util.Locale;

/**
 * Identifies the host runtime platform executing the mod.
 */
public enum ModPlatform {
    ANDROID,
    DESKTOP,
    SERVER,
    IOS,
    TVOS,
    XBOX,
    VITA,
    WII;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean supportsJavaBytecode() {
        return this == ANDROID || this == DESKTOP || this == SERVER;
    }

    public boolean isConsoleOrApple() {
        return !supportsJavaBytecode();
    }

    public static List<ModPlatform> allPlatforms() {
        return List.of(ANDROID, DESKTOP, SERVER, IOS, TVOS, XBOX, VITA, WII);
    }

    public static ModPlatform parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Platform cannot be null or blank");
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "android" -> ANDROID;
            case "desktop" -> DESKTOP;
            case "server" -> SERVER;
            case "ios" -> IOS;
            case "tvos" -> TVOS;
            case "xbox" -> XBOX;
            case "vita" -> VITA;
            case "wii" -> WII;
            default -> throw new IllegalArgumentException(
                    "Unknown platform '" + raw + "' (expected: android, desktop, server, ios, tvos, xbox, vita, or wii)");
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
