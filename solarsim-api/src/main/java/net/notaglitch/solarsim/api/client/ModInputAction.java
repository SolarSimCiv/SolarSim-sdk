package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

import java.util.Objects;

/**
 * Something a mod does when a key, mouse button or controller button is pressed. The player sees it on the controls page and
 * can change or empty both. The game's own keys and buttons always come first: a default that is already in use is left
 * empty. VR controllers count as controllers. On touch screens, touchButton puts a button on the maps; on a screen of its own
 * a mod has {@link UiLayout} buttons for that.
 *
 * @param key a code from {@link ModKeys}, or 0 for none
 * @param button null for none
 * @param onRelease may be null. Always called after onPress, also when another screen opens in between
 */
public record ModInputAction(ModId id, String label, Scope scope, int key, PadButton button, boolean touchButton,
                             Runnable onPress, Runnable onRelease) {
    public enum Scope {
        /** the star system and the galaxy map, with nothing open over them */
        MAPS,
        /** this mod's own {@link CustomScreen}s */
        CUSTOM_SCREEN,
        BOTH
    }

    /** by the labels of an Xbox controller; the player sees the symbols of the one in hand */
    public enum PadButton { A, B, X, Y, LB, RB, LT, RT, LS, RS, UP, DOWN, LEFT, RIGHT, VIEW, MENU, P1, P2, P3, P4, MISC, TOUCHPAD }

    public ModInputAction {
        Objects.requireNonNull(id);
        Objects.requireNonNull(scope);
        Objects.requireNonNull(onPress);
        if (label == null || label.isBlank()) throw new IllegalArgumentException("An action needs a label");
        if (key < 0) throw new IllegalArgumentException("Unknown key " + key);
    }
}
