package com.example.serveradmin;

import net.notaglitch.solarsim.api.ModContext;
import net.notaglitch.solarsim.api.SolarSimMod;
import net.notaglitch.solarsim.api.event.ServerEvents;
import net.notaglitch.solarsim.api.registry.VanillaIds;
import net.notaglitch.solarsim.api.server.Command;

public class ServerAdminMod implements SolarSimMod {
    private static final String KEY_MOTD = "motd";
    private ModContext ctx;

    @Override
    public void onLoad(ModContext ctx) {
        this.ctx = ctx;

        ctx.commands().register("motd", "Show or set the server message of the day", "/motd [new message]", false, cmd -> {
            if (!cmd.args().isEmpty() && cmd.isOperator()) {
                String next = String.join(" ", cmd.args());
                ctx.storage().putConfigString(KEY_MOTD, next);
                cmd.reply("MOTD updated: " + next);
            } else {
                String motd = ctx.storage().getConfigString(KEY_MOTD).orElse("Welcome to this modded SolarSim galaxy!");
                cmd.reply(motd);
            }
        });

        ctx.commands().registerOperator("gift", "Grant credits to your empire", "/gift <amount>", cmd -> {
            double amount = cmd.args().isEmpty() ? 500.0 : parseDouble(cmd.args().get(0), 500.0);
            cmd.sender().flatMap(p -> p.empire()).ifPresentOrElse(emp -> {
                emp.addResource(VanillaIds.RES_CREDITS, amount);
                cmd.reply("Granted " + amount + " Credits.");
            }, () -> cmd.error("No active empire."));
        });

        ctx.events().subscribe(ServerEvents.PlayerJoinEvent.class, e -> {
            String motd = ctx.storage().getConfigString(KEY_MOTD).orElse("Welcome to the galaxy, " + e.player.displayName() + "!");
            e.player.sendMessage("[MOTD] " + motd);
        });

        ctx.logger().info("Example Server Admin loaded on " + ctx.platform());
    }

    @Command(name = "motd", description = "Display server MOTD")
    public void motdDoc() {}

    private static double parseDouble(String raw, double fallback) {
        try { return Double.parseDouble(raw); } catch (NumberFormatException ignored) { return fallback; }
    }
}
