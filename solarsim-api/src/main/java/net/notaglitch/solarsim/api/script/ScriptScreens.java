package net.notaglitch.solarsim.api.script;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.client.CustomScreen;
import net.notaglitch.solarsim.api.client.GameMenuItem;
import net.notaglitch.solarsim.api.client.GameScreen;
import net.notaglitch.solarsim.api.client.ModCanvas;
import net.notaglitch.solarsim.api.client.ModDialog;
import net.notaglitch.solarsim.api.client.ModHudWidget;
import net.notaglitch.solarsim.api.client.ModMenuButton;
import net.notaglitch.solarsim.api.client.ModTheme;
import net.notaglitch.solarsim.api.client.ModUi;
import net.notaglitch.solarsim.api.client.UiLayout;

/**
 * The script's {@code screens}, and what a {@code screen} and a {@code display} are given. A screen is described anew for
 * every frame; what the player does with it is what its functions answer the next time.
 */
final class ScriptScreens extends ScriptObject {
    /** runs a screen or display of the script's, by the number of its function */
    interface Runner { void run(int code, Object with); }

    private final String mod;
    private final ModUi ui;
    private final boolean elsewhere;
    private final Runner runner;
    private final Map<String, Script.Hook> screens = new HashMap<>(), displays = new HashMap<>();
    /** kept, so that opening one that is open already finds it */
    private final Map<String, Screen> made = new HashMap<>();

    /**
     * @param ui        null where a mod can't have screens
     * @param elsewhere there are none here, but there are for the players: a dedicated server, where nothing happens
     */
    ScriptScreens(String mod, ModUi ui, boolean elsewhere, List<Script.Hook> hooks, Runner runner) {
        this.mod = mod;
        this.ui = ui;
        this.elsewhere = elsewhere;
        this.runner = runner;
        for (Script.Hook h : hooks) {
            if (h.kind.equals("screen")) screens.put(h.name, h);
            if (h.kind.equals("display")) displays.put(h.name, h);
        }
    }

    @Override String kind() { return "set of screens"; }

    @Override Object get(String name) {
        if (!name.equals("current")) return UNKNOWN;
        return ui == null ? null : lower(ui.currentGameScreen().name());
    }

    @Override Object call(String name, ScriptArgs a) {
        if (ui == null) {
            if (elsewhere) return null;
            throw new ScriptException("This platform has no screens for mods: ask supports(\"screens\") first, or name \"screens\" in mod.json's capabilities");
        }
        switch (name) {
            case "open": a.count(1, 1); ui.openScreen(screen(a.text(0))); return null;
            case "close": a.count(0, 0); ui.closeScreen(); return null;
            case "button": { // where, what it says, the screen it opens[, a smaller line]
                a.count(3, 4);
                Screen to = screen(a.text(2));
                GameScreen at = one(GameScreen.class, a.text(0), "screen");
                ui.addMenuButton(new ModMenuButton(ModId.of(to.id + "_on_" + a.text(0)), at, a.text(1), a.count() > 3 ? a.text(3) : "", () -> ui.openScreen(to)));
                return null;
            }
            case "display": a.count(4, 4); ui.registerHudWidget(new Display(hook(displays, a.text(0), "display"), one(ModHudWidget.Anchor.class, a.text(1), "corner"),
                    (float) size(a.num(2)), (float) size(a.num(3)))); return null;
            case "hide": a.count(1, 1); ui.unregisterHudWidget(ModId.of(mod + ":" + hook(displays, a.text(0), "display").name)); return null;
            case "replace": a.count(2, 2); ui.replaceScreen(one(GameScreen.class, a.text(0), "screen"), screen(a.text(1))); return null;
            case "planetMap": a.count(0, 1); return ui.openPlanetMap(a.count() == 0 ? null : a.text(0)); // the world's name; the homeworld without one
            case "globe": a.count(0, 1); return ui.openGlobe(a.count() == 0 ? null : maybe(a, 0));
            case "city": a.count(0, 2); return ui.openCity(a.count() == 0 ? null : maybe(a, 0), a.count() < 2 ? null : maybe(a, 1)); // [world[, city]]
            case "building": a.count(1, 3); return ui.openBuilding(a.count() < 2 ? null : maybe(a, 1), a.count() < 3 ? null : maybe(a, 2), a.id(0)); // building[, world[, city]]
            case "restore": a.count(1, 1); ui.restoreScreen(one(GameScreen.class, a.text(0), "screen")); return null;
            case "goTo": a.count(1, 1); return ui.openGameScreen(one(GameScreen.class, a.text(0), "screen"));
            case "hideItem": a.count(1, 1); ui.hideMenuItem(one(GameMenuItem.class, a.text(0), "menu item")); return null;
            case "showItem": a.count(1, 1); ui.showMenuItem(one(GameMenuItem.class, a.text(0), "menu item")); return null;
            case "message": a.count(2, 2); ui.showDialog(ModDialog.message(ModId.of(mod + ":message"), a.text(0), a.text(1))); return null;
            case "theme": {
                a.count(1, 1);
                if (a.any(0) == null) {
                    ui.setTheme(null);
                    return null;
                }
                if (!(a.any(0) instanceof ScriptMap)) throw new ScriptException("theme() needs a map of colors, or null for the game's own");
                Map<String, Object> m = ((ScriptMap) a.any(0)).items;
                ui.setTheme(new ModTheme(ModId.of(mod + ":theme"), part(m, "background"), part(m, "surface"), part(m, "border"), part(m, "text"),
                        part(m, "mutedText"), part(m, "accent"), part(m, "accentText")));
                return null;
            }
            default: return UNKNOWN;
        }
    }

