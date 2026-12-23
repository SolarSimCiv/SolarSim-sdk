package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

import java.util.Objects;

/**
 * Colors, as 0xAARRGGBB, for mod screens and dialogs and for the game's own menus, buttons and prompts. Planets, stars and
 * what colors mean in the simulation never change. Text has to be readable: anything under a contrast of 4.5 to 1
 * is refused. accentText is what is written on accent.
 */
public record ModTheme(ModId id, int background, int surface, int border, int text, int mutedText, int accent, int accentText) {
    public static final float MIN_CONTRAST = 4.5f;

    public ModTheme {
        Objects.requireNonNull(id);
        background |= 0xFF000000;
        surface |= 0xFF000000;
        text |= 0xFF000000;
        mutedText |= 0xFF000000;
        accent |= 0xFF000000;
        accentText |= 0xFF000000;
        need("text on background", text, background);
        need("text on surface", text, surface);
        need("mutedText on background", mutedText, background);
        need("mutedText on surface", mutedText, surface);
        need("accentText on accent", accentText, accent);
    }

    private static void need(String what, int a, int b) {
        float c = contrast(a, b);
        if (c < MIN_CONTRAST) throw new IllegalArgumentException(what + " has a contrast of " + Math.round(c * 10) / 10f + ", and needs " + MIN_CONTRAST);
    }

    /** the WCAG contrast ratio of two opaque colors, from 1 to 21 */
    public static float contrast(int a, int b) {
        double x = luminance(a), y = luminance(b);
        return (float) ((Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05));
    }

    private static double luminance(int c) {
        return 0.2126 * linear(c >> 16 & 255) + 0.7152 * linear(c >> 8 & 255) + 0.0722 * linear(c & 255);
    }

    private static double linear(int v) {
        double s = v / 255.0;
        return s <= 0.04045 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }
}
