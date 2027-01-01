package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;
import java.util.Map;

/**
 * Definition of a random narrative/gameplay event with branching choices.
 *
 * @param title  this, the body and the choices may say {@code {tribe}} for the name of the tribe it is about, and with a
 *               {@link GameModeDef.Family} {@code {commander}}, {@code {partner}} and {@code {heir}}
 * @param spawn  when it can come up; null for the usual, on exploring a system
 */
public record RandomEventDef(
        ModId id,
        String title,
        String body,
        double weight,
        int minDay,
        List<EventChoiceDef> choices,
        Spawn spawn
) {
    public RandomEventDef(ModId id, String title, String body, double weight, int minDay, List<EventChoiceDef> choices) {
        this(id, title, body, weight, minDay, choices, null);
    }

    /**
     * @param on         {@code explore}, when a system is first visited, {@code day}, every day, or {@code heir}, when a new head of the
     *                   family has taken over ({@link GameModeDef.Family})
     * @param chance     each time, 0 to 1. Among events on exploring, {@code weight} still decides which one
     * @param maxDay     not after this day, or 0 for no end
     * @param conditions all of these hold
     * @param repeatEvery days until it can come up again, or 0 for once in a galaxy
     */
    public record Spawn(String on, double chance, int maxDay, List<GameModeDef.Condition> conditions, int repeatEvery) {
        public Spawn {
            on = on == null ? "explore" : on;
            if (!on.equals("explore") && !on.equals("day") && !on.equals("heir")) throw new IllegalArgumentException("An event comes up on explore, day or heir, not " + on);
            WorldGenDef.range(chance, 0, 1, "chance");
            WorldGenDef.range(maxDay, 0, 1e6, "maxDay");
            conditions = conditions == null ? List.of() : List.copyOf(conditions);
            if (conditions.size() > 16) throw new IllegalArgumentException("At most 16 conditions");
            WorldGenDef.range(repeatEvery, 0, 1e6, "repeatEvery");
        }
    }

    /**
     * @param requires a technology the player has to know before they can choose this, or null. At least one choice of an event needs none
     */
    public record EventChoiceDef(
            String id,
            String label,
            String outcomeText,
            Map<ModId, Double> resourceDeltas,
            ModId unlockTech,
            List<Effect> effects,
            ModId requires
    ) {
        public EventChoiceDef(String id, String label, String outcomeText, Map<ModId, Double> resourceDeltas, ModId unlockTech, List<Effect> effects) {
            this(id, label, outcomeText, resourceDeltas, unlockTech, effects, null);
        }

        public EventChoiceDef(String id, String label, String outcomeText, Map<ModId, Double> resourceDeltas, ModId unlockTech) {
            this(id, label, outcomeText, resourceDeltas, unlockTech, null, null);
        }

        public EventChoiceDef {
            resourceDeltas = resourceDeltas == null ? Map.of() : Map.copyOf(resourceDeltas);
            effects = QuestDef.effects(effects);
        }
    }

    public RandomEventDef {
        if (id == null) throw new IllegalArgumentException("RandomEvent id cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Event title is required");
        body = body == null ? "" : body;
        weight = Math.max(0.0, weight);
        choices = choices == null ? List.of() : List.copyOf(choices);
        if (!choices.isEmpty() && choices.stream().allMatch(c -> c.requires() != null)) throw new IllegalArgumentException("At least one choice has to be open to everyone: " + id);
    }
}
