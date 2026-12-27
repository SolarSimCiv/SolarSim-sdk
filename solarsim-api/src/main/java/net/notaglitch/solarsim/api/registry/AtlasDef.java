package net.notaglitch.solarsim.api.registry;

import java.util.List;
import java.util.Map;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.asset.VisualDef;

/**
 * How the Technology Atlas shows a mod's technologies, from {@code data/atlas/*.json}, instead of as a galaxy.
 *
 * @param layout    {@code timeline} (parts from left to right), {@code rings} (parts round a middle), {@code tree} (from the
 *                  bottom up) or {@code custom}, where every technology has its place in {@link #places}
 * @param places    x and y by technology, one step apart being 1. Any layout can move single technologies with it
 * @param parts     the parts of the tree, in order. A technology belongs to the first that names its age or itself, or to the last
 */
public record AtlasDef(ModId id, String name, String layout, List<Part> parts, Map<ModId, Place> places) {
    public static final List<String> LAYOUTS = List.of("timeline", "rings", "tree", "custom");
    public static final List<String> PATTERNS = List.of("none", "cave", "clay", "bronze", "papyrus", "manuscript", "engraving", "blueprint", "stars", "grid", "waves");
    public static final List<String> SHAPES = List.of("circle", "square", "hexagon", "shield", "arch", "gear", "tablet", "diamond", "custom");
    public static final List<String> LINES = List.of("curved", "straight", "stepped");

    public record Place(double x, double y) {
        public Place {
            WorldGenDef.range(x, -1000, 1000, "x");
            WorldGenDef.range(y, -1000, 1000, "y");
        }
    }

    /**
     * @param age        the technologies of this {@link AgeDef}, or null
     * @param techs      and these
     * @param top        background colors, from the top down
     * @param pattern    drawn over them, of {@link #PATTERNS}
     * @param ink        the color the pattern is drawn in
     * @param shape      of a technology, of {@link #SHAPES}
     * @param outline    x and y pairs from -1 to 1 for the shape {@code custom}
     * @param fill       the color of a technology that is known, and its edge
     * @param line       how technologies are joined, of {@link #LINES}
     * @param dashed     the lines are broken
     * @param art        more shapes on the background, as in an icon: its middle is the middle of the part
     */
    public record Part(String name, ModId age, List<ModId> techs, int top, int bottom, String pattern, int ink, String shape, List<Double> outline,
                       int fill, int edge, String line, int lineColor, boolean dashed, List<VisualDef.IconShape> art) {
        public Part {
            name = name == null ? "" : name.trim();
            if (name.length() > 40) throw new IllegalArgumentException("Names are at most 40 characters: " + name);
            techs = techs == null ? List.of() : List.copyOf(techs);
            pattern = pattern == null ? "none" : pattern;
            shape = shape == null ? "circle" : shape;
            line = line == null ? "curved" : line;
            known(PATTERNS, pattern, "pattern");
            known(SHAPES, shape, "shape");
            known(LINES, line, "line");
            outline = outline == null ? List.of() : List.copyOf(outline);
            if (shape.equals("custom") != !outline.isEmpty()) throw new IllegalArgumentException("The shape custom needs an outline, and no other has one");
            if (!outline.isEmpty() && (outline.size() < 6 || outline.size() > 128 || outline.size() % 2 != 0)) throw new IllegalArgumentException("An outline has 3 to 64 points");
            for (double d : outline) WorldGenDef.range(d, -1.5, 1.5, "outline");
            art = art == null ? List.of() : List.copyOf(art);
            if (art.size() > VisualDef.MAX_ICON_SHAPES) throw new IllegalArgumentException("At most " + VisualDef.MAX_ICON_SHAPES + " shapes");
        }
    }

    public AtlasDef {
        if (id == null) throw new IllegalArgumentException("An atlas needs an id");
        name = name == null || name.isBlank() ? id.path() : name.trim();
        if (name.length() > 40) throw new IllegalArgumentException("Names are at most 40 characters: " + id);
        layout = layout == null ? "timeline" : layout;
        known(LAYOUTS, layout, "layout");
        parts = parts == null ? List.of() : List.copyOf(parts);
        if (parts.isEmpty() || parts.size() > 24) throw new IllegalArgumentException("An atlas has 1 to 24 parts: " + id);
        places = places == null ? Map.of() : Map.copyOf(places);
    }

    static void known(List<String> all, String x, String what) {
        if (!all.contains(x)) throw new IllegalArgumentException("Unknown " + what + " " + x + " (expected one of " + all + ")");
    }

    /** the part a technology belongs to */
    public int partOf(TechDef t) {
        for (int i = 0; i < parts.size(); i++) {
            Part p = parts.get(i);
            if (p.techs().contains(t.id()) || p.age() != null && p.age().equals(t.age())) return i;
        }
        return parts.size() - 1;
    }
}
