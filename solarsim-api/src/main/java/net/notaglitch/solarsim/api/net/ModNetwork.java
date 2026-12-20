package net.notaglitch.solarsim.api.net;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.server.PlayerHandle;

/** Size-capped custom multiplayer packet channels routed safely over SolarSim's {@code Net} protocol. */
public interface ModNetwork {
    int MAX_PACKET_BYTES = 262_144; // 256 KB per custom mod packet

    void registerChannel(ModId channel, ModPacketHandler handler);
    void sendToServer(ModId channel, byte[] payload);
    void sendToPlayer(PlayerHandle player, ModId channel, byte[] payload);
    void broadcastToAll(ModId channel, byte[] payload);
}
