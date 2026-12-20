package net.notaglitch.solarsim.api.server;

@FunctionalInterface
public interface CommandHandler {
    void execute(CommandContext context);
}
