package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

public interface ModPanel {
    ModId id();
    String title();
    void render(ModCanvas canvas, float left, float top, float width, float height, float density);
    default boolean onTap(float localX, float localY, float width, float height) { return false; }
}
