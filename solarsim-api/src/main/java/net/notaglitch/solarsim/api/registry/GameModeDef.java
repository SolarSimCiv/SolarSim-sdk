package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.ModifierKey;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A way to start and play a galaxy: a scenario, a ruleset, or with its mod's other content a total conversion. Players
 * choose it on the New Galaxy screen, and it stays with the galaxy.
 *
 * @param victory winning needs all of these; none leaves the Ascension Gate as the way to win
 * @param defeat  any one of these ends the game; none means it can't be lost
 */
public record GameModeDef(ModId id, String name, String description, Setup setup, Start start, Rules rules,
                          List<Condition> victory, List<Condition> defeat, Home home) {
    public GameModeDef(ModId id, String name, String description, Setup setup, Start start, Rules rules, List<Condition> victory, List<Condition> defeat) {
        this(id, name, description, setup, start, rules, victory, defeat, null);
    }
    /** what {@link Rules#off} can turn off */
    public static final Set<String> SWITCHES = Set.of("war", "demands", "pirates", "hazards", "market", "ascension", "natives");
    /** those that need a target: {@code resource}, {@code tech} and {@code quest} */
    public static final Set<String> CONDITIONS = Set.of("day", "population", "systems", "worlds", "warships", "resource", "tech",
            "ascension", "rivals_gone", "home_lost", "bankrupt", "met", "explored", "at_war", "at_peace", "quest",
            "people", "regions", "building", "age", "choice", "stability", "health", "country_war", "tribe_met", "tribe_unmet", "tribe_behind",
            "generation", "heirs", "partner", "no_partner", "partner_tribe", "partner_country");
    /** those that need a target */
    private static final Set<String> TARGETS = Set.of("resource", "tech", "quest", "building", "age", "choice");

    public GameModeDef {
        if (id == null) throw new IllegalArgumentException("A game mode needs an id");
        name = name == null || name.isBlank() ? id.path() : name.trim();
        if (name.length() > 40) throw new IllegalArgumentException("Game mode names are at most 40 characters: " + id);
        description = description == null ? "" : description.trim();
        if (description.length() > 400) throw new IllegalArgumentException("Game mode descriptions are at most 400 characters: " + id);
        setup = setup == null ? new Setup(null, null, null, null, null, null, null, null, null, null) : setup;
        start = start == null ? new Start(null, null, null, 0) : start;
        rules = rules == null ? new Rules(null, null, null, null, false) : rules;
        victory = victory == null ? List.of() : List.copyOf(victory);
        defeat = defeat == null ? List.of() : List.copyOf(defeat);
        if (victory.size() > 16 || defeat.size() > 16) throw new IllegalArgumentException("At most 16 conditions: " + id);
    }

    private static void range(Number n, double min, double max, String what) {
        if (n != null && !(n.doubleValue() >= min && n.doubleValue() <= max)) throw new IllegalArgumentException(what + " must be " + min + " to " + max);
    }

    /**
     * A start before space travel: the game begins on the map of the homeworld and goes through these ages. After the last
     * one, day 0 of the usual game begins.
     *
     * @param ages      {@link AgeDef}s, in order
     * @param people    how many there are at first. A unit is a family in the first age and a city district in the last
     * @param food      in store at first
     * @param materials likewise
     * @param countries the age in which other countries appear, or null for none
     * @param least     how many countries, at least
     * @param most      and at most, up to 12
     * @param names     what they are called, in any order
     * @param words     other names for technologies, buildings and choices, by who the people are: a species, or
     *                  {@code ocean}, {@code land} or {@code rock} for all others that live there. {@code stage1} to
     *                  {@code stage5} are what a settlement is called as it grows
     * @param tribes     how many other tribes live near where the player begins, 0 to 6. They show on the map once they are met,
     *                   when the player's land reaches theirs or an event makes contact
     * @param tribeNames what they are called, in any order
     * @param zones      the age from which players can zone their settlements, or null for never. Until they do, every settlement
     *                   is balanced, which changes nothing
     * @param family     whether those who lead the people grow old and their children follow them, or null: the commander the
     *                   player made leads through all ages
     */
    public record Home(List<ModId> ages, double people, double food, double materials, ModId countries, int least, int most, List<String> names,
                       Map<String, Map<String, String>> words, int tribes, List<String> tribeNames, ModId zones, Family family) {
        public Home(List<ModId> ages, double people, double food, double materials, ModId countries, int least, int most, List<String> names,
                    Map<String, Map<String, String>> words) {
            this(ages, people, food, materials, countries, least, most, names, words, 0, null, null, null);
        }
        /** without {@code zones} and {@code family}, as mods for earlier versions make it */
        public Home(List<ModId> ages, double people, double food, double materials, ModId countries, int least, int most, List<String> names,
                    Map<String, Map<String, String>> words, int tribes, List<String> tribeNames) {
            this(ages, people, food, materials, countries, least, most, names, words, tribes, tribeNames, null, null);
        }
        public Home {
            ages = ages == null ? List.of() : List.copyOf(ages);
            if (ages.isEmpty() || ages.size() > 24) throw new IllegalArgumentException("A start before space travel has 1 to 24 ages");
            if (zones != null && !ages.contains(zones)) throw new IllegalArgumentException("zones has to be one of the ages, not " + zones);
            range(people, 1, 100, "people");
            range(food, 0, 1e6, "food");
            range(materials, 0, 1e6, "materials");
            range(least, 0, 12, "least");
            range(most, least, 12, "most");
            names = names == null ? List.of() : List.copyOf(names);
            if (names.size() > 200) throw new IllegalArgumentException("At most 200 names");
            for (String n : names) WorldGenDef.label(n);
            range(tribes, 0, 6, "tribes");
            tribeNames = tribeNames == null ? List.of() : List.copyOf(tribeNames);
            if (tribeNames.size() > 200) throw new IllegalArgumentException("At most 200 names");
            for (String n : tribeNames) WorldGenDef.label(n);
            Map<String, Map<String, String>> all = new java.util.LinkedHashMap<>();
            if (words != null) for (Map.Entry<String, Map<String, String>> e : words.entrySet()) {
                who(e.getKey(), "words");
                if (e.getValue().size() > 500) throw new IllegalArgumentException("At most 500 words for " + e.getKey());
                for (String n : e.getValue().values()) WorldGenDef.label(n);
                all.put(e.getKey(), Map.copyOf(e.getValue()));
            }
            words = Map.copyOf(all);
        }
    }

    /**
     * The family that leads a people before space travel. It begins with the commander the player made. Each head of the
     * family may have a partner, whom the player chooses among three or leaves to the family, and children who take after
     * both. It is about looks and stories: nothing it does changes a number by itself.
     *
     * @param heirs how many times in each age a new head of the family takes over, 1 to 20
     * @param names what the children and those from the player's own people are called, by who they are: a species, or
     *              {@code ocean}, {@code land} or {@code rock}. Without any the game makes names up
     */
    public record Family(int heirs, Map<String, List<String>> names) {
        public Family {
            range(heirs, 1, 20, "heirsPerAge");
            Map<String, List<String>> all = new LinkedHashMap<>();
            if (names != null) for (Map.Entry<String, List<String>> e : names.entrySet()) {
                who(e.getKey(), "names");
                if (e.getValue().size() > 500) throw new IllegalArgumentException("At most 500 names for " + e.getKey());
                for (String n : e.getValue()) if (n == null || n.isBlank() || n.length() > 24) throw new IllegalArgumentException("Names are 1 to 24 characters, not " + n);
                all.put(e.getKey(), List.copyOf(e.getValue()));
            }
            names = Collections.unmodifiableMap(all);
        }
    }

    private static void who(String key, String what) {
        if (!Set.of("ocean", "land", "rock").contains(key) && !key.contains(":")) throw new IllegalArgumentException(what + " are by species id, ocean, land or rock, not " + key);
    }

    /**
     * How the galaxy is made. What is null is left to the player; the rest can't be changed.
     *
     * @param stars     50 to 2000
     * @param habitable percent of stars with living worlds, 0 to 100
     * @param shape     the number of the galaxy shape, from 0
     * @param lanes     how many hyperlanes, from 0 for the fewest
     * @param hazards   percent of stars that are hazard stars, 0 to 100, to the nearest choice there is
     * @param rivals    computer civilizations
     * @param reveal    the whole map known from the start
     * @param worldgen  a {@link WorldGenDef} that makes the galaxy
     */
    public record Setup(Integer stars, Integer habitable, Integer shape, Integer lanes, Integer hazards, Long seed,
                        Boolean rivals, Boolean reveal, ModId speciesId, ModId worldgen) {
        public Setup(Integer stars, Integer habitable, Integer shape, Integer lanes, Integer hazards, Long seed,
                     Boolean rivals, Boolean reveal, ModId speciesId) {
            this(stars, habitable, shape, lanes, hazards, seed, rivals, reveal, speciesId, null);
        }
        public Setup {
            range(stars, 50, 2000, "stars");
            range(habitable, 0, 100, "habitable");
            range(shape, 0, 100, "shape");
            range(lanes, 0, 100, "lanes");
            range(hazards, 0, 100, "hazards");
            range(seed, 1, 999_999_999_999L, "seed");
        }
    }

    /**
     * What the empire starts with.
     *
     * @param resources set to these amounts; the others stay as usual
     * @param techs     known from the start, on top of the usual ones
     * @param worlds    settled on top of the homeworld, where there are fitting worlds
     */
    public record Start(Map<ModId, Double> resources, List<ModId> techs, List<World> worlds, double warships) {
        public Start {
            resources = resources == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(resources));
            for (Double d : resources.values()) range(d, 0, 1e9, "A starting stock");
            techs = techs == null ? List.of() : List.copyOf(techs);
            worlds = worlds == null ? List.of() : List.copyOf(worlds);
            if (worlds.size() > 32) throw new IllegalArgumentException("At most 32 starting worlds");
            range(warships, 0, 10_000, "warships");
        }
    }

    /**
     * A world settled from the start: the nearest one free that the species can live on, at least this far from home.
     *
     * @param jumps      0 to 50
     * @param population millions; 0 for the usual number of settlers
     */
    public record World(int jumps, double population, int mine, int farm, boolean spaceport) {
        public World {
            range(jumps, 0, 50, "jumps");
            range(population, 0, 1e6, "population");
            range(mine, 0, 20, "mine");
            range(farm, 0, 20, "farm");
        }
    }

    /**
     * What is different as long as the galaxy lasts.
     *
     * @param modifiers   {@link ModifierKey} names and what they multiply by
     * @param off         parts of the game that don't happen, of {@link #SWITCHES}
     * @param lockedTechs technologies nobody can research
     * @param only        rules ({@link RuleDef}), quests, events, civilizations and roles of this mod that work in this mode and in no galaxy without it
     * @param overrides   choosing the mode also allows this mod's changes to the game's own numbers and calculations, which
     *                    otherwise wait for the player's approval. The New Galaxy screen says so
     */
    public record Rules(Map<String, Double> modifiers, Set<String> off, List<ModId> lockedTechs, List<ModId> only, boolean overrides) {
        public Rules {
            modifiers = modifiers == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(modifiers));
            for (Map.Entry<String, Double> e : modifiers.entrySet()) {
                ModifierKey.valueOf(e.getKey());
                range(e.getValue(), 0.01, 100, e.getKey());
            }
            off = off == null ? Set.of() : Collections.unmodifiableSet(new LinkedHashSet<>(off));
            for (String s : off) if (!SWITCHES.contains(s)) throw new IllegalArgumentException("Unknown switch " + s + " (expected one of " + SWITCHES + ")");
            lockedTechs = lockedTechs == null ? List.of() : List.copyOf(lockedTechs);
            only = only == null ? List.of() : List.copyOf(only);
        }
    }

    /**
     * Reached when the empire has {@code amount} or more of something. {@code ascension} (the Gate is built), {@code rivals_gone}
     * (there were other civilizations, and none is left), {@code home_lost} and {@code bankrupt} (no credits) take no amount;
     * {@code tech} has a technology as its target and {@code resource} a resource. {@code met} counts the civilizations met,
     * {@code explored} the systems visited; {@code at_war} and {@code at_peace} take no amount, and {@code quest} needs a quest
     * that ended well as its target.
     *
     * <p>Before space travel: {@code people} counts the units of {@link Home}, {@code regions} those held, {@code building}
     * how many there are of its target (at least one), {@code stability} and {@code health} are 0 to 100, {@code choice} is
     * what was chosen, {@code country_war} a war with another country, and {@code age} the age it is now.
     *
     * <p>With a {@link Family}: {@code generation} counts the heads of the family, the founder being the first, and {@code heirs}
     * the children of the one who leads now. {@code partner} and {@code no_partner} say whether that one has a partner,
     * {@code partner_tribe} and {@code partner_country} that the partner comes from another tribe or country.
     */
    public record Condition(String type, double amount, ModId target) {
        public Condition {
            if (type == null || !CONDITIONS.contains(type)) throw new IllegalArgumentException("Unknown condition " + type + " (expected one of " + CONDITIONS + ")");
            range(amount, 0, 1e12, "amount");
            boolean needs = TARGETS.contains(type);
            if (needs != (target != null)) throw new IllegalArgumentException(type + (needs ? " needs a target" : " takes no target"));
        }
    }
}
