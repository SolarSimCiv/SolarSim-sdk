package net.notaglitch.solarsim.api.server;

import net.notaglitch.solarsim.api.sim.GalaxyHandle;

import java.util.List;
import java.util.Optional;

/** Server-side handle exposed to mods on Dedicated Servers and hosting peers. */
public interface ServerHandle {
    String serverName();
    String gameMode();
    int maxPlayers();
    List<PlayerHandle> players();
    Optional<PlayerHandle> findPlayer(String nameOrAccountId);

    void broadcast(String message);
    void kick(PlayerHandle player, String reason);
    void ban(String accountIdOrName, String reason);
    boolean isOperator(PlayerHandle player);

    int speedIndex();
    void setSpeedIndex(int index);
    boolean isPaused();
    void setPaused(boolean paused);

    Optional<GalaxyHandle> galaxy();
    void triggerSave();

    /** Present ONLY on Dedicated Servers when {@code mods.allowed_http_hosts} is non-empty in {@code settings.yml}. */
    Optional<ModHttpClient> http();
}
