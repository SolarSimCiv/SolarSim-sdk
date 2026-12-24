package net.notaglitch.solarsim.api.net;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.server.PlayerHandle;

/**
 * Packets between the copies of a mod in a multiplayer game. A channel's namespace is the mod's own id.
 *
 * <p>In single player and for a player who hosts, both ends are in the same game: a packet to the server arrives at this
 * mod's own handler on the next tick, and so does one to the player who hosts. A mod needs no separate code for that.
 *
 * <p>Packets are dropped when they go to a player whose game doesn't have the mods yet (see
 * {@link net.notaglitch.solarsim.api.event.ServerEvents.PlayerReadyEvent}), when a player sends more of them than the
 * server allows, or when a player's connection can't keep up.
 */
public interface ModNetwork {
    int MAX_PACKET_BYTES = 262_144; // 256 KB per custom mod packet

    void registerChannel(ModId channel, ModPacketHandler handler);
    /** From a player's game to the host. */
    void sendToServer(ModId channel, byte[] payload);
    /** From the host to one player. Does nothing in a game that was joined. */
    void sendToPlayer(PlayerHandle player, ModId channel, byte[] payload);
    /** From the host to every player, itself included if it plays. Does nothing in a game that was joined. */
    void broadcastToAll(ModId channel, byte[] payload);
}
