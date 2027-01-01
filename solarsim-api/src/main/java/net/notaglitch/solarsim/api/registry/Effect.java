package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.ModifierKey;

import java.util.Map;
import java.util.Set;

/**
 * Something a quest or an event does. By type:
 * <ul>
 * <li>{@code resource}: adds {@code amount} of {@code target}, or takes it if negative, down to nothing
 * <li>{@code tech}: gives the technology {@code target}
 * <li>{@code modifier}: multiplies {@code key}, a {@link ModifierKey}, by {@code amount} from now on, on top of what the same quest or event did before
 * <li>{@code warships}, {@code reputation}: adds {@code amount}
 * <li>{@code attitude}: adds {@code amount} to what {@code target}, a {@link CivilizationDef}, thinks of the player, or everyone who has met them without one
 * <li>{@code war}, {@code peace}: with {@code target}. War is theirs to start
 * <li>{@code civilization}: {@code target} appears, once in a galaxy
 * <li>{@code pirates}: {@code amount} raiders set out, 1 to 5, if the galaxy has a pirate base
 * <li>{@code quest}: starts {@code target}
 * <li>{@code event}: offers the event {@code target}, unless another is waiting
 * <li>{@code reveal}: uncovers the map {@code amount} jumps around the homeworld
 * <li>{@code message}: says {@code text}
 * <li>before space travel only: {@code people} changes their number by the share {@code amount} (-0.1 is a tenth fewer),
 *     {@code stability} and {@code health} add points, {@code plague} brings one of the strength {@code amount}, 0.1 to 1,
 *     {@code revolution} makes the government change, {@code country_war} sets the least friendly neighbor on the player,
 *     {@code country_attitude} adds to what every country thinks, and {@code choose} makes the {@link ChoiceDef} {@code target}
 * <li>with the tribes of {@link GameModeDef.Home#tribes}: {@code meet_tribe} makes contact with the nearest one the player hasn't met,
 *     {@code tribe_attitude} adds {@code amount} to what the tribe an event is about thinks of the player, or every tribe they have met,
 *     and {@code share_ages} takes that tribe along through the ages from now on
 * <li>{@code tech_hint}: someone shows the player a technology, which then costs the share {@code amount} less, 0.05 to 0.9. It is
 *     {@code target}, or without one, or if the player has that already, one they could research now
 * <li>with a {@link GameModeDef.Family}: {@code heir}, a child is born to the one who leads now. {@code suitor}, someone from the tribe
 *     an event is about would like to be their partner, or without one someone from any tribe or country on good terms. {@code wedding},
 *     the latest suitor becomes their partner. {@code change_heir}, another of the children is to follow them. {@code succession},
 *     they step down and the heir leads from now on
 * </ul>
 * Any of them may also say {@code text}.
 */
public record Effect(String type, ModId target, double amount, String key, String text) {
    /** by type: whether it needs a target (1), may have one (0) or takes none (-1) */
    private static final Map<String, Integer> TYPES = Map.ofEntries(Map.entry("resource", 1), Map.entry("tech", 1), Map.entry("modifier", -1), Map.entry("warships", -1),
            Map.entry("reputation", -1), Map.entry("attitude", 0), Map.entry("war", 1), Map.entry("peace", 1), Map.entry("civilization", 1),
            Map.entry("pirates", -1), Map.entry("quest", 1), Map.entry("event", 1), Map.entry("reveal", -1), Map.entry("message", -1),
            Map.entry("people", -1), Map.entry("stability", -1), Map.entry("health", -1), Map.entry("plague", -1), Map.entry("revolution", -1),
            Map.entry("country_war", -1), Map.entry("country_attitude", -1), Map.entry("choose", 1),
            Map.entry("meet_tribe", -1), Map.entry("tribe_attitude", -1), Map.entry("share_ages", -1), Map.entry("tech_hint", 0),
            Map.entry("heir", -1), Map.entry("suitor", -1), Map.entry("wedding", -1), Map.entry("change_heir", -1), Map.entry("succession", -1));

    public static Set<String> types() { return TYPES.keySet(); }

    public Effect {
        Integer needs = type == null ? null : TYPES.get(type);
        if (needs == null) throw new IllegalArgumentException("Unknown effect " + type + " (expected one of " + TYPES.keySet() + ")");
        if (needs == 1 && target == null) throw new IllegalArgumentException(type + " needs a target");
        if (needs == -1 && target != null) throw new IllegalArgumentException(type + " takes no target");
        WorldGenDef.range(amount, -1e9, 1e9, "amount");
        text = text == null ? "" : text.trim();
        if (text.length() > 400) throw new IllegalArgumentException("Texts are at most 400 characters");
        if (type.equals("message") && text.isEmpty()) throw new IllegalArgumentException("message needs a text");
        if (type.equals("modifier")) {
            ModifierKey.valueOf(key == null ? "" : key);
            WorldGenDef.range(amount, 0.01, 100, "amount");
        } else if (key != null) throw new IllegalArgumentException("Only modifier has a key");
        if (type.equals("pirates")) WorldGenDef.range(amount, 1, 5, "amount");
        if (type.equals("people")) WorldGenDef.range(amount, -0.9, 1, "amount");
        if (type.equals("plague")) WorldGenDef.range(amount, 0.1, 1, "amount");
        if (type.equals("tech_hint")) WorldGenDef.range(amount, 0.05, 0.9, "amount");
        if (type.equals("tribe_attitude")) WorldGenDef.range(amount, -100, 100, "amount");
        if (type.equals("reveal")) WorldGenDef.range(amount, 1, 50, "amount");
    }
}
