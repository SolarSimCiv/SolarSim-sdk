package net.notaglitch.solarsim.api.server;

import java.util.Locale;

/** What the owner of a server can keep a mod from doing, with {@code mods.denied_permissions} in {@code settings.yml}. */
public enum ServerPermission {
    /** kicking and banning players, and letting them back in */
    PLAYERS,
    /** changing the speed of the game, and pausing it */
    TIME,
    /** writing to players, and changing or stopping what they write */
    CHAT,
    /** sending and receiving packets */
    PACKETS,
    /** adding commands */
    COMMANDS,
    /** saving the galaxy when the mod wants to */
    SAVE,
    /** reaching other servers over HTTPS */
    HTTP;

    /** as it is written in the settings */
    public String id() { return name().toLowerCase(Locale.ROOT); }
}
