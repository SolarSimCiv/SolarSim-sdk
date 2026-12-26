package com.example.menus;

import java.util.ArrayList;
import java.util.List;
import net.notaglitch.solarsim.api.storage.ModStorage;

/** What the mod remembers on this device, for every galaxy. Use the world methods of ModStorage for things that belong to one. */
final class Notes {
    private static final int MOST = 50;
    private final ModStorage storage;
    private final List<String> lines = new ArrayList<>();
    private boolean showDay;
    private float size;

    Notes(ModStorage storage) {
        this.storage = storage;
        storage.getConfigString("lines").ifPresent(s -> lines.addAll(List.of(s.split("\n"))));
        showDay = !"off".equals(storage.getConfigString("show_day").orElse(""));
        size = "large".equals(storage.getConfigString("size").orElse("")) ? 1.5f : 1f;
    }

    List<String> lines() { return lines; }
    boolean showDay() { return showDay; }
    float size() { return size; }

    void add(String line) {
        if (line.isBlank()) return;
        lines.add(0, line.replace('\n', ' ').trim());
        while (lines.size() > MOST) lines.remove(MOST);
        storage.putConfigString("lines", String.join("\n", lines));
    }

    void clear() {
        lines.clear();
        storage.removeConfigKey("lines");
    }

    void showDay(boolean on) {
        showDay = on;
        storage.putConfigString("show_day", on ? "on" : "off");
    }

    void size(float to) {
        size = to;
        storage.putConfigString("size", to > 1.25f ? "large" : "small");
    }
}
