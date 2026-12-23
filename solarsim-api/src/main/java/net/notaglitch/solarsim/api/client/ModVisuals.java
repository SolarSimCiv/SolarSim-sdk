package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

/**
 * Effects and pictures at run time. What things look like is defined in {@code data/visuals/*.json}, which also works on
 * consoles and Apple devices. Since 0.8.8c8.7-snapshot2.
 */
public interface ModVisuals {
    /** plays one of the mod's effects at a place on the screen; does nothing while the player has Reduce motion on */
    void playEffect(ModId effect, float x, float y);
    /** loads a picture, model or font ahead of its first use; false if it's missing or can't be used */
    boolean preload(ModId asset);
    /** what this mod's loaded pictures take up, in bytes */
    long memoryUsed();
    /** how much a mod's pictures may take up on this device before the longest unused are let go, in bytes */
    long memoryBudget();
}
