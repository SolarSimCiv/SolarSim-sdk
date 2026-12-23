package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

import java.util.Objects;

/**
 * A button of a mod's own among the game's: a row on the title screen, in the pause menu or in Options, or a tab next to
 * Empire and Research ({@link GameScreen#GAME}). Labels are drawn in the game's style and cut short if they don't fit.
 */
public record ModMenuButton(ModId id, GameScreen screen, String label, String subtitle, Runnable onPress) {
    public ModMenuButton {
        Objects.requireNonNull(id);
        Objects.requireNonNull(onPress);
        if (screen != GameScreen.TITLE && screen != GameScreen.PAUSE && screen != GameScreen.OPTIONS && screen != GameScreen.GAME)
            throw new IllegalArgumentException("Buttons can be added to TITLE, PAUSE, OPTIONS and GAME, not " + screen);
        if (label == null || label.isBlank()) throw new IllegalArgumentException("A button needs a label");
        subtitle = subtitle == null ? "" : subtitle;
    }
}
