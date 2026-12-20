package net.notaglitch.solarsim.api.storage;

import java.util.Optional;
import java.util.Set;

/**
 * Scoped persistence handle preventing any direct filesystem access.
 * Keys must contain only {@code [a-zA-Z0-9_.-]}. Each mod has an isolated quota (default 16 MB).
 */
public interface ModStorage {
    Optional<String> getWorldString(String key);
    void putWorldString(String key, String value);
    void removeWorldKey(String key);
    Set<String> worldKeys();

    Optional<byte[]> getWorldBytes(String key);
    void putWorldBytes(String key, byte[] data);

    Optional<String> getConfigString(String key);
    void putConfigString(String key, String value);
    void removeConfigKey(String key);
    Set<String> configKeys();
}
