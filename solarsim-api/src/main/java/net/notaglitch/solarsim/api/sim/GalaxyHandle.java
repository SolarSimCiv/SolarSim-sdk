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

    /** Every mod's fields in a system. */
    default List<ForceField> forceFields(int systemId) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Adds or replaces a field. It is saved with the galaxy and works while the mod is on. At most 64 a mod. */
    default void setForceField(ForceField field) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Whether there was such a field. */
    default boolean removeForceField(int systemId, net.notaglitch.solarsim.api.ModId id) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** The game mode this galaxy was started with, if its mod is on. */
    default Optional<net.notaglitch.solarsim.api.ModId> gameMode() { throw new UnsupportedOperationException("Needs a newer game"); }
}
