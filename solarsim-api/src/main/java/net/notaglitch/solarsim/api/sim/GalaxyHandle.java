package net.notaglitch.solarsim.api.sim;

import java.util.List;
import java.util.Optional;

public interface GalaxyHandle {
    String name();
    long seed();
    int systemCount();
    List<StarSystemHandle> systems();
    Optional<StarSystemHandle> system(int id);
    Optional<StarSystemHandle> findSystemByName(String name);

    /** Returns or sets persistent galaxy-level mod metadata under the calling mod's namespace. */
    Optional<String> metadata(String key);
    void setMetadata(String key, String value);

    /** The other civilizations, those not met yet included. */
    default List<RivalHandle> rivals() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** The peoples without space travel, those not met yet included. */
    default List<NativeHandle> natives() { throw new UnsupportedOperationException("Needs a newer game"); }

    /** Every mod's fields in a system. */
    default List<ForceField> forceFields(int systemId) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Adds or replaces a field. It is saved with the galaxy and works while the mod is on. At most 64 a mod. */
    default void setForceField(ForceField field) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Whether there was such a field. */
    default boolean removeForceField(int systemId, net.notaglitch.solarsim.api.ModId id) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** The game mode this galaxy was started with, if its mod is on. */
    default Optional<net.notaglitch.solarsim.api.ModId> gameMode() { throw new UnsupportedOperationException("Needs a newer game"); }

    /** The {@code WorldGenDef} this galaxy was made with, whether or not its mod is on. */
    default Optional<net.notaglitch.solarsim.api.ModId> worldGen() { throw new UnsupportedOperationException("Needs a newer game"); }

    /**
     * Brings a {@code CivilizationDef} into the galaxy now. Empty if it is there already, or there is no room for it.
     */
    default Optional<RivalHandle> spawnCivilization(net.notaglitch.solarsim.api.ModId civilization) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** The stage each quest is in, or {@code done} or {@code failed}, by quest. Quests that haven't begun are left out. */
    default java.util.Map<net.notaglitch.solarsim.api.ModId, String> quests() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Begins a quest now, whatever it waits for. Returns whether it did: not if it is under way. */
    default boolean startQuest(net.notaglitch.solarsim.api.ModId quest) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Moves a quest under way to another of its stages, or to {@code done} or {@code failed}. Returns whether it did. */
    default boolean setQuestStage(net.notaglitch.solarsim.api.ModId quest, String stage) { throw new UnsupportedOperationException("Needs a newer game"); }
}
