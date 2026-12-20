package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;
import java.util.Map;

/** Definition of a random narrative/gameplay event with branching choices. */
public record RandomEventDef(
        ModId id,
        String title,
        String body,
        double weight,
        int minDay,
        List<EventChoiceDef> choices
) {
    public record EventChoiceDef(
            String id,
            String label,
            String outcomeText,
            Map<ModId, Double> resourceDeltas,
            ModId unlockTech
    ) {
        public EventChoiceDef {
            resourceDeltas = resourceDeltas == null ? Map.of() : Map.copyOf(resourceDeltas);
        }
    }

    public RandomEventDef {
        if (id == null) throw new IllegalArgumentException("RandomEvent id cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Event title is required");
        body = body == null ? "" : body;
        weight = Math.max(0.0, weight);
        choices = choices == null ? List.of() : List.copyOf(choices);
    }
}
