package com.example.network;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.notaglitch.solarsim.api.ModContext;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.SolarSimMod;
import net.notaglitch.solarsim.api.client.ClientHandle;
import net.notaglitch.solarsim.api.client.ModActionButton;
import net.notaglitch.solarsim.api.client.ModCanvas;
import net.notaglitch.solarsim.api.client.ModHudWidget;
import net.notaglitch.solarsim.api.event.ServerEvents;
import net.notaglitch.solarsim.api.server.PlayerHandle;
import net.notaglitch.solarsim.api.sim.StarSystemHandle;

/**
 * One class for both ends of the game. A player's copy asks with a "set" packet. The host's copy checks it, keeps the
 * beacons and sends all of them to everyone with a "list" packet, so nobody's screen can disagree with the host.
 */
public class Beacons implements SolarSimMod {
    static final ModId SET = ModId.of("example_network:set"), LIST = ModId.of("example_network:list");
    private static final int TICKS_BETWEEN = 20, MINUTE = 60 * 60; // at most 60 ticks a second

    private ModContext ctx;
    /** the host's: by player, the system they point to */
    private final Map<Integer, Beacon> beacons = new LinkedHashMap<>();
    private final Map<Integer, Long> lastSet = new HashMap<>();
    private long tick;
    /** what this player's screen shows */
    private String shown = "";

    private record Beacon(String player, int system, String systemName, long until) {}

    @Override public void onLoad(ModContext ctx) {
        this.ctx = ctx;
        // the host gets this with the player who sent it; what a player sends can be anything, so all of it is checked
        ctx.network().registerChannel(SET, (channel, sender, payload) -> {
            if (sender.isPresent() && payload.length == 4) set(sender.get(), ByteBuffer.wrap(payload).getInt());
        });
        // players get this from the host, without a sender
        ctx.network().registerChannel(LIST, (channel, sender, payload) -> {
            if (sender.isEmpty()) shown = new String(payload, StandardCharsets.UTF_8);
        });
        ctx.commands().register("beacon", "Point everyone to a star system", "/beacon <system>", false, c -> {
            Optional<StarSystemHandle> system = c.server().flatMap(s -> s.galaxy()).flatMap(g -> g.findSystemByName(String.join(" ", c.args())));
            if (c.sender().isEmpty()) c.error("Only a player can set a beacon.");
            else if (system.isEmpty()) c.error("There is no such system.");
            else if (!set(c.sender().get(), system.get().id())) c.error("Not so fast.");
        });
        // someone whose game has the mod now: before this, packets to them are dropped
        ctx.events().subscribe(ServerEvents.PlayerReadyEvent.class, e -> e.player.sendPacket(LIST, list()));
        ctx.events().subscribe(ServerEvents.PlayerLeaveEvent.class, e -> {
            lastSet.remove(e.player.seatId());
            if (beacons.remove(e.player.seatId()) != null) ctx.network().broadcastToAll(LIST, list());
        });
        ctx.scheduler().runRepeating(1, 1, this::tick);
        ctx.client().ifPresent(this::screen);
    }

    /** on the host: whether the beacon was set */
    private boolean set(PlayerHandle player, int system) {
        Optional<StarSystemHandle> to = ctx.server().flatMap(s -> s.galaxy()).flatMap(g -> g.system(system));
        Long last = lastSet.get(player.seatId());
        if (to.isEmpty() || last != null && tick - last < TICKS_BETWEEN) return false;
        lastSet.put(player.seatId(), tick);
        beacons.put(player.seatId(), new Beacon(player.displayName(), system, to.get().name(), tick + MINUTE));
        ctx.network().broadcastToAll(LIST, list());
        return true;
    }

    private void tick() {
        tick++;
        boolean gone = false;
        for (Iterator<Beacon> all = beacons.values().iterator(); all.hasNext(); ) if (all.next().until < tick) {
            all.remove();
            gone = true;
        }
        if (gone) ctx.network().broadcastToAll(LIST, list());
    }

    private byte[] list() {
        StringBuilder text = new StringBuilder();
        for (Beacon b : beacons.values()) text.append(b.player).append(": ").append(b.systemName).append('\n');
        return text.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** a button on every world, and the beacons in a corner */
    private void screen(ClientHandle client) {
        client.ui().registerBodyAction(new ModActionButton() {
            @Override public ModId id() { return ModId.of("example_network:point"); }
            @Override public String label() { return "Point others here"; }
            @Override public int accentArgb() { return 0xFFFFC24A; }
            @Override public boolean visibleForBody(int systemId, int bodyIndex) { return true; }
            @Override public void onClick(int systemId, int bodyIndex) {
                ctx.network().sendToServer(SET, ByteBuffer.allocate(4).putInt(systemId).array());
            }
        });
        client.ui().registerHudWidget(new ModHudWidget() {
            private String[] lines() { return shown.isEmpty() ? new String[0] : shown.split("\n"); }
            @Override public ModId id() { return ModId.of("example_network:beacons"); }
            @Override public Anchor anchor() { return Anchor.TOP_LEFT; }
            @Override public float widthDp() { return lines().length == 0 ? 0 : 190; }
            @Override public float heightDp() { return lines().length * 18 + (lines().length == 0 ? 0 : 10); }
            @Override public void render(ModCanvas c, float x, float y, float w, float h, float d) {
                String[] lines = lines();
                if (lines.length == 0) return;
                c.drawRoundRect(x, y, x + w, y + h, 6 * d, 0xC0101830, true, 0);
                for (int i = 0; i < lines.length; i++) c.drawText(lines[i], x + 8 * d, y + (18 * i + 18) * d, 12 * d, 0xFFFFC24A, false);
            }
        });
    }
}
