package net.notaglitch.solarsim.api.net;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.server.PlayerHandle;

import java.util.Optional;

@FunctionalInterface
public interface ModPacketHandler {
    /** Called on the game thread when a custom mod packet arrives. {@code sender} is empty if sent by server to client. */
    void onPacket(ModId channel, Optional<PlayerHandle> sender, byte[] payload);
}