    private static String maybe(ScriptArgs a, int i) { return a.any(i) == null ? null : a.text(i); }
    private static String lower(String s) { return s.toLowerCase(java.util.Locale.ROOT); }

    private static double size(double dp) {
        if (!(dp >= 1 && dp <= 2000)) throw new ScriptException("A display is 1 to 2000 wide and high");
        return dp;
    }

    private static Script.Hook hook(Map<String, Script.Hook> from, String name, String kind) {
        Script.Hook h = from.get(name);
        if (h == null) throw new ScriptException("There is no " + kind + " " + name + " in the scripts");
        return h;
    }

    private Screen screen(String name) {
        Script.Hook h = hook(screens, name, "screen");
        return made.computeIfAbsent(name, k -> new Screen(h));
    }

    private static <T extends Enum<T>> T one(Class<T> type, String name, String what) {
        for (T t : type.getEnumConstants()) if (lower(t.name()).equals(name)) return t;
        throw new ScriptException("The game has no " + what + " " + name);
    }

    private static int part(Map<String, Object> m, String name) {
        Object c = m.get(name);
        if (!(c instanceof String)) throw new ScriptException("A theme needs a color for " + name + ", such as \"#1A2B3C\"");
        return color((String) c);
    }

    /** #RRGGBB, or #AARRGGBB */
    static int color(String s) {
        boolean good = s.length() == 7 || s.length() == 9;
        for (int i = 0; good && i < s.length(); i++) good = i == 0 ? s.charAt(0) == '#' : Character.digit(s.charAt(i), 16) >= 0 && s.charAt(i) < 128;
        if (!good) throw new ScriptException("Not a color: \"" + s + "\". Colors are \"#RRGGBB\", or \"#AARRGGBB\" to see through");
        long v = Long.parseLong(s.substring(1), 16);
        return (int) (s.length() == 7 ? v | 0xFF000000L : v);
    }

    private final class Screen implements CustomScreen {
        final Script.Hook hook;
        final ModId id;
        final Map<String, Object> done = new HashMap<>();

        Screen(Script.Hook hook) {
            this.hook = hook;
            this.id = ModId.of(mod + ":" + hook.name);
        }

        @Override public ModId id() { return id; }
        @Override public String title() { return hook.about; }
        @Override public void onOpen() { done.clear(); }

        @Override public void build(UiLayout to) {
            Layout l = new Layout(to, done);
            try { runner.run(hook.code, l); }
            finally { l.over = true; }
            done.keySet().retainAll(l.seen); // what is no longer there can't be pressed
        }
    }

    private final class Display implements ModHudWidget {
        final Script.Hook hook;
        final Anchor anchor;
        final float w, h;

        Display(Script.Hook hook, Anchor anchor, float w, float h) {
            this.hook = hook;
            this.anchor = anchor;
            this.w = w;
            this.h = h;
        }

        @Override public ModId id() { return ModId.of(mod + ":" + hook.name); }
        @Override public Anchor anchor() { return anchor; }
        @Override public float widthDp() { return w; }
        @Override public float heightDp() { return h; }
        @Override public void render(ModCanvas canvas, float x, float y, float width, float height, float density) { paint(hook, canvas, x, y, width, height, density); }
    }

