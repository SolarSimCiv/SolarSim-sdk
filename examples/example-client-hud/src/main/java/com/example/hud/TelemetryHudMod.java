package com.example.hud;

import net.notaglitch.solarsim.api.ModContext;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.SolarSimMod;
import net.notaglitch.solarsim.api.client.ModCanvas;
import net.notaglitch.solarsim.api.client.ModHudWidget;

public class TelemetryHudMod implements SolarSimMod {
    @Override
    public void onLoad(ModContext ctx) {
        ctx.client().ifPresent(client -> client.ui().registerHudWidget(new ModHudWidget() {
            @Override public ModId id() { return ModId.of("example_client_hud:telemetry"); }
            @Override public Anchor anchor() { return Anchor.TOP_RIGHT; }
            @Override public float widthDp() { return 148f; }
            @Override public float heightDp() { return 44f; }

            @Override
            public void render(ModCanvas c, float x, float y, float w, float h, float d) {
                c.drawRoundRect(x, y, x + w, y + h, 8f * d, 0xBB0B1626, true, 0f);
                c.drawRoundRect(x, y, x + w, y + h, 8f * d, 0xFF39A0FF, false, 1.2f * d);
                String day = client.primaryEmpire().map(e -> "DAY " + Math.round(e.day())).orElse("SANDBOX");
                String sys = client.galaxy().map(g -> g.systemCount() + " STARS").orElse("");
                c.drawText(day, x + 10f * d, y + 18f * d, 11f * d, 0xFFE6F4FF, true);
                c.drawText(sys, x + 10f * d, y + 34f * d, 9.5f * d, 0xFF8CC4FF, false);
            }
        }));
    }
}
