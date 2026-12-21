package net.notaglitch.solarsim.api.contract;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.registry.Registry;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Host-side registration facade for one mod and one registry. Ordinary registration never
 * overrides another entry (including the mod's own duplicate). Explicit patch/replace is a
 * separate future host operation, not an exception to this contract.
 */
public final class OwnedRegistry<T> implements Registry<T> {
    private final String owner;
    private final Registry<T> delegate;

    public OwnedRegistry(String owner, Registry<T> delegate) {
        if (!ModId.isValidNamespace(owner) || "solarsim".equals(owner))
            throw new IllegalArgumentException("Invalid or reserved mod namespace: " + owner);
        this.owner = owner;
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override public void register(ModId id, T entry) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(entry);
        if (!owner.equals(id.namespace())) throw new IllegalArgumentException("Registry ID must belong to " + owner + ": " + id);
        // Host registration is serialized; all facades over a given registry share this lock.
        synchronized (delegate) {
            if (delegate.contains(id)) throw new IllegalArgumentException("Duplicate registry ID: " + id);
            delegate.register(id, entry);
        }
    }
    @Override public Optional<T> get(ModId id) { return delegate.get(id); }
    @Override public boolean contains(ModId id) { return delegate.contains(id); }
    @Override public Set<ModId> ids() { return Set.copyOf(delegate.ids()); }
    @Override public Collection<T> all() { return List.copyOf(delegate.all()); }
}
