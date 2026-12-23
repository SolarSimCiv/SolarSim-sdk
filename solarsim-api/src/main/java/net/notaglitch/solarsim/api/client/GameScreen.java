package net.notaglitch.solarsim.api.client;

/**
 * The game's own screens, as mods can name them. SUBMENU stands for any menu a mod can neither open nor replace,
 * such as the multiplayer pages, the controls page or a text prompt's owner.
 */
public enum GameScreen {
    TITLE(true), CREATE(true), SAVES(true), OPTIONS(true), GUIDE(true),
    GAME(false), GALAXY(false), PAUSE(true),
    EMPIRE(true), FLEET(true), SUPPLY(true), RESEARCH(true), DIPLOMACY(true), GOALS(true),
    SUBMENU(false);

    private final boolean replaceable;

    GameScreen(boolean replaceable) { this.replaceable = replaceable; }

    /** whether {@link ModUi#replaceScreen} accepts it. The maps are extended with widgets and overlays instead */
    public boolean replaceable() { return replaceable; }
}
