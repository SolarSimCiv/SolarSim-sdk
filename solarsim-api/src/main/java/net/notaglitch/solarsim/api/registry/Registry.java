package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface Registry<T> {
    void register(ModId id, T entry);
    Optional<T> get(ModId id);
    boolean contains(ModId id);
    Set<ModId> ids();
    Collection<T> all();
}
