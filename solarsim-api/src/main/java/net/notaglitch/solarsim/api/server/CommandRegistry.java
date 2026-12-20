package net.notaglitch.solarsim.api.server;

/** Registry for custom chat slash commands (e.g. {@code /motd}, {@code /give-res}). */
public interface CommandRegistry {
    void register(String name, String description, String usage, boolean operatorOnly, CommandHandler handler);

    default void register(String name, String description, CommandHandler handler) {
        register(name, description, "/" + name, false, handler);
    }

    default void registerOperator(String name, String description, String usage, CommandHandler handler) {
        register(name, description, usage, true, handler);
    }

    boolean unregister(String name);
}
