package net.notaglitch.solarsim.api.event;

import net.notaglitch.solarsim.api.server.PlayerHandle;
import net.notaglitch.solarsim.api.server.ServerHandle;

/**
 * What happens on a server, and in a game that a player hosts for others. Only the host's mods are told.
 */
public final class ServerEvents {
    private ServerEvents() {}

    public static final class ServerStartingEvent extends Event {
        public final ServerHandle server;
        public ServerStartingEvent(ServerHandle server) { this.server = server; }
    }

    public static final class ServerStartedEvent extends Event {
        public final ServerHandle server;
        public ServerStartedEvent(ServerHandle server) { this.server = server; }
    }

    public static final class ServerStoppingEvent extends Event {
        public final ServerHandle server;
        public ServerStoppingEvent(ServerHandle server) { this.server = server; }
    }

    public static final class PlayerPreJoinEvent extends CancellableEvent {
        public final String displayName;
        public final String accountId;
        public final String remoteHint;
        private String kickReason = "Connection rejected by server mod";

        public PlayerPreJoinEvent(String displayName, String accountId, String remoteHint) {
            this.displayName = displayName;
            this.accountId = accountId;
            this.remoteHint = remoteHint;
        }

        public String kickReason() { return kickReason; }
        public void deny(String reason) {
            this.kickReason = (reason == null || reason.isBlank()) ? "Connection denied" : reason;
            cancel();
        }
    }

    public static final class PlayerJoinEvent extends Event {
        public final PlayerHandle player;
        public final ServerHandle server;
        public PlayerJoinEvent(PlayerHandle player, ServerHandle server) {
            this.player = player;
            this.server = server;
        }
    }

    /** The player's game now has the mods it needs, and packets to it arrive. Comes after {@link PlayerJoinEvent}. */
    public static final class PlayerReadyEvent extends Event {
        public final PlayerHandle player;
        public final ServerHandle server;
        public PlayerReadyEvent(PlayerHandle player, ServerHandle server) {
            this.player = player;
            this.server = server;
        }
    }

    public static final class PlayerLeaveEvent extends Event {
        public final PlayerHandle player;
        public final ServerHandle server;
        public final String reason;
        public PlayerLeaveEvent(PlayerHandle player, ServerHandle server, String reason) {
            this.player = player;
            this.server = server;
            this.reason = reason == null ? "" : reason;
        }
    }

    public static final class ChatMessageEvent extends CancellableEvent {
        public final PlayerHandle sender;
        public final String channel;
        private String message;

        public ChatMessageEvent(PlayerHandle sender, String channel, String message) {
            this.sender = sender;
            this.channel = channel == null ? "global" : channel;
            this.message = message == null ? "" : message;
        }

        public String message() { return message; }
        public void setMessage(String message) { this.message = message == null ? "" : message; }
    }

    /** A private message, on dedicated servers where players have accounts. */
    public static final class PrivateMessageEvent extends CancellableEvent {
        public final PlayerHandle sender;
        public final String targetName;
        private String message;

        public PrivateMessageEvent(PlayerHandle sender, String targetName, String message) {
            this.sender = sender;
            this.targetName = targetName;
            this.message = message == null ? "" : message;
        }

        public String message() { return message; }
        public void setMessage(String message) { this.message = message == null ? "" : message; }
    }

    /** A player typed a command, one of the game's or a mod's. Cancel it with a reason, which the player is told. */
    public static final class CommandExecuteEvent extends CancellableEvent {
        public final PlayerHandle sender;
        public final String commandName;
        public final String rawInput;
        public CommandExecuteEvent(PlayerHandle sender, String commandName, String rawInput) {
            this.sender = sender;
            this.commandName = commandName;
            this.rawInput = rawInput;
        }
    }
}
