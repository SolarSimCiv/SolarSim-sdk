package net.notaglitch.solarsim.api.server;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.EmpireHandle;

import java.util.Optional;

/** Represents a player connected to a multiplayer server or hosted co-op room. */
public interface PlayerHandle {
    /** The player's number in this game. 0 is the player who hosts. */
    int seatId();
    /** The account they signed in with, "offline:" and their name if the server keeps its own, or empty without one. */
    String accountId();
    String displayName();
    boolean isOperator();
    /** The empire they play: the shared one in co-op, their own in Versus, where up to 0.8.8c8.7-snapshot6 it can only be read. */
    Optional<EmpireHandle> empire();

    void sendMessage(String message);
    void sendToast(String message);
    void sendPacket(ModId channel, byte[] payload);
    void kick(String reason);

    /** Whether their game has the mods of this one, so that packets to it arrive. */
    default boolean isReady() { return true; }

    /** Whether they are still in the game. */
    default boolean isConnected() { return true; }
}
