package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;
import java.util.Set;

/**
 * Declarative, TeaVM-C / console-safe rule definition loaded from {@code data/rules/*.json}.
 * Runs identically across Android, Desktop, Dedicated Server, iOS/iPadOS, tvOS, Xbox, PS Vita, and Wii.
 */
public record RuleDef(
        ModId id,
        String name,
        String trigger,
        Condition condition,
        List<Action> actions
) {
    public static final Set<String> VALID_TRIGGERS = Set.of(
            "day_elapsed",
            "colony_founded",
            "tech_researched",
            "craft_launched",
            "galaxy_loaded"
    );

    public static final Set<String> VALID_ACTIONS = Set.of(
            "add_resource",
            "add_modifier",
            "unlock_tech",
            "toast",
            "broadcast"
    );

    public RuleDef {
        if (id == null) throw new IllegalArgumentException("RuleDef id cannot be null");
        if (name == null || name.isBlank()) name = id.path();
        if (trigger == null || trigger.isBlank()) {
            throw new IllegalArgumentException("RuleDef trigger cannot be blank for " + id);
        }
        trigger = trigger.trim().toLowerCase();
        if (!VALID_TRIGGERS.contains(trigger)) {
            throw new IllegalArgumentException("Unknown RuleDef trigger '" + trigger + "' for " + id
                    + " (expected one of " + VALID_TRIGGERS + ")");
        }
        condition = condition == null ? new Condition(0, 0, null, null, null) : condition;
        actions = actions == null ? List.of() : List.copyOf(actions);
        for (Action a : actions) {
            if (a == null || !VALID_ACTIONS.contains(a.type())) {
                throw new IllegalArgumentException("Invalid RuleDef action in " + id + ": " + a);
            }
        }
    }

    public record Condition(
            int everyDays,
            int minDay,
            ModId techId,
            ModId craftId,
            String speciesId
    ) {
        public Condition {
            if (everyDays < 0) everyDays = 0;
            if (minDay < 0) minDay = 0;
            if (speciesId != null && speciesId.isBlank()) speciesId = null;
        }
    }

    public record Action(
            String type,
            ModId targetId,
            double amount,
            String modifierKey,
            String message
    ) {
        public Action {
            if (type == null || type.isBlank()) {
                throw new IllegalArgumentException("RuleDef action type cannot be blank");
            }
            type = type.trim().toLowerCase();
            if (modifierKey != null && modifierKey.isBlank()) modifierKey = null;
            if (message != null && message.isBlank()) message = null;
        }
    }
}
