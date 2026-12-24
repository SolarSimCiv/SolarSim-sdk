package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A way to make galaxies, from {@code data/worldgen/*.json}. Players choose one on the New Galaxy screen, or a game mode
 * names it. A copy is saved with the galaxy, so it stays as it was made when the mod changes or is taken away.
 *
 * @param stars     how much likelier each kind of star is than usual, by {@link #STARS}. 0 leaves it out
 * @param worlds    the same for each type of world, where that type can form, by {@link #WORLDS}. {@code terran} worlds
 *                  only form when it is given here
 * @param planets   how many worlds a star gets, or null for the usual number. A star without the room gets fewer
 * @param moons     how many of the usual moons are kept, 0 to 1
 * @param resources what worlds yield, as a multiple of the usual, by one of the game's six resources
 * @param systems   star systems made by hand
 * @param names     names for the ordinary stars, used in random order until they run out
 */
public record WorldGenDef(ModId id, String name, String description, Map<String, Double> stars, Map<String, Double> worlds,
                          Range planets, double moons, Map<ModId, Double> resources, List<Place> systems, List<String> names) {
    /** by the game's number for them. A supermassive black hole is only ever at the centre */
    public static final List<String> STARS = List.of("red_dwarf", "orange_dwarf", "sun_like", "blue_giant", "binary", "white_dwarf", "pulsar", "black_hole");
    /** by the game's number for them. {@code bio} is a living world */
    public static final List<String> WORLDS = List.of("rocky", "desert", "ocean", "terran", "ice", "lava", "toxic", "gas", "ice_giant", "comet", "bio");
    /** where a hand-made system can be */
    public static final Set<String> WHERE = Set.of("anywhere", "core", "middle", "rim");
    public static final int MAX_WORLDS = 12;

    public WorldGenDef {
        if (id == null) throw new IllegalArgumentException("World generation needs an id");
        name = name == null || name.isBlank() ? id.path() : name.trim();
        if (name.length() > 40) throw new IllegalArgumentException("Names are at most 40 characters: " + id);
        description = description == null ? "" : description.trim();
        if (description.length() > 400) throw new IllegalArgumentException("Descriptions are at most 400 characters: " + id);
        stars = weights(stars, STARS, "star");
        if (!stars.isEmpty()) {
            double calm = 0;
            for (String s : List.of("red_dwarf", "orange_dwarf", "sun_like", "binary")) calm += stars.getOrDefault(s, 1.0);
            if (calm <= 0) throw new IllegalArgumentException("Homeworlds need red dwarfs, orange dwarfs, sun-like or binary stars: " + id);
        }
        worlds = weights(worlds, WORLDS, "world");
        if (worlds.containsKey("bio") || worlds.containsKey("comet")) throw new IllegalArgumentException("Living worlds follow the galaxy's LIFE setting, and comets aren't worlds: " + id);
        range(moons, 0, 1, "moons");
        resources = yields(resources);
        systems = systems == null ? List.of() : List.copyOf(systems);
        if (systems.size() > 64) throw new IllegalArgumentException("At most 64 systems: " + id);
        names = names == null ? List.of() : List.copyOf(names);
        if (names.size() > 2000) throw new IllegalArgumentException("At most 2000 names: " + id);
        for (String n : names) label(n);
    }

    static void range(double n, double min, double max, String what) {
        if (!(n >= min && n <= max)) throw new IllegalArgumentException(what + " must be " + min + " to " + max);
    }

    static void label(String n) {
        if (n == null || n.isBlank() || n.length() > 30) throw new IllegalArgumentException("Names are 1 to 30 characters: " + n);
        for (int i = 0; i < n.length(); i++) if (n.charAt(i) < ' ' || "|/;~,:".indexOf(n.charAt(i)) >= 0) throw new IllegalArgumentException("Names can't contain | / ; ~ , or a colon: " + n);
    }

    private static Map<String, Double> weights(Map<String, Double> in, List<String> known, String what) {
        if (in == null || in.isEmpty()) return Map.of();
        for (Map.Entry<String, Double> e : in.entrySet()) {
            if (!known.contains(e.getKey())) throw new IllegalArgumentException("Unknown " + what + " " + e.getKey() + " (expected one of " + known + ")");
            range(e.getValue(), 0, 100, e.getKey());
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(in));
    }

    static Map<ModId, Double> yields(Map<ModId, Double> in) {
        if (in == null || in.isEmpty()) return Map.of();
        for (Map.Entry<ModId, Double> e : in.entrySet()) {
            if (VanillaIds.resourceIndex(e.getKey()) < 0) throw new IllegalArgumentException("Worlds yield the game's own six resources, not " + e.getKey());
            range(e.getValue(), 0, 10, e.getKey().toString());
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(in));
    }

    /** From {@code min} to {@code max}, both included, 0 to {@link #MAX_WORLDS}. */
    public record Range(int min, int max) {
        public Range {
            if (min < 0 || max < min || max > MAX_WORLDS) throw new IllegalArgumentException("planets must be 0 to " + MAX_WORLDS + ", the lower number first");
        }
    }

    /**
     * Star systems made by hand. Each takes the place of an ordinary star, so the hyperlanes stay as they are.
     *
     * @param name   its name; more than one of them are numbered
     * @param star   one of {@link #STARS}, or null to keep the star that is there
     * @param where  one of {@link #WHERE}
     * @param count  how many there are, 1 to 100
     * @param chance how likely each of them is to be there, 0 to 1
     * @param worlds its worlds from the inside out; none leaves the star without any
     */
    public record Place(String name, String star, String where, int count, double chance, List<World> worlds) {
        public Place {
            label(name);
            if (star != null && !STARS.contains(star)) throw new IllegalArgumentException("Unknown star " + star + " (expected one of " + STARS + ")");
            where = where == null ? "anywhere" : where;
            if (!WHERE.contains(where)) throw new IllegalArgumentException("Unknown place " + where + " (expected one of " + WHERE + ")");
            range(count, 1, 100, "count");
            range(chance, 0, 1, "chance");
            worlds = worlds == null ? List.of() : List.copyOf(worlds);
            if (worlds.size() > MAX_WORLDS) throw new IllegalArgumentException("At most " + MAX_WORLDS + " worlds in a system");
        }
    }

    /**
     * @param name      null for the star's name and a letter
     * @param type      one of {@link #WORLDS} but {@code comet}
     * @param mass      0 for a usual one of its type, or up to 120. The game keeps it to what the star can hold, and to 15 unless it is a giant
     * @param orbit     distance from the star, or 0 for the next free orbit. The game moves worlds apart that are too close
     * @param moons     how many, 0 to 8. Those that don't fit are left out
     * @param resources what it yields, as a multiple of the usual, on top of the galaxy's own
     */
    public record World(String name, String type, double mass, double orbit, boolean rings, int moons, Map<ModId, Double> resources) {
        public World {
            if (name != null) label(name);
            if (!WORLDS.contains(type) || type.equals("comet")) throw new IllegalArgumentException("Unknown type of world " + type + " (expected one of " + WORLDS + ")");
            range(mass, 0, 120, "mass");
            range(orbit, 0, 1150, "orbit");
            range(moons, 0, 8, "moons");
            resources = yields(resources);
        }
        public World(String type) { this(null, type, 0, 0, false, 0, null); }
    }
}
