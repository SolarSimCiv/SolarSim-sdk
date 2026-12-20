package net.notaglitch.solarsim.api;

/**
 * Entrypoint interface implemented by every SolarSim Java mod.
 * Implementations must have a public no-arg constructor and pass the static bytecode sandbox.
 */
public interface SolarSimMod {
    /** Called once when the mod archive is verified and initialized. Register content, commands, and listeners here. */
    void onLoad(ModContext ctx);

    /** Called when the mod becomes active in the current session or server. */
    default void onEnable() {}

    /** Called before unloading or leaving a session/world. */
    default void onDisable() {}

    /** Called when the mod's classloader is being released. */
    default void onUnload() {}
}
