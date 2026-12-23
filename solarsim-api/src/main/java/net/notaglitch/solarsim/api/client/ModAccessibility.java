package net.notaglitch.solarsim.api.client;

/** What the player chose, for what a mod draws itself. {@link UiLayout} follows it without being asked. */
public interface ModAccessibility {
    /** how much larger or smaller than normal the interface is; already part of the density mods are given */
    float uiScale();

    boolean reduceMotion();

    boolean highContrast();
}