    private void paint(Script.Hook hook, ModCanvas canvas, float x, float y, float w, float h, float density) {
        Pen p = new Pen(canvas, x, y, w, h, density);
        try { runner.run(hook.code, p); }
        finally { p.over = true; }
    }

    /** the {@code ui} of a screen */
    private final class Layout extends ScriptObject {
        private final UiLayout to;
        private final Map<String, Object> done;
        final Set<String> seen = new HashSet<>();
        boolean over;

        Layout(UiLayout to, Map<String, Object> done) {
            this.to = to;
            this.done = done;
        }

        @Override String kind() { return "layout"; }

        @Override Object get(String name) {
            switch (name) {
                case "width": return (double) to.widthDp();
                case "compact": return to.compact();
                default: return UNKNOWN;
            }
        }

        /** the same from frame to frame, also when a number in the label changes */
        private String id(String kind, String label) {
            StringBuilder b = new StringBuilder(kind).append(' ');
            for (int i = 0; i < label.length(); i++) {
                char c = label.charAt(i);
                if ((c < '0' || c > '9') && c != '.' && c != ',' && c != '-') b.append(c);
            }
            String base = b.toString(), id = base;
            for (int n = 2; !seen.add(id); n++) id = base + "#" + n;
            return id;
        }

        private Object value(String id, Object now) { return done.containsKey(id) ? done.remove(id) : now; }

        @Override Object call(String name, ScriptArgs a) {
            if (over) throw new ScriptException("A layout can only be used in the screen it was given to");
            switch (name) {
                case "heading": a.count(1, 1); to.heading(words(a, 0)); return null;
                case "text": a.count(1, 1); to.text(words(a, 0)); return null;
                case "caption": a.count(1, 1); to.caption(words(a, 0)); return null;
                case "space": a.count(0, 1); to.space(a.count() == 0 ? 8 : (float) clamp(a.num(0), 0, 500)); return null;
                case "divider": a.count(0, 0); to.divider(); return null;
                case "button": case "mainButton": { // label[, a smaller line[, whether it can be pressed]]: true once, after a press
                    a.count(1, 3);
                    String id = id("button", a.text(0));
                    to.button(id, a.text(0), new UiLayout.ButtonStyle(a.count() > 1 ? words(a, 1) : "", name.equals("mainButton"), a.count() < 3 || a.bool(2)), () -> done.put(id, true));
                    return value(id, false);
                }
                case "buttons": { // side by side: the label that was pressed, or null
                    a.count(1, 1);
                    if (!(a.any(0) instanceof ScriptList)) throw new ScriptException("buttons() needs a list of labels");
                    List<Object> labels = ((ScriptList) a.any(0)).items;
                    if (labels.isEmpty() || labels.size() > 32) throw new ScriptException("buttons() takes 1 to 32 labels");
                    List<Consumer<UiLayout>> cells = new java.util.ArrayList<>();
                    Object pressed = null;
                    for (Object o : labels) {
                        String label = ScriptText.text(o), id = id("button", label);
                        cells.add(c -> c.button(id, label, () -> done.put(id, true)));
                        if (Boolean.TRUE.equals(value(id, false))) pressed = o;
                    }
                    to.columns(120, cells);
                    return pressed;
                }
                case "toggle": { // label, whether it is on: whether it is on now
                    a.count(2, 2);
                    String id = id("toggle", a.text(0));
                    Object now = value(id, a.bool(1));
                    to.toggle(id, a.text(0), (Boolean) now, v -> done.put(id, v));
                    return now;
                }
                case "slider": { // label, value, least, most[, step]: the value now
                    a.count(4, 5);
                    double least = a.num(2), most = a.num(3), step = a.count() > 4 ? a.num(4) : 0;
                    if (!(least < most) || step < 0) throw new ScriptException("A slider goes from a smaller number to a larger one");
                    String id = id("slider", a.text(0));
                    Object now = value(id, a.num(1));
                    to.slider(id, a.text(0), (float) clamp((Double) now, least, most), (float) least, (float) most, (float) step,
                            v -> done.put(id, (double) Math.round(v * 1e6) / 1e6));
                    return now;
                }
                case "field": { // label, text: the text now
                    a.count(2, 2);
                    String id = id("field", a.text(0));
                    Object now = value(id, a.text(1));
                    to.textField(id, a.text(0), (String) now, v -> done.put(id, v.length() > 1000 ? v.substring(0, 1000) : v));
                    return now;
                }
                case "progress": a.count(2, 2); to.progress(a.text(0), (float) clamp(a.num(1), 0, 1)); return null;
                case "image": a.count(3, 3); to.image(a.id(0), (float) clamp(a.num(1), 1, 2000), a.text(2)); return null;
                case "picture": { // a display drawn into the screen: its name, how high, and what it shows in words
                    a.count(3, 3);
                    Script.Hook h = hook(displays, a.text(0), "display");
                    to.canvas(id("picture", h.name), (float) clamp(a.num(1), 1, 2000), a.text(2), (c, x, y, w, hi, d) -> paint(h, c, x, y, w, hi, d), null);
                    return null;
                }
                default: return UNKNOWN;
            }
        }
    }

