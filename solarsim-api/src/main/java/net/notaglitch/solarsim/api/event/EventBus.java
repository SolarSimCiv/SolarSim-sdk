package net.notaglitch.solarsim.api.event;

import java.util.function.Consumer;

/**
 * Sandbox-safe event bus allowing mods to subscribe and unsubscribe typed event listeners
 * without requiring runtime reflection.
 */
public interface EventBus {
    <T extends Event> AutoCloseable subscribe(Class<T> eventType, Consumer<T> listener);

    <T extends Event> AutoCloseable subscribe(Class<T> eventType, EventPriority priority, Consumer<T> listener);

    <T extends Event> AutoCloseable subscribe(Class<T> eventType, EventPriority priority, boolean ignoreCancelled, Consumer<T> listener);

    void unsubscribeAll();
}
