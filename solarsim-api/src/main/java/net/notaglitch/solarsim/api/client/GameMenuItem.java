package net.notaglitch.solarsim.api.client;

/** The game's own menu buttons. Those a player needs to get out, change settings or turn a mod off can't be hidden. */
public enum GameMenuItem {
    TITLE_SINGLEPLAYER(GameScreen.TITLE, true), TITLE_MULTIPLAYER(GameScreen.TITLE, true),
    TITLE_ACHIEVEMENTS(GameScreen.TITLE, true), TITLE_LEADERBOARDS(GameScreen.TITLE, true),
    TITLE_OPTIONS(GameScreen.TITLE, false), TITLE_MODS(GameScreen.TITLE, false), TITLE_QUIT(GameScreen.TITLE, false),
    PAUSE_RESUME(GameScreen.PAUSE, false), PAUSE_GALAXY(GameScreen.PAUSE, true), PAUSE_SOCIAL(GameScreen.PAUSE, true),
    PAUSE_OPTIONS(GameScreen.PAUSE, false), PAUSE_MODS(GameScreen.PAUSE, false), PAUSE_EXIT(GameScreen.PAUSE, false),
    TAB_EMPIRE(GameScreen.GAME, true), TAB_FLEET(GameScreen.GAME, true), TAB_SUPPLY(GameScreen.GAME, true),
    TAB_RESEARCH(GameScreen.GAME, true), TAB_DIPLOMACY(GameScreen.GAME, true);

    private final GameScreen screen;
    private final boolean removable;

    GameMenuItem(GameScreen screen, boolean removable) {
        this.screen = screen;
        this.removable = removable;
    }

    public GameScreen screen() { return screen; }

    /** whether {@link ModUi#hideMenuItem} accepts it */
    public boolean removable() { return removable; }
}
