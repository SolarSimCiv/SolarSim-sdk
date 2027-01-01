package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Definition of how a people looks and dresses, from {@code data/people/*.json}.
 * Models the procedural math-based shapes, proportions, palettes, outfits, articulated part slots,
 * and rare/named visitors used by {@code PeopleArt} and the standalone People Creator.
 */
public record PersonDef(
        ModId id,
        String name,
        String kind,
        String sub,
        Body body,
        List<Palette> palettes,
        Map<String, Outfit> clothes,
        List<Part> parts,
        List<Named> named,
        List<Variant> variants
) {
    public static final int MAX_PALETTES = 32;
    public static final int MAX_PARTS = 32;
    public static final int MAX_SHAPES_PER_PART = 64;
    public static final int MAX_TOTAL_SHAPES = 128;
    public static final int MAX_TOTAL_POINTS = 2048;
    /** in a whole file, all variants together; the limits above are for what one person has */
    public static final int MAX_FILE_PARTS = 256;
    public static final int MAX_FILE_SHAPES = 1024;
    public static final int MAX_FILE_POINTS = 16384;
    public static final int MAX_VARIANTS = 8;
    public static final int MAX_OPTIONS = 32;
    public static final int MAX_NAMED = 64;
    public static final double MAX_COORD = 40.0;
    public static final int MAX_LOOK_LENGTH = 4096;

    public static final List<String> KINDS = List.of(
            "human", "animal", "reptile", "aquatic", "robot", "insect", "astro", "avian", "custom"
    );

    public static final Map<String, List<String>> SUBS_BY_KIND = Map.of(
            "human", List.of("human"),
            "animal", List.of(
                    "cat", "dog", "fox", "wolf", "rabbit", "bear", "mouse", "deer",
                    "raccoon", "goat", "lion", "red_panda", "hamster", "snow_leopard", "desert_fox"
            ),
            "reptile", List.of(
                    "gecko", "iguana", "snake", "frog", "crocodile", "chameleon",
                    "turtle", "horned_lizard", "frilled_lizard", "newt"
            ),
            "aquatic", List.of(
                    "reef_fish", "shark", "axolotl", "angler", "seal", "orca", "dolphin", "walrus"
            ),
            "robot", List.of("robot"),
            "insect", List.of("moth", "butterfly"),
            "astro", List.of("astrolynx"),
            "avian", List.of("corvid", "jay", "parrot", "cockatoo", "cardinal"),
            "custom", List.of()
    );

    public static final List<String> TOPS = List.of("bare", "one_shoulder", "sleeveless", "short", "long", "armor");
    public static final List<String> BOTTOMS = List.of("loincloth", "skirt", "robe", "shorts", "trousers");
    public static final List<String> EXTRAS = List.of(
            "belt", "buttons", "lapels", "zip", "stripes", "cloak", "scarf",
            "beads", "apron", "fur_trim", "sash", "vest", "badge", "coat_tails"
    );
    public static final List<String> ITEMS = List.of(
            "none", "spear", "staff", "basket", "book", "lantern", "tablet",
            "hammer", "jar", "flower", "fish", "fruit", "seed", "orbs"
    );
    public static final List<String> HATS = List.of("none", "headband", "straw", "hood", "cap");
    public static final List<String> ERAS = List.of("default", "stone", "ancient", "medieval", "modern", "space");
    public static final List<String> SLOTS = List.of(
            "behind", "tail", "torso", "head_behind", "head", "hat", "far_arm", "near_arm", "hand", "feet"
    );
    public static final List<String> DETAILS = List.of("always", "normal", "fine");

    public static final Set<String> COLOR_TOKENS = Set.of(
            "skin", "skin_shade", "skin_bright",
            "belly", "belly_shade",
            "mark", "mark_shade",
            "hair", "hair_shade", "hair_bright",
            "eye", "glow", "top", "legs", "trim", "leather",
            "metal", "metal2", "accent", "ink", "white"
    );

    private static final Pattern HEX_COLOR = Pattern.compile("^#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$");
    private static final Pattern LOOK_STRING = Pattern.compile("^[A-Za-z0-9_=.,:;+-]*$");

    private static final Pattern VARIANT_ID = Pattern.compile("^[a-z0-9_]{1,24}$");

    /** without variants: everyone has the same parts */
    public PersonDef(ModId id, String name, String kind, String sub, Body body, List<Palette> palettes, Map<String, Outfit> clothes, List<Part> parts, List<Named> named) {
        this(id, name, kind, sub, body, palettes, clothes, parts, named, List.of());
    }

    public PersonDef {
        if (id == null) throw new IllegalArgumentException("A person definition needs an id");
        WorldGenDef.label(name);
        kind = norm(kind, "kind");
        if (!KINDS.contains(kind)) {
            throw new IllegalArgumentException("Unknown kind \"" + kind + "\" (expected one of " + KINDS + "): " + id);
        }
        if (sub != null) {
            sub = norm(sub, "sub");
            List<String> validSubs = SUBS_BY_KIND.getOrDefault(kind, List.of());
            if (!validSubs.contains(sub)) {
                throw new IllegalArgumentException("Sub \"" + sub + "\" does not belong to kind \"" + kind + "\" (expected " + validSubs + "): " + id);
            }
        }
        body = body == null ? Body.DEFAULT : body;
        palettes = palettes == null ? List.of() : List.copyOf(palettes);
        if (palettes.size() > MAX_PALETTES) {
            throw new IllegalArgumentException("A person definition allows at most " + MAX_PALETTES + " palettes: " + id);
        }
        clothes = clothes == null ? Map.of() : Map.copyOf(clothes);
        for (String era : clothes.keySet()) {
            if (!ERAS.contains(era)) {
                throw new IllegalArgumentException("Unknown clothes era \"" + era + "\" (expected one of " + ERAS + "): " + id);
            }
        }
        parts = parts == null ? List.of() : List.copyOf(parts);
        variants = variants == null ? List.of() : List.copyOf(variants);
        checkVariants(variants, parts, id.toString());
        checkPartsBudget(parts, variants, id.toString());
        named = named == null ? List.of() : List.copyOf(named);
        if (named.size() > MAX_NAMED) {
            throw new IllegalArgumentException("A person definition allows at most " + MAX_NAMED + " named entries: " + id);
        }
        for (Named n : named) {
            for (Part p : n.extraParts()) {
                if (p.variant() != null) throw new IllegalArgumentException("The extraParts of a named entry can't have a variant: " + id + " (named " + n.name() + ")");
            }
            checkPartsBudget(n.extraParts(), List.of(), id + " (named " + n.name() + ")");
        }
    }

    private static void checkVariants(List<Variant> variants, List<Part> parts, String owner) {
        if (variants.size() > MAX_VARIANTS) throw new IllegalArgumentException(owner + " has more than " + MAX_VARIANTS + " variants");
        Set<String> groups = new java.util.HashSet<>(), known = new java.util.HashSet<>();
        for (Variant v : variants) {
            if (!groups.add(v.id())) throw new IllegalArgumentException("Two variants are called \"" + v.id() + "\": " + owner);
            for (Option o : v.options()) known.add(v.id() + "." + o.id());
        }
        for (Part p : parts) if (p.variant() != null && !known.contains(p.variant())) {
            throw new IllegalArgumentException("A part has the variant \"" + p.variant() + "\", which is not one of " + new java.util.TreeSet<>(known) + ": " + owner);
        }
    }

    /** What one person has at the most: the parts everyone has, and of each variant its largest option. */
    private static void checkPartsBudget(List<Part> list, List<Variant> variants, String owner) {
        int[] file = new int[3];
        Map<String, int[]> by = new java.util.HashMap<>();
        for (Part p : list) {
            int points = 0;
            for (Shape s : p.shapes()) points += s.pointCount();
            int[] of = by.computeIfAbsent(p.variant() == null ? "" : p.variant(), x -> new int[3]);
            for (int[] to : new int[][]{file, of}) {
                to[0]++;
                to[1] += p.shapes().size();
                to[2] += points;
            }
        }
        if (file[0] > MAX_FILE_PARTS || file[1] > MAX_FILE_SHAPES || file[2] > MAX_FILE_POINTS) {
            throw new IllegalArgumentException(owner + " exceeds " + MAX_FILE_PARTS + " parts, " + MAX_FILE_SHAPES + " shapes or " + MAX_FILE_POINTS
                    + " points in all its variants together (" + file[0] + ", " + file[1] + ", " + file[2] + ")");
        }
        int[] one = by.getOrDefault("", new int[3]).clone();
        for (Variant v : variants) {
            int[] most = new int[3];
            for (Option o : v.options()) {
                int[] n = by.getOrDefault(v.id() + "." + o.id(), new int[3]);
                for (int i = 0; i < 3; i++) most[i] = Math.max(most[i], n[i]);
            }
            for (int i = 0; i < 3; i++) one[i] += most[i];
        }
        if (one[0] > MAX_PARTS) {
            throw new IllegalArgumentException(owner + " has more than " + MAX_PARTS + " parts");
        }
        int totalShapes = one[1];
        int totalPoints = one[2];
        if (totalShapes > MAX_TOTAL_SHAPES) {
            throw new IllegalArgumentException(owner + " exceeds " + MAX_TOTAL_SHAPES + " total shapes (" + totalShapes + ")");
        }
        if (totalPoints > MAX_TOTAL_POINTS) {
            throw new IllegalArgumentException(owner + " exceeds " + MAX_TOTAL_POINTS + " total points (" + totalPoints + ")");
        }
    }

    private static String norm(String raw, String field) {
        if (raw == null || raw.isBlank()) throw new IllegalArgumentException(field + " is required");
        return raw.trim().toLowerCase(Locale.ROOT);
    }

    static boolean isValidColor(String color) {
        return color != null && (COLOR_TOKENS.contains(color) || HEX_COLOR.matcher(color).matches());
    }

    /** Proportions and biological traits matching {@code PeopleArt.Look}. */
    public record Body(
            double tallMin,
            double tallMax,
            double wideMin,
            double wideMax,
            Boolean digitigrade,
            Boolean scaly,
            Boolean eggs,
            Boolean shoes,
            Boolean extraArms
    ) {
        public static final Body DEFAULT = new Body(0.91, 1.07, 0.86, 1.18, null, null, null, null, null);

        public Body {
            WorldGenDef.range(tallMin, 0.5, 1.6, "tallMin");
            WorldGenDef.range(tallMax, 0.5, 1.6, "tallMax");
            if (tallMin > tallMax) throw new IllegalArgumentException("tallMin cannot exceed tallMax");
            WorldGenDef.range(wideMin, 0.5, 1.6, "wideMin");
            WorldGenDef.range(wideMax, 0.5, 1.6, "wideMax");
            if (wideMin > wideMax) throw new IllegalArgumentException("wideMin cannot exceed wideMax");
        }
    }

    /** Color palette for one variant of a people; {@code 0} inherits the kind's default tone. */
    public record Palette(int skin, int belly, int mark, int hair, int eye, int glow) {}

    /** Wardrobe pool for an era (empty list = use default pool for that era). */
    public record Outfit(
            List<String> tops,
            List<String> bottoms,
            List<String> extras,
            List<String> items,
            List<String> hats,
            List<Integer> colors,
            List<Integer> trimColors
    ) {
        public Outfit {
            tops = checkedList(tops, TOPS, "tops");
            bottoms = checkedList(bottoms, BOTTOMS, "bottoms");
            extras = checkedList(extras, EXTRAS, "extras");
            items = checkedList(items, ITEMS, "items");
            hats = checkedList(hats, HATS, "hats");
            colors = colors == null ? List.of() : List.copyOf(colors);
            trimColors = trimColors == null ? List.of() : List.copyOf(trimColors);
        }

        private static List<String> checkedList(List<String> raw, List<String> allowed, String field) {
            if (raw == null || raw.isEmpty()) return List.of();
            String[] out = new String[raw.size()];
            for (int i = 0; i < raw.size(); i++) {
                String v = norm(raw.get(i), field);
                if (!allowed.contains(v)) {
                    throw new IllegalArgumentException("Unknown value \"" + v + "\" in " + field + " (expected one of " + allowed + ")");
                }
                out[i] = v;
            }
            return List.of(out);
        }
    }

    /**
     * One procedural math shape drawn in person units (ground at {@code 0, 0}, ~20 units tall, {@code +x} facing, {@code y} down).
     */
    public record Shape(
            Form form,
            List<Double> points,
            double width,
            double from,
            double sweep,
            double alpha,
            String color,
            boolean unlit
    ) {
        public enum Form { DISC, OVAL, POLYGON, BLOB, LINE, ARC, LIMB, GLOW }

        public Shape {
            if (form == null) throw new IllegalArgumentException("Shape form is required");
            points = points == null ? List.of() : List.copyOf(points);
            for (double v : points) {
                if (!Double.isFinite(v) || Math.abs(v) > MAX_COORD) {
                    throw new IllegalArgumentException("Shape coordinate " + v + " must be between -" + MAX_COORD + " and " + MAX_COORD);
                }
            }
            switch (form) {
                case DISC, GLOW -> {
                    if (points.size() != 3 || !(points.get(2) > 0)) {
                        throw new IllegalArgumentException(form.name().toLowerCase(Locale.ROOT) + " needs [x, y, radius] with radius > 0");
                    }
                }
                case OVAL, ARC -> {
                    if (points.size() != 4 || !(points.get(2) > 0) || !(points.get(3) > 0)) {
                        throw new IllegalArgumentException(form.name().toLowerCase(Locale.ROOT) + " needs [x, y, rx, ry] with rx, ry > 0");
                    }
                }
                case LINE -> {
                    if (points.size() != 4) {
                        throw new IllegalArgumentException("line needs [x0, y0, x1, y1]");
                    }
                }
                case LIMB -> {
                    if (points.size() != 6 || !(points.get(2) > 0) || !(points.get(5) > 0)) {
                        throw new IllegalArgumentException("limb needs [x0, y0, r0, x1, y1, r1] with r0, r1 > 0");
                    }
                }
                case POLYGON, BLOB -> {
                    if (points.size() < 6 || points.size() > 128 || points.size() % 2 != 0) {
                        throw new IllegalArgumentException(form.name().toLowerCase(Locale.ROOT) + " needs 3 to 64 (x, y) pairs");
                    }
                }
            }
            WorldGenDef.range(width, 0.01, 10.0, "width");
            WorldGenDef.range(from, -720.0, 720.0, "from");
            WorldGenDef.range(sweep, -720.0, 720.0, "sweep");
            WorldGenDef.range(alpha, 0.0, 1.0, "alpha");
            color = color == null || color.isBlank() ? "skin" : color.trim();
            if (COLOR_TOKENS.contains(color.toLowerCase(Locale.ROOT))) {
                color = color.toLowerCase(Locale.ROOT);
            }
            if (!isValidColor(color)) {
                throw new IllegalArgumentException("Invalid color \"" + color + "\" (use a hex color or one of " + COLOR_TOKENS + ")");
            }
        }

        int pointCount() {
            return switch (form) {
                case DISC, GLOW -> 1;
                case OVAL, ARC, LINE, LIMB -> 2;
                case POLYGON, BLOB -> points.size() / 2;
            };
        }
    }

    /**
     * Something of which there are several versions, such as crowns: each person has one of the options, which stays theirs, can be
     * chosen for a commander and is inherited. Parts with {@code variant} set to {@code "variant.option"} belong to that option.
     */
    public record Variant(String id, String name, List<Option> options) {
        public Variant {
            checkVariantId(id);
            WorldGenDef.label(name);
            options = options == null ? List.of() : List.copyOf(options);
            if (options.size() < 2 || options.size() > MAX_OPTIONS) throw new IllegalArgumentException("The variant \"" + id + "\" needs 2 to " + MAX_OPTIONS + " options");
            Set<String> seen = new java.util.HashSet<>();
            boolean any = false;
            for (Option o : options) {
                if (!seen.add(o.id())) throw new IllegalArgumentException("The variant \"" + id + "\" has two options called \"" + o.id() + "\"");
                any |= o.weight() > 0;
            }
            if (!any) throw new IllegalArgumentException("The variant \"" + id + "\" needs an option with a weight above 0");
        }
    }

    /** One version. {@code weight}: how common it is beside the others; 0 is only there to be chosen. */
    public record Option(String id, String name, int weight) {
        public Option {
            checkVariantId(id);
            WorldGenDef.label(name);
            WorldGenDef.range(weight, 0, 1000, "weight");
        }

        public Option(String id, String name) { this(id, name, 1); }
    }

    private static void checkVariantId(String id) {
        if (id == null || !VARIANT_ID.matcher(id).matches()) {
            throw new IllegalArgumentException("The id of a variant or option is 1 to 24 of a-z, 0-9 and _, not \"" + id + "\"");
        }
    }

    /** An articulated body-part layer attached to one of {@link #SLOTS}. {@code variant}: whose it is, as {@code "variant.option"}, or null for everyone. */
    public record Part(
            String slot,
            boolean replace,
            String detail,
            double sway,
            List<Shape> shapes,
            String variant
    ) {
        public Part(String slot, boolean replace, String detail, double sway, List<Shape> shapes) { this(slot, replace, detail, sway, shapes, null); }

        public Part {
            variant = variant == null || variant.isBlank() ? null : variant.trim();
            slot = norm(slot, "slot");
            if (!SLOTS.contains(slot)) {
                throw new IllegalArgumentException("Unknown part slot \"" + slot + "\" (expected one of " + SLOTS + ")");
            }
            detail = detail == null || detail.isBlank() ? "always" : norm(detail, "detail");
            if (!DETAILS.contains(detail)) {
                throw new IllegalArgumentException("Unknown detail level \"" + detail + "\" (expected one of " + DETAILS + ")");
            }
            WorldGenDef.range(sway, -45.0, 45.0, "sway");
            shapes = shapes == null ? List.of() : List.copyOf(shapes);
            if (shapes.isEmpty() || shapes.size() > MAX_SHAPES_PER_PART) {
                throw new IllegalArgumentException("A part needs 1 to " + MAX_SHAPES_PER_PART + " shapes");
            }
        }
    }

    /** A rare visitor or named preset character (optionally carrying a {@code People Creator} encoded look string). */
    public record Named(
            String name,
            int oneIn,
            String look,
            Palette palette,
            List<Part> extraParts
    ) {
        public Named {
            WorldGenDef.label(name);
            WorldGenDef.range(oneIn, 0, 1_000_000, "oneIn");
            if (look != null) {
                look = look.trim();
                if (look.isEmpty()) {
                    look = null;
                } else {
                    if (look.length() > MAX_LOOK_LENGTH) {
                        throw new IllegalArgumentException("Named look string exceeds " + MAX_LOOK_LENGTH + " characters: " + name);
                    }
                    if (!LOOK_STRING.matcher(look).matches()) {
                        throw new IllegalArgumentException("Named look string contains invalid characters: " + name);
                    }
                }
            }
            extraParts = extraParts == null ? List.of() : List.copyOf(extraParts);
        }
    }
}
