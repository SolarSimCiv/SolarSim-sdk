package net.notaglitch.solarsim.api.script;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.notaglitch.solarsim.api.script.ScriptWorld.Facts;
import net.notaglitch.solarsim.api.sim.SimulationHandle;
import net.notaglitch.solarsim.api.sim.SimulationSystem;
import net.notaglitch.solarsim.api.sim.SimulationSystems;
import net.notaglitch.solarsim.api.sim.SimulationSystems.*;

import static net.notaglitch.solarsim.api.script.ScriptWorld.*;

/** The game's calculations a script can replace: all of {@link SimulationSystems}. */
final class ScriptSystems {
    private ScriptSystems() {}

    static final List<String> NAMES;
    static {
        List<String> all = new ArrayList<>();
        for (SimulationSystem<?, ?> s : SimulationSystems.all()) all.add(s.id().path());
        NAMES = Collections.unmodifiableList(all);
    }

    /** the script's function: given the facts and the game's own answer, says its answer, or null for the game's */
    interface Answer { Object of(Facts in, Object usual); }

    private interface Tell<I> { void facts(I in, Facts f); }

    static void replace(SimulationHandle sim, String name, String about, Answer a) {
        for (SimulationSystem<?, ?> s : SimulationSystems.all()) if (s.id().path().equals(name)) {
            one(sim, s, name, about, a);
            return;
        }
        throw new ScriptException("The game has no calculation " + name);
    }

    private static <I, O> void one(SimulationHandle sim, SimulationSystem<I, O> system, String name, String about, Answer a) {
        sim.replace(system, about, (in, vanilla) -> {
            O usual = vanilla.get();
            Object out = a.of(facts(name, in), to(usual));
            return out == null ? usual : from(name, system.outputType(), out, usual);
        });
    }

    private static Facts facts(String name, Object in) {
        Facts f = new Facts(name);
        if (in instanceof EmpireInput) {
            EmpireInput x = (EmpireInput) in;
            f.with("empire", empire(x.empire())).with("day", n(x.day()));
        } else if (in instanceof LaunchInput) {
            LaunchInput x = (LaunchInput) in;
            f.with("empire", empire(x.empire())).with("type", x.craftKindId().toString()).with("deltaV", n(x.deltaV())).with("fromSurface", x.fromSurface());
        } else if (in instanceof CombatInput) {
            CombatInput x = (CombatInput) in;
            f.with("empire", empire(x.empire())).with("opponent", x.opponent()).with("system", n(x.systemId())).with("youAttack", x.youAttack())
                    .with("yourStrength", n(x.yourStrength())).with("theirStrength", n(x.theirStrength())).with("yourFleet", n(x.yourFleet())).with("theirFleet", n(x.theirFleet()))
                    .with("siege", n(x.siege())).with("days", n(x.days()));
        } else if (in instanceof PeaceInput) {
            PeaceInput x = (PeaceInput) in;
            f.with("empire", empire(x.empire())).with("opponent", x.opponent()).with("yourStrength", n(x.yourStrength())).with("theirStrength", n(x.theirStrength()))
                    .with("weariness", n(x.weariness())).with("siege", n(x.siege())).with("warDays", n(x.warDays())).with("youStartedIt", x.youStartedIt());
        } else if (in instanceof ColonyInput) {
            ColonyInput x = (ColonyInput) in;
            f.with("empire", empire(x.empire())).with("colony", colony(x.colony())).with("day", n(x.day()));
        } else if (in instanceof PriceInput) {
            PriceInput x = (PriceInput) in;
            f.with("empire", empire(x.empire())).with("resource", x.resourceId().toString()).with("buying", x.buying()).with("day", n(x.day()));
        } else if (in instanceof RivalInput) {
            RivalInput x = (RivalInput) in;
            f.with("empire", empire(x.empire())).with("rival", rival(x.rival())).with("day", n(x.day()));
        } else if (in instanceof StanceInput) {
            StanceInput x = (StanceInput) in;
            f.with("empire", empire(x.empire())).with("judge", rival(x.judge())).with("opponent", rival(x.opponent())).with("reason", x.reason());
        } else if (in instanceof ResearchInput) {
            ResearchInput x = (ResearchInput) in;
            f.with("empire", empire(x.empire())).with("tech", x.techId().toString());
        } else if (in instanceof ExpansionInput) {
            ExpansionInput x = (ExpansionInput) in;
            ScriptList choices = new ScriptList();
            for (WorldChoice c : x.choices()) choices.add(new ScriptMap().put("system", n(c.systemId())).put("name", c.body()).put("type", c.worldType())
                    .put("capacity", n(c.capacity())).put("jumps", n(c.jumps())).put("worth", n(c.worth())));
            f.with("empire", empire(x.empire())).with("rival", rival(x.rival())).with("choices", choices).with("day", n(x.day()));
        } else if (in instanceof RivalColonyInput) {
            RivalColonyInput x = (RivalColonyInput) in;
            f.with("empire", empire(x.empire())).with("rival", rival(x.rival())).with("colony", colony(x.colony())).with("day", n(x.day()));
        } else if (in instanceof WarInput) {
            WarInput x = (WarInput) in;
            f.with("empire", empire(x.empire())).with("rival", rival(x.rival())).with("ready", x.ready()).with("yourStrength", n(x.yourStrength()))
                    .with("theirStrength", n(x.theirStrength())).with("day", n(x.day()));
        } else throw new ScriptException("Scripts can't replace " + name + " yet");
        return f;
    }

