package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

/**
 * A full screen of a mod's own, opened with {@link ModUi#openScreen} or put in place of one of the game's with
 * {@link ModUi#replaceScreen}. The game draws the frame with its title and close button, scrolls what doesn't fit,
 * and moves the highlight for keyboards and controllers. No mod can keep a screen from being closed.
 */
public interface CustomScreen {
    enum Transition { NONE, FADE, SLIDE }

    ModId id();

    String title();

    /** Describes the screen from top to bottom. Called for every frame: read the current values and keep it quick */
    void build(UiLayout ui);

    /** drawn behind the layout, over the theme's background */
    default void renderBackground(ModCanvas canvas, float left, float top, float width, float height, float density) {}

    /** how it comes in. Players who turned on Reduce motion never see one */
    default Transition transition() { return Transition.FADE; }

    /** Back was pressed: true if the screen dealt with it itself, such as by going back a page. Pressing the close button skips this */
    default boolean onBack() { return false; }

    default void onOpen() {}

    /** it is off the stack: closed, or the game went to another screen. Not called while the mod is being unloaded */
    default void onClose() {}
}
