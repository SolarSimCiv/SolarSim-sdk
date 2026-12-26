package com.example.menus;

import net.notaglitch.solarsim.api.ModContext;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.SolarSimMod;
import net.notaglitch.solarsim.api.client.ClientHandle;
import net.notaglitch.solarsim.api.client.GameScreen;
import net.notaglitch.solarsim.api.client.ModCanvas;
import net.notaglitch.solarsim.api.client.ModHudWidget;
import net.notaglitch.solarsim.api.client.ModInputAction;
import net.notaglitch.solarsim.api.client.ModKeys;
import net.notaglitch.solarsim.api.client.ModMenuButton;

/** Puts the mod's parts in place. The game takes them all away again when the mod is turned off. */
public class CaptainsLog implements SolarSimMod {
    static ModId id(String path) { return ModId.of("example_menus", path); }

    @Override public void onLoad(ModContext ctx) {
        ClientHandle client = ctx.client().orElseThrow();
        Notes notes = new Notes(ctx.storage());
        LogScreen screen = new LogScreen(client, notes);
        Runnable open = () -> client.ui().openScreen(screen);

        client.ui().addMenuButton(new ModMenuButton(id("title"), GameScreen.TITLE, client.texts().get("log.title"), client.texts().get("log.subtitle"), open));
        client.ui().addMenuButton(new ModMenuButton(id("pause"), GameScreen.PAUSE, client.texts().get("log.title"), "", open));
        // K is free: a key the game uses itself stays the game's. The player can change it on the controls page
        client.ui().registerInput(new ModInputAction(id("open"), client.texts().get("log.open"), ModInputAction.Scope.MAPS,
                ModKeys.letter('K'), null, false, open, null));
        client.ui().registerHudWidget(new DayDisplay(client, notes, open));
    }

    /** the day, over the game */
    private record DayDisplay(ClientHandle client, Notes notes, Runnable open) implements ModHudWidget {
        @Override public ModId id() { return CaptainsLog.id("day"); }
        @Override public Anchor anchor() { return Anchor.TOP_RIGHT; }
        @Override public float widthDp() { return notes.showDay() ? 90 * notes.size() : 0; }
        @Override public float heightDp() { return notes.showDay() ? 28 * notes.size() : 0; }

        @Override public void render(ModCanvas c, float x, float y, float w, float h, float d) {
            if (!notes.showDay() || client.primaryEmpire().isEmpty()) return;
            c.drawRoundRect(x, y, x + w, y + h, 6 * d, 0xC0101830, true, 0);
            c.drawText(client.texts().get("log.day", (int) client.primaryEmpire().get().day()), x + 10 * d, y + h * 0.68f, 13 * d * notes.size(), 0xFFE6F4FF, true);
        }

        @Override public boolean onTap(float x, float y, float w, float h) {
            open.run();
            return true;
        }
    }
}
