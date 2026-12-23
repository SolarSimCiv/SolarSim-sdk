package net.notaglitch.solarsim.api.client;

/** Key codes for {@link ModInputAction} and InputKeyEvent. They are the same on every platform. */
public final class ModKeys {
    public static final int SPACE = 62, TAB = 61, ENTER = 66, SHIFT = 59, CTRL = 113, ALT = 57, BACKSPACE = 67, DELETE = 112, INSERT = 124,
            HOME = 122, END = 123, PAGE_UP = 92, PAGE_DOWN = 93, UP = 19, DOWN = 20, LEFT = 21, RIGHT = 22, ESCAPE = 111,
            MOUSE_MIDDLE = 1001, MOUSE_RIGHT = 1002;

    private ModKeys() {}

    /** 'A' to 'Z' */
    public static int letter(char c) {
        char u = Character.toUpperCase(c);
        if (u < 'A' || u > 'Z') throw new IllegalArgumentException("Not a letter: " + c);
        return 29 + u - 'A';
    }

    /** 0 to 9, above the letters */
    public static int digit(int n) {
        if (n < 0 || n > 9) throw new IllegalArgumentException("Not a digit: " + n);
        return 7 + n;
    }

    /** F1 to F12 */
    public static int function(int n) {
        if (n < 1 || n > 12) throw new IllegalArgumentException("Not a function key: " + n);
        return 130 + n;
    }
}
