package net.notaglitch.solarsim.api.event;

/** Base class for events that mods may cancel to prevent default game behavior. */
public abstract class CancellableEvent extends Event {
    private boolean cancelled;

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
