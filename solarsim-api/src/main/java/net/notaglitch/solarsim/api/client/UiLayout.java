package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;
import java.util.function.Consumer;

/**
 * Lays out a {@link CustomScreen} or {@link ModDialog} from top to bottom, in the active theme and the player's UI scale.
 * Everything that can be pressed is at least 48 dp high and can be reached with touch, mouse, keyboard and controller.
 * Ids tell elements apart between frames: keep them unique on the screen and the same from frame to frame.
 */
public interface UiLayout {
    /** what can be used across, in dp */
    float widthDp();

    /** a phone held upright, or a narrow window */
    default boolean compact() { return widthDp() < 520f; }

    void heading(String text);

    /** wraps over as many lines as it needs */
    void text(String text);

    /** as text, smaller and quieter */
    void caption(String text);

    void space(float dp);

    void divider();

    default void button(String id, String label, Runnable onPress) { button(id, label, ButtonStyle.NORMAL, onPress); }

    void button(String id, String label, ButtonStyle style, Runnable onPress);

    void toggle(String id, String label, boolean on, Consumer<Boolean> onChange);

    /** step 0: any value in between */
    void slider(String id, String label, float value, float min, float max, float step, Consumer<Float> onChange);

    /** opens the game's own text prompt when pressed */
    void textField(String id, String label, String value, Consumer<String> onChange);

    /** fraction from 0 to 1 */
    void progress(String label, float fraction);

    /** a PNG from the mod's own assets, as wide as its shape allows. The description is shown if it can't be */
    void image(ModId asset, float heightDp, String description);

    /** drawn by the mod in the space it is given. onTap may be null; without one it can't be highlighted either */
    void canvas(String id, float heightDp, String description, Painter painter, Runnable onTap);

    /** a framed group */
    void card(Consumer<UiLayout> content);

    /** side by side while each gets at least minColumnDp, else in as many rows as it takes */
    void columns(float minColumnDp, List<Consumer<UiLayout>> cells);

    @FunctionalInterface
    interface Painter {
        void paint(ModCanvas canvas, float x, float y, float width, float height, float density);
    }

    record ButtonStyle(String subtitle, boolean primary, boolean enabled) {
        public static final ButtonStyle NORMAL = new ButtonStyle("", false, true);
        public static final ButtonStyle PRIMARY = new ButtonStyle("", true, true);
        public static final ButtonStyle DISABLED = new ButtonStyle("", false, false);

        public ButtonStyle { subtitle = subtitle == null ? "" : subtitle; }

        public ButtonStyle withSubtitle(String text) { return new ButtonStyle(text, primary, enabled); }

        public ButtonStyle withEnabled(boolean on) { return new ButtonStyle(subtitle, primary, on); }
    }
}
