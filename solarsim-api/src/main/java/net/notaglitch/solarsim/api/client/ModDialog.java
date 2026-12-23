package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A box over whatever is open, shown one at a time in the order they were asked for. Every button closes it before its
 * action runs. Back closes it too, and runs onDismiss. content and onDismiss may be null.
 */
public record ModDialog(ModId id, String title, String message, Consumer<UiLayout> content, List<Button> buttons, Runnable onDismiss) {
    public static final int MAX_BUTTONS = 3;

    public record Button(String label, boolean primary, Runnable onPress) {
        public Button {
            if (label == null || label.isBlank()) throw new IllegalArgumentException("A button needs a label");
        }
    }

    public ModDialog {
        Objects.requireNonNull(id);
        title = title == null ? "" : title;
        message = message == null ? "" : message;
        buttons = buttons == null || buttons.isEmpty() ? List.of(new Button("OK", true, null)) : List.copyOf(buttons);
        if (buttons.size() > MAX_BUTTONS) throw new IllegalArgumentException("At most " + MAX_BUTTONS + " buttons");
    }

    public static ModDialog message(ModId id, String title, String message) {
        return new ModDialog(id, title, message, null, null, null);
    }

    public static ModDialog confirm(ModId id, String title, String message, String yes, Runnable onYes, String no) {
        return new ModDialog(id, title, message, null, List.of(new Button(yes, true, onYes), new Button(no, false, null)), null);
    }
}
