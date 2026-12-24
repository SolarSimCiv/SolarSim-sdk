package net.notaglitch.solarsim.api;

import net.notaglitch.solarsim.api.client.ClientHandle;
import net.notaglitch.solarsim.api.client.ModAssets;
import net.notaglitch.solarsim.api.event.EventBus;
import net.notaglitch.solarsim.api.net.ModNetwork;
import net.notaglitch.solarsim.api.registry.ContentRegistries;
import net.notaglitch.solarsim.api.scheduler.ModScheduler;
import net.notaglitch.solarsim.api.server.CommandRegistry;
import net.notaglitch.solarsim.api.server.ServerHandle;
import net.notaglitch.solarsim.api.storage.ModStorage;

import java.util.Optional;

/**
 * Sandbox-safe capability context provided to a mod in {@link SolarSimMod#onLoad(ModContext)}.
 * All interactions with storage, networking, scheduling, UI, audio, and game state go through here.
 */
public interface ModContext {
    String API_VERSION = "0.1.0";
    String MIN_GAME_VERSION = "0.8.8c8.6";
    int MIN_PROTOCOL_VERSION = 78;

    ModManifest manifest();

    ModPlatform platform();

    ModSide side();

    ModLogger logger();

    EventBus events();

    CommandRegistry commands();

    ContentRegistries registries();

    ModStorage storage();

    ModNetwork network();

    ModScheduler scheduler();

    ModAssets assets();

    /** Present when running on a Dedicated Server or as a hosting peer. */
    Optional<ServerHandle> server();

    /** Present when running on a Desktop or Android client. */
    Optional<ClientHandle> client();

    /** The running simulation: the galaxy, its empire and the game's replaceable systems. Empty on hosts older than SDK 0.1.2 for snapshot 4. */
    default Optional<net.notaglitch.solarsim.api.sim.SimulationHandle> simulation() { return Optional.empty(); }
}