    private static String words(ScriptArgs a, int i) { return ScriptText.text(a.any(i)); }
    private static double clamp(double v, double least, double most) { return Math.max(least, Math.min(most, v)); }

    /** what a display draws with; places and sizes are in dp from its own corner */
    private final class Pen extends ScriptObject {
        private final ModCanvas c;
        private final float x, y, w, h, d;
        boolean over;

        Pen(ModCanvas c, float x, float y, float w, float h, float d) {
            this.c = c;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.d = d;
        }

        @Override String kind() { return "drawing"; }

        @Override Object get(String name) {
            switch (name) {
                case "width": return (double) (w / d);
                case "height": return (double) (h / d);
                default: return UNKNOWN;
            }
        }

        private float x(ScriptArgs a, int i) { return x + dp(a, i); }
        private float y(ScriptArgs a, int i) { return y + dp(a, i); }
        private float dp(ScriptArgs a, int i) { return (float) clamp(a.num(i), -1e5, 1e5) * d; }

        @Override Object call(String name, ScriptArgs a) {
            if (over) throw new ScriptException("A drawing can only be used in the display it was given to");
            switch (name) {
                case "rect": // x, y, width, height, color[, corner radius]
                    a.count(5, 6);
                    if (a.count() == 5) c.drawRect(x(a, 0), y(a, 1), x(a, 0) + dp(a, 2), y(a, 1) + dp(a, 3), color(a.text(4)), true, 0);
                    else c.drawRoundRect(x(a, 0), y(a, 1), x(a, 0) + dp(a, 2), y(a, 1) + dp(a, 3), dp(a, 5), color(a.text(4)), true, 0);
                    return null;
                case "circle": a.count(4, 4); c.drawCircle(x(a, 0), y(a, 1), Math.max(0, dp(a, 2)), color(a.text(3)), true, 0); return null;
                case "ring": a.count(5, 5); c.drawCircle(x(a, 0), y(a, 1), Math.max(0, dp(a, 2)), color(a.text(3)), false, Math.max(0, dp(a, 4))); return null;
                case "line": a.count(6, 6); c.drawLine(x(a, 0), y(a, 1), x(a, 2), y(a, 3), color(a.text(4)), Math.max(0, dp(a, 5))); return null;
                case "text": a.count(5, 6); c.drawText(words(a, 0), x(a, 1), y(a, 2), Math.max(1, dp(a, 3)), color(a.text(4)), a.count() > 5 && a.bool(5)); return null;
                case "textWidth": a.count(2, 3); return (double) (c.measureText(words(a, 0), Math.max(1, dp(a, 1)), a.count() > 2 && a.bool(2)) / d);
                case "image": a.count(5, 6); c.drawImage(a.id(0), x(a, 1), y(a, 2), x(a, 1) + dp(a, 3), y(a, 2) + dp(a, 4), a.count() > 5 ? (float) clamp(a.num(5), 0, 1) : 1); return null;
                case "polygon": { // [x, y, x, y, ...], color
                    a.count(2, 2);
                    if (!(a.any(0) instanceof ScriptList)) throw new ScriptException("polygon() needs a list of places: [x, y, x, y, ...]");
                    List<Object> at = ((ScriptList) a.any(0)).items;
                    if (at.size() < 6 || at.size() % 2 != 0 || at.size() > 512) throw new ScriptException("polygon() needs 3 to 256 places, an x and a y for each");
                    float[] p = new float[at.size()];
                    for (int i = 0; i < p.length; i++) {
                        if (!(at.get(i) instanceof Double)) throw new ScriptException("polygon() needs numbers");
                        p[i] = (i % 2 == 0 ? x : y) + (float) clamp((Double) at.get(i), -1e5, 1e5) * d;
                    }
                    c.drawPolygon(p, color(a.text(1)), true, 0);
                    return null;
                }
                default: return UNKNOWN;
            }
        }
    }
}
