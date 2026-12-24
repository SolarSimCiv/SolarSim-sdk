package net.notaglitch.solarsim.api.server;

import net.notaglitch.solarsim.api.sim.GalaxyHandle;

import java.util.List;
import java.util.Optional;

/**
 * The game as its host sees it: on a dedicated server, and on the device of a player who hosts a game for others, for as
 * long as they do. Players who joined someone else's game don't have one. Use it on the game thread, not from
 * {@link net.notaglitch.solarsim.api.scheduler.ModScheduler#runAsync}.
 *
 * <p>A server's owner can take permissions away from a mod, see {@link ServerPermission}. What a mod isn't allowed to do
 * then does nothing.
 */
public interface ServerHandle {
    String serverName();
    String gameMode();
    int maxPlayers();
    List<PlayerHandle> players();
    Optional<PlayerHandle> findPlayer(String nameOrAccountId);

    void broadcast(String message);
    /** Disconnects a player, who is told why. The player who hosts can't be kicked. */
    void kick(PlayerHandle player, String reason);
    /**
     * Keeps a player out until {@link #unban}, also after the server restarts, and disconnects them if they are here.
     * Players who are signed in are banned by their account. Others can only be recognised by their name or their device.
     */
    void ban(String accountIdOrName, String reason);
    boolean isOperator(PlayerHandle player);

    int speedIndex();
    void setSpeedIndex(int index);
    boolean isPaused();
    void setPaused(boolean paused);

    Optional<GalaxyHandle> galaxy();
    /** Saves the galaxy at the end of this tick. */
    void triggerSave();

    /** Present ONLY on Dedicated Servers when {@code mods.allowed_http_hosts} is non-empty in {@code settings.yml}. */
    Optional<ModHttpClient> http();

    /** Lets a banned player back in. False if there is no such ban. */
    default boolean unban(String accountIdOrName) { return false; }

    /** The names of everyone who is banned. */
    default List<String> bans() { return List.of(); }

    /** Whether this is a dedicated server, rather than a player hosting. */
    default boolean isDedicated() { return true; }

    /** Whether the server's owner lets the calling mod do this. */
    default boolean allows(ServerPermission permission) { return true; }
}
