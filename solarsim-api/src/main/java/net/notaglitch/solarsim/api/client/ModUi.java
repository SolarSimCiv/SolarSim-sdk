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

    // ---- since 0.8.8c8.7-snapshot2. Older games answer with UnsupportedOperationException: set minGameVersion ----

    /** Opens a screen over the current one. Opening one that is open already brings it back to the front */
    default void openScreen(CustomScreen screen) { throw unsupported(); }

    /** Closes this mod's front screen and shows the one under it */
    default void closeScreen() { throw unsupported(); }

    /**
     * Shows a mod's screen wherever the game would show its own. The game keeps a button on it that brings the original back.
     * The last mod to replace a screen wins; the one before is back once that mod is unloaded.
     */
    default void replaceScreen(GameScreen target, CustomScreen screen) { throw unsupported(); }

    default void restoreScreen(GameScreen target) { throw unsupported(); }

    default void addMenuButton(ModMenuButton button) { throw unsupported(); }

    default void removeMenuButton(ModId id) { throw unsupported(); }

    /** Takes one of the game's own buttons away, until the mod shows it again or is unloaded */
    default void hideMenuItem(GameMenuItem item) { throw unsupported(); }

    default void showMenuItem(GameMenuItem item) { throw unsupported(); }

    /**
     * Presses one of the game's own buttons, for a screen that replaces its menu. Only works while the player is pressing
     * something of this mod's; false if it can't be pressed now.
     */
    default boolean pressMenuItem(GameMenuItem item) { throw unsupported(); }

    default GameScreen currentGameScreen() { throw unsupported(); }

    /** Goes to one of the game's screens. False if it can't be reached from here: nothing takes the player out of a game */
    default boolean openGameScreen(GameScreen screen) { throw unsupported(); }

    /**
     * Opens the map of a world, where buildings that have a {@code map} are put at exact places. Null for the homeworld.
     * False if there is no such world in the system the player is in, or it has no ground.
     */
    default boolean openPlanetMap(String body) { throw new UnsupportedOperationException("Needs a newer game"); }

    /** Opens a world the way players look at it: as a globe. Otherwise as {@link #openPlanetMap}. */
    default boolean openGlobe(String body) { throw new UnsupportedOperationException("Needs a newer game"); }

    /**
     * Opens the map of a city, or before space travel of a settlement.
     *
     * @param body its world, or null for the homeworld
     * @param city its name, or null for the first one
     * @return false if there is no such city in the system the player is in; the screen then stays as it is
     */
    default boolean openCity(String body, String city) { throw new UnsupportedOperationException("Needs a newer game"); }

    /**
     * Goes into the street where a building stands, and opens its front if there are rooms behind it.
     *
     * @param body     its world, or null for the homeworld
     * @param city     its city, or null to look in all of them
     * @param building a building that is on the planet map, or {@code solarsim:spaceport}, {@code mine}, {@code farm}, {@code dockyard} or {@code telescope}
     * @return false if there is none; the screen then stays as it is
     */
    default boolean openBuilding(String body, String city, net.notaglitch.solarsim.api.ModId building) { throw new UnsupportedOperationException("Needs a newer game"); }

    default void showDialog(ModDialog dialog) { throw unsupported(); }

    /** Closes this mod's dialog with this id, or takes it out of the queue, without onDismiss */
    default void closeDialog(ModId id) { throw unsupported(); }

    /** The last theme set wins; null takes this mod's away again */
    default void setTheme(ModTheme theme) { throw unsupported(); }

    default void registerInput(ModInputAction action) { throw unsupported(); }

    default void unregisterInput(ModId id) { throw unsupported(); }

    private static UnsupportedOperationException unsupported() {
        return new UnsupportedOperationException("Needs SolarSim Civ 0.8.8c8.7-snapshot2 or later");
    }
}
