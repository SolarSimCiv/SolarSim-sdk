package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

public interface ModHudWidget {
    enum Anchor { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, TOP_CENTER }

    ModId id();
    Anchor anchor();
    float widthDp();
    float heightDp();
    void render(ModCanvas canvas, float x, float y, float w, float h, float density);
    default boolean onTap(float localX, float localY, float w, float h) { return false; }
}
