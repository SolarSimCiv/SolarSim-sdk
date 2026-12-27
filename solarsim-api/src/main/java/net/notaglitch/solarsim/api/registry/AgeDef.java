package net.notaglitch.solarsim.api.registry;

import java.util.List;
import net.notaglitch.solarsim.api.ModId;

/**
 * An age before space travel, from {@code data/ages/*.json}. A game mode with a {@link GameModeDef.Home} goes through its
 * ages in order; an age is over once all its goals are met.
 *
 * @param from    the year it begins, negative before year 1
 * @param to      the year the calendar slows down at: it never runs past this until the age is over
 * @param minutes about how long it takes at normal speed, which sets the pace of the calendar
 * @param goals   any of {@link GameModeDef#CONDITIONS}
 * @param sky     colors of its screens: the top of the page and what is highlighted
 */
public record AgeDef(ModId id, String name, String description, double from, double to, double minutes, List<GameModeDef.Condition> goals, int sky, int accent) {
    public AgeDef {
        if (id == null) throw new IllegalArgumentException("An age needs an id");
        WorldGenDef.label(name);
        description = description == null ? "" : description.trim();
        if (description.length() > 600) throw new IllegalArgumentException("Descriptions are at most 600 characters: " + id);
        WorldGenDef.range(from, -1e7, 1e5, "from");
        WorldGenDef.range(to, -1e7, 1e5, "to");
        if (to <= from) throw new IllegalArgumentException("An age ends after it begins: " + id);
        WorldGenDef.range(minutes, 0.1, 600, "minutes");
        goals = goals == null ? List.of() : List.copyOf(goals);
        if (goals.size() > 8) throw new IllegalArgumentException("At most 8 goals: " + id);
        sky |= 0xFF000000;
        accent |= 0xFF000000;
    }
}