    private static Object to(Object v) {
        if (v instanceof Integer) return n((Integer) v);
        if (v instanceof Goods) {
            Goods g = (Goods) v;
            return new ScriptMap().put("credits", n(g.credits())).put("food", n(g.food())).put("structurals", n(g.structurals()))
                    .put("volatiles", n(g.volatiles())).put("exotics", n(g.exotics())).put("science", n(g.science()));
        }
        if (v instanceof CombatResult) {
            CombatResult c = (CombatResult) v;
            return new ScriptMap().put("yourLosses", n(c.yourLosses())).put("theirLosses", n(c.theirLosses())).put("siegeChange", n(c.siegeChange()));
        }
        return v;
    }

    /** what a map leaves out stays as usual */
    private static double part(Map<String, Object> m, String name, double usual) {
        Object v = m.get(name);
        if (v == null) return usual;
        if (!(v instanceof Double)) throw new ScriptException(name + " must be a number, not " + ScriptText.kind(v));
        return (Double) v;
    }

    private static <O> O from(String name, Class<O> type, Object v, O usual) {
        Object out = null;
        if (type == Double.class && v instanceof Double) out = v;
        else if (type == Boolean.class && v instanceof Boolean) out = v;
        else if (type == String.class && v instanceof String) out = v;
        else if (type == Integer.class && v instanceof Double && (Double) v == Math.floor((Double) v) && Math.abs((Double) v) < 1e9) out = (int) (double) (Double) v;
        else if (type == Goods.class && v instanceof ScriptMap) {
            Map<String, Object> m = ((ScriptMap) v).items;
            Goods g = (Goods) usual;
            out = new Goods(part(m, "credits", g.credits()), part(m, "food", g.food()), part(m, "structurals", g.structurals()),
                    part(m, "volatiles", g.volatiles()), part(m, "exotics", g.exotics()), part(m, "science", g.science()));
        } else if (type == CombatResult.class && v instanceof ScriptMap) {
            Map<String, Object> m = ((ScriptMap) v).items;
            CombatResult c = (CombatResult) usual;
            out = new CombatResult(part(m, "yourLosses", c.yourLosses()), part(m, "theirLosses", c.theirLosses()), part(m, "siegeChange", c.siegeChange()));
        }
        if (out == null) throw new ScriptException(name + " can't answer " + ScriptText.kind(v));
        @SuppressWarnings("unchecked") O o = (O) out;
        return o;
    }
}
