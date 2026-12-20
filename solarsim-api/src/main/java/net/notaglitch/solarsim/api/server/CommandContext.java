package net.notaglitch.solarsim.api.server;

import java.util.List;
import java.util.Optional;

/** Execution context passed to a custom slash command handler. */
public interface CommandContext {
    /** Present when invoked by a connected player; empty when invoked from server console. */
    Optional<PlayerHandle> sender();

    boolean isOperator();

    String commandName();

    List<String> args();

    String rawInput();

    void reply(String message);

    void error(String message);

    Optional<ServerHandle> server();
}
