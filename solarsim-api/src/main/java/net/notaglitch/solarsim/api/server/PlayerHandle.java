package net.notaglitch.solarsim.api.server;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.EmpireHandle;

import java.util.Optional;

/** Represents a player connected to a multiplayer server or hosted co-op room. */
public interface PlayerHandle {
    int seatId();
    String accountId();
    String displayName();
    boolean isOperator();
    Optional<EmpireHandle> empire();

    void sendMessage(String message);
    void sendToast(String message);
    void sendPacket(ModId channel, byte[] payload);
    void kick(String reason);
}
