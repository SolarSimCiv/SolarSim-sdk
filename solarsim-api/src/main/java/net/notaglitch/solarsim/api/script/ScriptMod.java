package net.notaglitch.solarsim.api.script;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.notaglitch.solarsim.api.client.ModUi;
import net.notaglitch.solarsim.api.event.EventBus;
import net.notaglitch.solarsim.api.script.ScriptWorld.Facts;
import net.notaglitch.solarsim.api.sim.SimulationHandle;

/** A script put to work: what it listens to, replaces and plans goes through the same handles as a Java mod's. */
public final class ScriptMod {
    /** the steps one event or task, one calculation, and the top of the files may take; {@code heavy_scripts} gives 10 times as many */
    public static final int EVENT_STEPS = 200_000, ANSWER_STEPS = 20_000, START_STEPS = 200_000, HEAVY = 10;

    /**
     * What a host gives a script.
     *
     * @param say      shows the player a short message
     * @param print    writes to the game's log
     * @param ui       where screens go, or null where mods have none
     * @param elsewhere there are no screens here, but the players have them: a dedicated server
     * @param supports whether this platform has a {@link net.notaglitch.solarsim.api.ModCapability}, by its id
     */
    public record Host(String modId, String modVersion, SimulationHandle simulation, EventBus events, boolean heavy,
                       Consumer<String> say, Consumer<String> print, ModUi ui, boolean elsewhere, Predicate<String> supports) {}

    private final Host host;
    private final ScriptMachine machine;
    private final ScriptScreens screens;

    private ScriptMod(Script script, Host host) {
        this.host = host;
        this.machine = new ScriptMachine(script, new World());
        this.screens = new ScriptScreens(host.modId, host.ui, host.elsewhere, script.hooks, (code, with) -> machine.run(code, ANSWER_STEPS * (host.heavy ? HEAVY : 1), with));
    }

    /** Only possible while the mod is being loaded, as with a Java mod's {@code onLoad}. */
    public static ScriptMod start(Script script, Host host) {
        ScriptMod m = new ScriptMod(script, host);
        int more = host.heavy ? HEAVY : 1;
        m.machine.start(START_STEPS * more);
        for (Script.Hook h : script.hooks) switch (h.kind) {
            case "on":
                if (!h.name.equals("started")) ScriptEvents.listen(host.events, h.name, e -> m.machine.run(h.code, EVENT_STEPS * more, e)); break;
            case "replace": ScriptSystems.replace(host.simulation, h.name, h.about, (Facts in, Object usual) -> m.machine.run(h.code, ANSWER_STEPS * more, in, usual)); break;
            case "screen": case "display": break; // until they are asked for
            default: host.simulation.onScheduled(h.name, day -> m.machine.run(h.code, EVENT_STEPS * more, day));
        }
        for (Script.Hook h : script.hooks) if (h.kind.equals("on") && h.name.equals("started")) m.machine.run(h.code, EVENT_STEPS * more, new Facts("started"));
        return m;
    }

    private final class World implements ScriptMachine.World {
        @Override public String mod() { return host.modId; }

        @Override public Object object(String name) {
            if (name.equals("mod")) return new Facts("mod").with("id", host.modId).with("version", host.modVersion).with("host", host.simulation.authoritative());
            if (name.equals("screens")) return screens;
            Object o = name.equals("galaxy") ? host.simulation.galaxy().map(ScriptWorld.Galaxy::new).orElse(null) : host.simulation.empire().map(ScriptWorld::empire).orElse(null);
            if (o == null) throw new ScriptException("No galaxy is open yet, so there is no " + name);
            return o;
        }

        @Override public void say(String text) { host.say.accept(text.length() > 200 ? text.substring(0, 200) : text); }
        @Override public void print(String text) { host.print.accept(text.length() > 1000 ? text.substring(0, 1000) : text); }

        private net.notaglitch.solarsim.api.sim.GalaxyHandle galaxy() {
            return host.simulation.galaxy().orElseThrow(() -> new ScriptException("No galaxy is open yet to keep things in"));
        }

        @Override public void save(String key, Object value) { galaxy().setMetadata(key, value == null ? null : ScriptText.write(value)); }

        @Override public Object load(String key) {
            String s = galaxy().metadata(key).orElse(null);
            return s == null ? ScriptObject.UNKNOWN : ScriptText.read(s);
        }

        @Override public void plan(String task, double day, double every) { host.simulation.schedule(task, day, every); }
        @Override public boolean unplan(String task) { return host.simulation.unschedule(task); }

        @Override public double random() {
            return host.simulation.random("script").nextDouble(); // not kept: it belongs to the galaxy that is open now
        }

        @Override public boolean supports(String capability) { return host.supports.test(capability); }
    }
}
