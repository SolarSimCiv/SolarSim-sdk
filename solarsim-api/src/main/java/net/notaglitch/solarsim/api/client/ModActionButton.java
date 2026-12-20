package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

public interface ModActionButton {
    ModId id();
    String label();
    int accentArgb();
    boolean visibleForBody(int systemId, int bodyIndex);
    void onClick(int systemId, int bodyIndex);
}
