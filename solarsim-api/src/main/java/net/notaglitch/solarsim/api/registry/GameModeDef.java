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
                          List<Condition> victory, List<Condition> defeat) {
    /** what {@link Rules#off} can turn off */
    public static final Set<String> SWITCHES = Set.of("war", "demands", "pirates", "hazards", "market", "ascension");
    /** those that need a target: {@code resource}, {@code tech} and {@code quest} */
    public static final Set<String> CONDITIONS = Set.of("day", "population", "systems", "worlds", "warships", "resource", "tech",
            "ascension", "rivals_gone", "home_lost", "bankrupt", "met", "explored", "at_war", "at_peace", "quest");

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
     */
    public record Condition(String type, double amount, ModId target) {
        public Condition {
            if (type == null || !CONDITIONS.contains(type)) throw new IllegalArgumentException("Unknown condition " + type + " (expected one of " + CONDITIONS + ")");
            range(amount, 0, 1e12, "amount");
            boolean needs = type.equals("resource") || type.equals("tech") || type.equals("quest");
            if (needs != (target != null)) throw new IllegalArgumentException(type + (needs ? " needs a target" : " takes no target"));
        }
    }
}
