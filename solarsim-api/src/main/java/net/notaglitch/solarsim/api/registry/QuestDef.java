package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A story told in steps, from {@code data/quests/*.json}. Several make up a scenario. The player follows it in the Empire panel.
 *
 * @param stages it begins with the first
 */
public record QuestDef(ModId id, String title, Start start, List<Stage> stages) {
    /** as a stage's {@code next} or {@code onLate}: the quest ends well, or badly */
    public static final String DONE = "done", FAILED = "failed";

    public QuestDef {
        if (id == null) throw new IllegalArgumentException("A quest needs an id");
        title = title == null || title.isBlank() ? id.path() : title.trim();
        if (title.length() > 60) throw new IllegalArgumentException("Quest titles are at most 60 characters: " + id);
        start = start == null ? new Start(0, 1, null, null, 0) : start;
        stages = stages == null ? List.of() : List.copyOf(stages);
        if (stages.isEmpty() || stages.size() > 64) throw new IllegalArgumentException("A quest has 1 to 64 stages: " + id);
        Set<String> ids = new HashSet<>();
        for (Stage s : stages) if (!ids.add(s.id())) throw new IllegalArgumentException("Two stages are called " + s.id() + ": " + id);
        ids.add(DONE);
        ids.add(FAILED);
        for (Stage s : stages) {
            if (s.next() != null) known(ids, s.next(), id);
            known(ids, s.onLate(), id);
            for (Choice c : s.choices()) if (c.next() != null) known(ids, c.next(), id);
        }
    }

    private static void known(Set<String> ids, String next, ModId quest) {
        if (!ids.contains(next)) throw new IllegalArgumentException("There is no stage " + next + ": " + quest);
    }

    /** the stage with this id, or null */
    public Stage stage(String id) {
        for (Stage s : stages) if (s.id().equals(id)) return s;
        return null;
    }

    /** where a stage leads when it doesn't say: the one after it, or the end */
    public String after(Stage s) {
        int i = stages.indexOf(s) + 1;
        return i < stages.size() ? stages.get(i).id() : DONE;
    }

    /**
     * When it begins by itself.
     *
     * @param day         not before this day; -1 for never by itself
     * @param chance      each day once everything else is right, 0 to 1
     * @param conditions  all of these hold
     * @param after       all of these quests have ended well
     * @param repeatEvery days after it ends until it can begin again, or 0 for once in a galaxy
     */
    public record Start(int day, double chance, List<GameModeDef.Condition> conditions, List<ModId> after, int repeatEvery) {
        public Start {
            WorldGenDef.range(day, -1, 1e6, "day");
            WorldGenDef.range(chance, 0, 1, "chance");
            conditions = conditions == null ? List.of() : List.copyOf(conditions);
            after = after == null ? List.of() : List.copyOf(after);
            if (conditions.size() > 16 || after.size() > 16) throw new IllegalArgumentException("At most 16 conditions");
            WorldGenDef.range(repeatEvery, 0, 1e6, "repeatEvery");
        }
    }

    /**
     * A stage is over when all its goals are met, or when the player picks one of its choices. One with neither is over at once,
     * or once its days have passed.
     *
     * @param days    how long there is, or 0 for as long as it takes
     * @param begin   what happens as it starts
     * @param effects what happens when it is over
     * @param next    the stage after it, {@link #DONE} or {@link #FAILED}; null for the next in the list
     * @param late    what happens when the time runs out before that
     * @param onLate  where that leads; {@link #FAILED} unless it says otherwise
     */
    public record Stage(String id, String text, List<GameModeDef.Condition> goals, List<Choice> choices, int days,
                        List<Effect> begin, List<Effect> effects, String next, List<Effect> late, String onLate) {
        public Stage {
            if (id == null || !id.matches("[a-z0-9_]{1,40}") || id.equals(DONE) || id.equals(FAILED)) throw new IllegalArgumentException("Bad stage id " + id);
            text = text == null ? "" : text.trim();
            if (text.length() > 1000) throw new IllegalArgumentException("Stage texts are at most 1000 characters");
            goals = goals == null ? List.of() : List.copyOf(goals);
            choices = choices == null ? List.of() : List.copyOf(choices);
            if (!goals.isEmpty() && !choices.isEmpty()) throw new IllegalArgumentException("A stage has goals or choices, not both: " + id);
            if (goals.size() > 16 || choices.size() > 6) throw new IllegalArgumentException("At most 16 goals or 6 choices: " + id);
            WorldGenDef.range(days, 0, 1e6, "days");
            begin = QuestDef.effects(begin);
            effects = QuestDef.effects(effects);
            late = QuestDef.effects(late);
            onLate = onLate == null ? FAILED : onLate;
        }
    }

    /** @param next as for a stage */
    public record Choice(String label, List<Effect> effects, String next) {
        public Choice {
            if (label == null || label.isBlank() || label.length() > 60) throw new IllegalArgumentException("Choices are 1 to 60 characters");
            effects = QuestDef.effects(effects);
        }
    }

    static List<Effect> effects(List<Effect> in) {
        List<Effect> out = in == null ? List.of() : List.copyOf(in);
        if (out.size() > 32) throw new IllegalArgumentException("At most 32 effects");
        return out;
    }
}
