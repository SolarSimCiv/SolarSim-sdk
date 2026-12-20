package com.example.content;

import net.notaglitch.solarsim.api.ModContext;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.SolarSimMod;
import net.notaglitch.solarsim.api.event.SimulationEvents;

import java.nio.charset.StandardCharsets;

public class AntimatterMod implements SolarSimMod {
    public static final ModId ANTIMATTER = ModId.of("example_content:antimatter");
    public static final ModId CHANNEL_PING = ModId.of("example_content:ping");

    @Override
    public void onLoad(ModContext ctx) {
        ctx.network().registerChannel(CHANNEL_PING, (channel, sender, payload) -> {
            String msg = new String(payload, StandardCharsets.UTF_8);
            ctx.logger().info("Received packet on " + channel + ": " + msg);
        });

        ctx.events().subscribe(SimulationEvents.DayElapsedEvent.class, e -> {
            if (e.day % 10 == 0 && e.empire != null) {
                e.empire.addResource(ANTIMATTER, 1.0);
            }
        });

        ctx.commands().register("antimatter", "Check your Antimatter stockpile", cmd -> {
            cmd.sender().flatMap(p -> p.empire()).ifPresentOrElse(
                    emp -> cmd.reply("Antimatter: " + emp.resource(ANTIMATTER)),
                    () -> cmd.reply("No active empire.")
            );
        });
    }
}
