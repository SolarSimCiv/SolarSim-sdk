package net.notaglitch.solarsim.api.registry;

import java.util.List;
import java.util.Map;
import java.util.Set;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.ModifierKey;

/**
 * How a building is put on the planet map, from {@code "map"} in {@code data/buildings/*.json}. A building with these has a
 * place of its own, and is seen there from space as well.
 *
 * @param ground     where it can stand: {@code ocean}, {@code land}, {@code rock}, {@code coast} (land beside the sea), or
 *                   {@code home}: wherever its people live
 * @param settlement people live in it: it holds the land around it, and grows from a camp to a city with its level
 * @param needs      a deposit the region has to have, of {@link #DEPOSITS}, or null
 * @param limit      how many a civilization can have, or 0 for any number
 * @param spacing    how far it stays from others, in degrees
 * @param group      of the buildings of a group only one can ever be built, or null
 * @param size       how large it is drawn: 1 for a house, 3 for a wonder
 * @param shape      how it is drawn where there is no icon for it, of {@link #SHAPES}
 * @param age        from this age on, or null
 * @param lastAge    can't be begun after this one, or null
 * @param workers    how many people it needs, in the units {@link GameModeDef.Home} counts them in
 * @param home       what it makes before space travel, as in {@link HomeStats}
 * @param legacy     as in {@link ChoiceDef}
 */
public record MapRules(Set<String> ground, boolean settlement, String needs, int limit, double spacing, String group, double size, String shape,
                       ModId age, ModId lastAge, double workers, Map<String, Double> home, Map<ModifierKey, Double> legacy) {
    public static final List<String> GROUNDS = List.of("ocean", "land", "rock", "coast", "home");
    public static final List<String> DEPOSITS = List.of("game", "fish", "fertile", "clay", "stone", "copper", "tin", "iron", "gold", "horses", "coal", "oil");
    public static final List<String> SHAPES = List.of("house", "hut", "field", "mine", "smith", "temple", "tower", "wall", "harbor", "factory", "school", "market",
            "pyramid", "steps", "ziggurat", "steep", "dome", "obelisk", "circle", "mill", "station", "palace");

    public MapRules {
        ground = ground == null || ground.isEmpty() ? Set.of("home") : Set.copyOf(ground);
        for (String g : ground) known(GROUNDS, g, "ground");
        if (needs != null) known(DEPOSITS, needs, "deposit");
        WorldGenDef.range(limit, 0, 1000, "limit");
        WorldGenDef.range(spacing, 0.2, 60, "spacing");
        if (group != null && !group.matches("[a-z0-9_]{1,40}")) throw new IllegalArgumentException("A group is in small letters: " + group);
        WorldGenDef.range(size, 0.25, 6, "size");
        shape = shape == null ? "house" : shape;
        known(SHAPES, shape, "shape");
        WorldGenDef.range(workers, 0, 1000, "workers");
        home = HomeStats.of(home);
        legacy = ChoiceDef.legacy(legacy);
    }

    private static void known(List<String> all, String x, String what) {
        if (!all.contains(x)) throw new IllegalArgumentException("Unknown " + what + " " + x + " (expected one of " + all + ")");
    }
}
