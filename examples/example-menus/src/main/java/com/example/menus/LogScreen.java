package com.example.menus;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.client.ClientHandle;
import net.notaglitch.solarsim.api.client.CustomScreen;
import net.notaglitch.solarsim.api.client.ModDialog;
import net.notaglitch.solarsim.api.client.ModTexts;
import net.notaglitch.solarsim.api.client.UiLayout;

/** The log itself. build runs for every frame and says what is on the screen; the game lays it out for any size and input. */
final class LogScreen implements CustomScreen {
    private final ClientHandle client;
    private final Notes notes;

    LogScreen(ClientHandle client, Notes notes) {
        this.client = client;
        this.notes = notes;
    }

    @Override public ModId id() { return CaptainsLog.id("log"); }
    @Override public String title() { return client.texts().get("log.title"); }

    @Override public void build(UiLayout ui) {
        ModTexts t = client.texts();
        ui.caption(client.primaryEmpire().map(e -> t.get("log.day", (int) e.day())).orElse(t.get("log.no_galaxy")));
        ui.textField("new", t.get("log.new"), "", line -> notes.add(client.primaryEmpire().map(e -> t.get("log.day", (int) e.day()) + ": ").orElse("") + line));
        if (notes.lines().isEmpty()) ui.text(t.get("log.empty"));
        for (String line : notes.lines()) ui.card(card -> card.text(line));
        ui.divider();
        ui.toggle("day", t.get("log.show_day"), notes.showDay(), notes::showDay);
        ui.slider("size", t.get("log.size"), notes.size(), 1, 1.5f, 0.5f, notes::size);
        ui.button("clear", t.get("log.clear"), UiLayout.ButtonStyle.NORMAL.withEnabled(!notes.lines().isEmpty()), () -> client.ui().showDialog(
                ModDialog.confirm(CaptainsLog.id("sure"), t.get("log.clear"), t.get("log.sure", notes.lines().size()), t.get("log.clear"), notes::clear, t.get("log.keep"))));
    }
}
