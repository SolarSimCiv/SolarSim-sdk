package net.notaglitch.solarsim.api.event;

/** Base class for events that mods may cancel to prevent default game behavior. */
public abstract class CancellableEvent extends Event {
    private boolean cancelled;
    private String cancelReason = "";

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }

    /** Cancels, and says why. The player is shown the reason when it was their own action. */
    public void cancel(String reason) {
        this.cancelled = true;
        this.cancelReason = reason == null ? "" : reason;
    }

    public String cancelReason() {
        return cancelReason;
    }
}
