package net.notaglitch.solarsim.api.registry;

import java.util.List;
import java.util.Set;

/**
 * What is inside a building when its front opens in a city, from {@code "interior"} in the {@code "map"} of
 * {@code data/buildings/*.json}. Either the name of one of {@link #ROOMS}, or an object with a room of the mod's own. The game
 * furnishes its rooms for the age and the kind of world, and lets people live and work there by the time of day.
 *
 * <p>An own room is drawn with the shapes of {@link PersonDef.Shape}, in the same units: the floor is at {@code y = 0}, up is
 * negative, a grown person is about 20 tall, and the room reaches from -40 to 40 in x and up to -34 in y. It is the first room of the
 * building. Colors are {@code #RRGGBB}, or one of {@link #COLORS}.
 *
 * @param rooms  which of the game's rooms it has, of {@link #ROOMS}, or null for those of the building's {@code shape}
 * @param wall   the color of the own room's wall (0xAARRGGBB), or 0 for that of the age
 * @param floor  the color of its floor, or 0
 * @param shapes what stands in the own room, from back to front; the people stand before it
 * @param front  what stands before the people, such as a counter
 * @param people where people can be in the own room
 */
public record InteriorDef(String rooms, int wall, int floor, List<PersonDef.Shape> shapes, List<PersonDef.Shape> front, List<Place> people) {
    /** the first twelve make it a building of that kind in the streets of a city, the others keep the look of its {@code shape} */
    public static final List<String> ROOMS = List.of("home", "workshop", "market", "school", "clinic", "temple", "hall", "farm", "harbor", "factory",
            "laboratory", "storehouse", "mine", "mill", "barracks", "palace", "tomb", "shrine", "theater", "gardens", "cave", "library", "observatory",
            "station", "power", "lighthouse", "launch", "hut", "monument");
    public static final Set<String> COLORS = Set.of("leather", "metal", "metal2", "accent", "ink", "white", "glow");
    public static final List<String> ROLES = List.of("worker", "visitor", "pupil");
    public static final int MAX_SHAPES = 128, MAX_POINTS = 2048, MAX_PEOPLE = 6;

    public InteriorDef {
        if (rooms != null && !ROOMS.contains(rooms)) throw new IllegalArgumentException("Unknown interior " + rooms + " (expected one of " + ROOMS + ")");
        shapes = shapes == null ? List.of() : List.copyOf(shapes);
        front = front == null ? List.of() : List.copyOf(front);
        people = people == null ? List.of() : List.copyOf(people);
        if (rooms == null && shapes.isEmpty()) throw new IllegalArgumentException("An interior needs rooms or shapes");
        if (shapes.isEmpty() && (!front.isEmpty() || !people.isEmpty() || wall != 0 || floor != 0))
            throw new IllegalArgumentException("Only an interior with shapes of its own can have a wall, a floor, a front or people");
        if (shapes.size() + front.size() > MAX_SHAPES) throw new IllegalArgumentException("An interior allows at most " + MAX_SHAPES + " shapes");
        if (people.size() > MAX_PEOPLE) throw new IllegalArgumentException("An interior allows at most " + MAX_PEOPLE + " people");
        int points = 0;
        for (List<PersonDef.Shape> all : List.of(shapes, front)) for (PersonDef.Shape s : all) {
            points += s.pointCount();
            if (!s.color().startsWith("#") && !COLORS.contains(s.color()))
                throw new IllegalArgumentException("The color " + s.color() + " belongs to a body (an interior has #RRGGBB or one of " + COLORS + ")");
        }
        if (points > MAX_POINTS) throw new IllegalArgumentException("An interior allows at most " + MAX_POINTS + " points");
    }

    /** One of the game's own interiors, of {@link #ROOMS}. */
    public static InteriorDef of(String rooms) { return new InteriorDef(rooms, 0, 0, null, null, null); }

    /** whether it has a room of its own, besides those of the game */
    public boolean own() { return !shapes.isEmpty(); }

    /**
     * Where someone can be.
     *
     * @param x    from the middle of the room
     * @param left which way they look
     * @param as   of {@link #ROLES}: who works here comes for the day, visitors come and go, pupils are children
     * @param item what they hold, of {@link PersonDef#ITEMS}
     */
    public record Place(double x, boolean left, String as, String item) {
        public Place {
            WorldGenDef.range(x, -36, 36, "x");
            as = as == null ? "visitor" : as;
            if (!ROLES.contains(as)) throw new IllegalArgumentException("Unknown role " + as + " (expected one of " + ROLES + ")");
            item = item == null ? "none" : item;
            if (!PersonDef.ITEMS.contains(item)) throw new IllegalArgumentException("Unknown item " + item + " (expected one of " + PersonDef.ITEMS + ")");
        }
    }
}
