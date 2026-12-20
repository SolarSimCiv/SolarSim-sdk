package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

import java.io.InputStream;
import java.util.Optional;

public interface ModAssets {
    Optional<InputStream> open(String relativePath);
    Optional<String> readText(String relativePath);
    Optional<byte[]> readBytes(String relativePath);
    ModId assetId(String relativePath);
}
