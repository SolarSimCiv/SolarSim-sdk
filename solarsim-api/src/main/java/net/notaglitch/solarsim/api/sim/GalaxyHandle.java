package net.notaglitch.solarsim.api.sim;

import java.util.List;
import java.util.Optional;

public interface GalaxyHandle {
    String name();
    long seed();
    int systemCount();
    List<StarSystemHandle> systems();
    Optional<StarSystemHandle> system(int id);
    Optional<StarSystemHandle> findSystemByName(String name);

    /** Returns or sets persistent galaxy-level mod metadata under the calling mod's namespace. */
    Optional<String> metadata(String key);
    void setMetadata(String key, String value);
}
