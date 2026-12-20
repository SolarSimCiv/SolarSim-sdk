package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

public interface MapOverlayLayer {
    ModId id();
    String displayName();
    boolean isGalaxyMapLayer();
    void renderGalaxyOverlay(ModCanvas canvas, float width, float height, float panX, float panY, float zoom);
    default void renderSystemOverlay(ModCanvas canvas, float width, float height, int systemId) {}
    default boolean onTapGalaxy(float screenX, float screenY) { return false; }
}
