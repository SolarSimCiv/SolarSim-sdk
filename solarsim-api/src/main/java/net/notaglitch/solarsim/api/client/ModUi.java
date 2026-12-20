package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

public interface ModUi {
    void registerHudWidget(ModHudWidget widget);
    void unregisterHudWidget(ModId id);

    void registerBodyAction(ModActionButton button);
    void registerMapOverlay(MapOverlayLayer layer);

    void openPanel(ModPanel panel);
    void closePanel();
    void toast(String message);
}
