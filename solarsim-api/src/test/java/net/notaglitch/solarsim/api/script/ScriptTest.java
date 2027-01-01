package net.notaglitch.solarsim.api.script;

import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.notaglitch.solarsim.api.ModCapability;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.ModPlatform;
import net.notaglitch.solarsim.api.event.Event;
import net.notaglitch.solarsim.api.event.EventBus;
import net.notaglitch.solarsim.api.event.EventPriority;
import net.notaglitch.solarsim.api.event.SimulationEvents;
import net.notaglitch.solarsim.api.sim.EmpireHandle;
import net.notaglitch.solarsim.api.sim.GalaxyHandle;
import net.notaglitch.solarsim.api.sim.SimulationHandle;
import net.notaglitch.solarsim.api.sim.SimulationSystem;
import net.notaglitch.solarsim.api.sim.SimulationSystems;
import net.notaglitch.solarsim.api.sim.SimulationTask;
import net.notaglitch.solarsim.api.sim.SystemReplacement;
import org.junit.Test;

import static org.junit.Assert.*;

public class ScriptTest {
    /** what everywhere.solar gives; the console game must print the same (ConsoleNetCheck's "script") */
    static final String EVERYWHERE = "641388|610|0 1 -1 0.1 0.333333 2.5e-7 123456789.125 1e15 6.02e22 1e23 3333333.333333|{b: 2, a: 1, c d: [true, null, x], e: 11}|[1, 2, 3]|4|12.5|null|625:-2:else:false:true";

    private final List<String> said = new ArrayList<>(), printed = new ArrayList<>();
    private final Map<String, String> kept = new HashMap<>();
    private final Map<String, Double> stock = new HashMap<>();
    private final Map<Class<?>, List<Consumer<Event>>> listeners = new HashMap<>();
    private final Map<String, SystemReplacement<?, ?>> systems = new HashMap<>();
    private final Map<String, SimulationTask> tasks = new HashMap<>();
    private final Map<String, double[]> plans = new HashMap<>();
    private boolean open = true;

    @SuppressWarnings("unchecked")
    private static <T> T fake(Class<T> type, java.util.function.BiFunction<String, Object[], Object> does) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (p, m, a) -> does.apply(m.getName(), a));
    }

    /** as large as the game's ids get */
    private static final net.notaglitch.solarsim.api.sim.Person rill = new net.notaglitch.solarsim.api.sim.Person(Integer.MIN_VALUE, "Rill", "human", "human", java.util.Optional.empty(), ""),
            moss = new net.notaglitch.solarsim.api.sim.Person(Integer.MAX_VALUE, "Moss", "animal", "cat", java.util.Optional.of(net.notaglitch.solarsim.api.ModId.of("testmod:folk")), "Hill Folk");
    private final List<String> asked = new ArrayList<>();
    private final net.notaglitch.solarsim.api.sim.FamilyHandle family = fake(net.notaglitch.solarsim.api.sim.FamilyHandle.class, (m, a) -> switch (m) {
        case "leads" -> true;
        case "generation" -> 2;
        case "heads", "suitors" -> List.of(rill, moss);
        case "children" -> List.of();
        case "partner" -> java.util.Optional.of(moss);
        case "heir" -> java.util.Optional.empty();
        case "timeGone" -> 0.25;
        default -> { asked.add(m + java.util.Arrays.toString(a)); yield new net.notaglitch.solarsim.api.sim.OrderResult(false, "Not now"); }
    });
    private final net.notaglitch.solarsim.api.sim.CityHandle city = fake(net.notaglitch.solarsim.api.sim.CityHandle.class, (m, a) -> switch (m) {
        case "name" -> "Reedham";
        case "place" -> new net.notaglitch.solarsim.api.sim.MapPoint(12.5, -30);
        case "districts" -> List.of("homes", "");
        case "lots" -> List.of(new net.notaglitch.solarsim.api.sim.CityLot(7, 1, -2, "north", 0, "homes", 0.5));
        case "drawnRoads" -> List.of(new net.notaglitch.solarsim.api.sim.CityRoad(true, 3, 0));
        default -> { asked.add(m + java.util.Arrays.toString(a)); yield new net.notaglitch.solarsim.api.sim.OrderResult(true, ""); }
    });

    private final EmpireHandle empire = fake(EmpireHandle.class, (m, a) -> switch (m) {
        case "name" -> "Testers";
        case "resource" -> stock.getOrDefault(a[0].toString(), 0.0);
        case "addResource" -> { stock.merge(a[0].toString(), (Double) a[1], Double::sum); yield null; }
        case "commander" -> java.util.Optional.of(rill);
        case "family" -> java.util.Optional.of(family);
        case "cities" -> List.of(city);
        case "consumeResource" -> { throw new IllegalArgumentException("Unknown resource " + a[0]); }
        default -> throw new UnsupportedOperationException(m);
    });
    private final GalaxyHandle galaxy = fake(GalaxyHandle.class, (m, a) -> switch (m) {
        case "metadata" -> java.util.Optional.ofNullable(kept.get(a[0]));
        case "setMetadata" -> { if (a[1] == null) kept.remove(a[0]); else kept.put((String) a[0], (String) a[1]); yield null; }
        default -> throw new UnsupportedOperationException(m);
    });
    private final SimulationHandle sim = fake(SimulationHandle.class, (m, a) -> switch (m) {
        case "authoritative" -> open;
        case "galaxy" -> java.util.Optional.ofNullable(open ? galaxy : null);
        case "empire" -> java.util.Optional.ofNullable(open ? empire : null);
        case "replace" -> { systems.put(((SimulationSystem<?, ?>) a[0]).id().path(), (SystemReplacement<?, ?>) a[2]); yield null; }
        case "onScheduled" -> { tasks.put((String) a[0], (SimulationTask) a[1]); yield null; }
        case "schedule" -> { plans.put((String) a[0], new double[]{(Double) a[1], (Double) a[2]}); yield null; }
        case "random" -> { long[] n = {42}; yield (net.notaglitch.solarsim.api.sim.SimRandom) () -> n[0] = n[0] * 6364136223846793005L + 1442695040888963407L; }
        default -> throw new UnsupportedOperationException(m);
    });
    private final EventBus bus = new EventBus() {
        @Override public <T extends Event> AutoCloseable subscribe(Class<T> t, Consumer<T> l) { return subscribe(t, EventPriority.NORMAL, false, l); }
        @Override public <T extends Event> AutoCloseable subscribe(Class<T> t, EventPriority p, Consumer<T> l) { return subscribe(t, p, false, l); }
        @SuppressWarnings("unchecked") @Override public <T extends Event> AutoCloseable subscribe(Class<T> t, EventPriority p, boolean c, Consumer<T> l) {
            listeners.computeIfAbsent(t, k -> new ArrayList<>()).add((Consumer<Event>) l);
            return () -> {};
        }
        @Override public void unsubscribeAll() {}
    };

    private net.notaglitch.solarsim.api.client.ModUi ui;
    private boolean elsewhere;

    private void start(String text) {
        ScriptMod.start(Script.compile(Map.of("scripts/main.solar", text)), new ScriptMod.Host("testmod", "1.0.0", sim, bus, false, said::add, printed::add, ui, elsewhere,
                c -> ModCapability.supports(ModPlatform.WII, c)));
    }

    /** runs these lines as a task and gives what they print */
    private String run(String lines) {
        printed.clear();
        tasks.clear();
        start("task t(day) {\n" + lines + "\n}");
        tasks.get("t").run(1);
        return String.join("|", printed);
    }

    private static void fails(String expected, Runnable r) {
        try {
            r.run();
        } catch (ScriptException e) {
            assertTrue(e.getMessage() + " should have: " + expected, e.getMessage().contains(expected));
            return;
        }
        fail("Nothing went wrong, but should have: " + expected);
    }

    private <T extends Event> T send(T e) {
        for (Consumer<Event> l : listeners.getOrDefault(e.getClass(), List.of())) l.accept(e);
        return e;
    }

    @Test public void theSameEverywhere() throws Exception {
        try (InputStream in = ScriptTest.class.getResourceAsStream("/script/everywhere.solar")) {
            start(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
        tasks.get("check").run(0);
        assertEquals(EVERYWHERE, printed.get(0));
    }

    @Test public void mathsIsClose() {
        for (double x = -30; x < 30; x += 0.173) {
            assertEquals(Math.sin(x), ScriptMath.sin(x, 0), 1e-15);
            assertEquals(Math.cos(x), ScriptMath.sin(x, 1), 1e-15);
            assertEquals(1, ScriptMath.exp(x) / Math.exp(x), 1e-15);
            assertEquals(Math.log(x + 31), ScriptMath.log(x + 31), 1e-15);
            assertEquals(1, ScriptMath.pow(x + 31, 1.7) / Math.pow(x + 31, 1.7), 1e-14);
            for (double y = -5; y < 5; y += 0.77) assertEquals(Math.atan2(x, y), ScriptMath.atan2(x, y), 1e-15);
        }
        assertEquals(1, ScriptMath.exp(709) / Math.exp(709), 1e-13);
        assertEquals(1, ScriptMath.exp(-690) / Math.exp(-690), 1e-13);
        assertEquals(Math.log(5e-320), ScriptMath.log(5e-320), 1e-12);
    }

    @Test public void numbersReadAndWrite() {
        java.util.Random r = new java.util.Random(5);
        for (int i = 0; i < 20000; i++) {
            String s = (r.nextInt(2000000) - 1000000) + "." + (100000 + r.nextInt(900000));
            assertEquals(Double.parseDouble(s), ScriptText.parse(s), 0);
            double d = r.nextGaussian() * Math.pow(10, r.nextInt(30) - 15);
            assertEquals(d, (Double) ScriptText.read(ScriptText.write(d)), 0);
        }
        assertNull(ScriptText.parse("1234567890123456"));
        assertNull(ScriptText.parse("1e23"));
        assertEquals("0.333333", ScriptText.number(1 / 3.0));
        assertEquals("1e10", ScriptText.number(1e10).equals("10000000000") ? "1e10" : "");
    }

    @Test public void eventsReachTheGameAndCanStopThings() {
        start("""
                on day(e) {
                    empire.add("solarsim:credits", 5)
                    if e.day % 10 == 0 { say("Day " + e.day) }
                }
                on research(e) { if e.tech == "solarsim:lasers" { e.cancel("Not today") } }
                """);
        for (int d = 1; d <= 20; d++) send(new SimulationEvents.DayElapsedEvent(galaxy, empire, d));
        assertEquals(100, stock.get("solarsim:credits"), 0);
        assertEquals(List.of("Day 10", "Day 20"), said);
        var stopped = send(new SimulationEvents.TechResearchStartEvent(empire, ModId.of("solarsim:lasers")));
        assertTrue(stopped.isCancelled());
        assertEquals("Not today", stopped.cancelReason());
        assertFalse(send(new SimulationEvents.TechResearchStartEvent(empire, ModId.of("solarsim:mining"))).isCancelled());
    }

    @Test public void peopleAndTowns() {
        assertEquals("Rill -2147483648 null|Moss testmod:folk from Hill Folk|true 2 2 0 null 0.25|{done: false, message: Not now}", run("""
                print(empire.commander.name + " " + empire.commander.id + " " + empire.commander.people)
                let f = empire.family
                print(f.partner.name + " " + f.partner.people + " from " + f.partner.from)
                print(f.leads + " " + f.generation + " " + f.heads.size + " " + f.children.size + " " + f.heir + " " + f.timeGone)
                f.choosePartner(f.suitors[0].id)
                f.letFamilyChoose()
                print(f.chooseHeir(f.partner.id))"""));
        assertEquals(List.of("choosePartner[-2147483648]", "letFamilyChoosenull", "chooseHeir[2147483647]"), asked);
        asked.clear();
        assertEquals("Reedham 12.5 -30 [homes, ]|7 1 -2 north 0 homes 0.5|{across: true, column: 3, row: 0}|true", run("""
                let c = empire.cities[0]
                print(c.name + " " + c.longitude + " " + c.latitude + " " + c.districts)
                let l = c.lots[0]
                print(l.id + " " + l.column + " " + l.row + " " + l.side + " " + l.district + " " + l.zone + " " + l.built)
                print(c.roads[0])
                print(c.zoneDistricts(["parks", ""]).done)
                c.zoneLots("trade", [l.id])
                c.balance()
                c.drawRoads([{across: false, column: -1, row: 2}])
                c.removeRoads(c.roads)"""));
        assertEquals("[zoneDistricts[[parks, ]], zoneLots[trade, [7]], balancenull, drawRoads[[CityRoad[across=false, column=-1, row=2]]], removeRoads[[CityRoad[across=true, column=3, row=0]]]]", asked.toString());
        fails("an id", () -> run("empire.family.chooseHeir(0.5)"));
        fails("A road is a map", () -> run("empire.cities[0].drawRoads([3])"));
        fails("across is true or false", () -> run("empire.cities[0].drawRoads([{column: 1, row: 1}])"));
        fails("must be a whole number", () -> run("empire.cities[0].zoneLots(\"homes\", [\"x\"])"));
        fails("A zone is a name", () -> run("empire.cities[0].zoneDistricts([1])"));
    }

    @Test @SuppressWarnings("unchecked") public void calculationsAreReplaced() {
        start("""
                replace upkeep "Half upkeep" (e, usual) { return usual / 2 }
                replace colony_output "More food" (e, usual) { usual.food = 1 return usual }
                """.replace("usual.food = 1 return usual", "return {food: usual.food * 3}"));
        var upkeep = (SystemReplacement<SimulationSystems.EmpireInput, Double>) systems.get("upkeep");
        assertEquals(4, upkeep.run(new SimulationSystems.EmpireInput(empire, 3), () -> 8.0), 0);
        var output = (SystemReplacement<SimulationSystems.ColonyInput, SimulationSystems.Goods>) systems.get("colony_output");
        assertEquals(new SimulationSystems.Goods(1, 6, 3, 4, 5, 6), output.run(new SimulationSystems.ColonyInput(empire, null, 3), () -> new SimulationSystems.Goods(1, 2, 3, 4, 5, 6)));
    }

    @Test public void everyEventAndCalculationIsCovered() {
        StringBuilder b = new StringBuilder();
        for (String s : ScriptEvents.NAMES) b.append("on ").append(s).append("(e) {}\n");
        for (String s : ScriptSystems.NAMES) b.append("replace ").append(s).append(" \"x\" (e, usual) { return usual }\n");
        start(b.toString());
        assertEquals(SimulationSystems.all().size(), systems.size());
        assertEquals(SimulationEvents.class.getDeclaredClasses().length - 1, listeners.size()); // all but the tick
    }

    @Test public void whatIsSavedComesBack() {
        assertEquals("[1, 0.1, {a: null, b: ~x}, \"q\\\n]|7|none", run("save(\"k\", [1, 0.1, {a: null, b: \"~x\"}, \"\\\"q\\\\\\n\"])\nprint(load(\"k\"))\nprint(load(\"n\", 7))\nprint(load(\"n\") or \"none\")"));
        assertEquals("true", run("save(\"x\", 1 / 3)\nprint(load(\"x\") == 1 / 3)"));
        kept.put("java", "plain words");
        assertEquals("plain words", run("print(load(\"java\"))"));
        assertEquals("null", run("save(\"x\", null)\nprint(load(\"x\"))"));
        fails("Can't save a empire", () -> run("save(\"x\", empire)"));
    }

    @Test public void placesInListsAndMaps() {
        assertEquals("[1, 9, 3]|{a: 5, b: 2}", run("let l = [1, 2, 3]\nl[1] = 9\nlet m = {a: 1, b: 2}\nm[\"a\"] = 5\nprint(l)\nprint(m)"));
        assertEquals("[1, 2]|[1]", run("let l = [1]\nlet m = l + [2]\nprint(m)\nprint(l)"));
        fails("Can't add", () -> run("print([1] + 2)"));
        fails("Only a value", () -> run("let l = [1]\n(true ? l : l[0]) = 4"));
        fails("Only a value", () -> run("let l = [1]\ntrue and l[0] = 4"));
        fails("no place 3", () -> run("print([1, 2, 3][3])"));
    }

    @Test public void mistakesSayWhere() {
        fails("scripts/main.solar:2: Expected a new line", () -> start("fn a() { return 1 }\nlet x = 1 2"));
        fails("There is no event dya", () -> start("on dya(e) {}"));
        fails("did you mean day", () -> start("on da(e) {}"));
        fails("There is no function foo", () -> run("foo()"));
        fails("scripts/main.solar:3: An? empire has no money".replace("An?", "A"), () -> run("let a = 1\nprint(empire.money)"));
        fails("a division by 0", () -> run("print(1 / 0)"));
        fails("stays as it is", () -> start("let a = 1\nfn f() { a = 2 }"));
        fails("can't be changed", () -> { start("let a = [1]\ntask t() { a.add(2) }"); tasks.get("t").run(1); });
        fails("Unknown resource testmod:gold", () -> run("empire.spend(\"gold\", 1)"));
        fails("There is no task", () -> run("plan(\"other\", 5)"));
        fails("No galaxy is open", () -> { open = false; start("let a = empire.name"); });
    }

    @Test public void nothingRunsAway() {
        fails("too many steps", () -> run("while true {}"));
        fails("Too many calls", () -> { start("fn f(x) { return f(x) + 1 }\ntask t() { f(1) }"); tasks.get("t").run(1); });
        fails("too many steps", () -> run("let s = \"xxxxxxxxxxxxxxxx\"\nwhile true { s = (s + s).part(0, 30000) }"));
        fails("at most", () -> run("range(20000)"));
        fails("Too many things inside", () -> run("print(" + "(".repeat(100) + "1" + ")".repeat(100) + ")"));
        String deep = run("let l = []\nfor i in range(5000) { l = [l] }\nprint(l)"); // and shown without running out of stack
        assertTrue(deep.length() < 100);
        fails("KB together", () -> start("// " + "x".repeat(Script.MAX_CHARS)));
        assertEquals("fine", run("print(\"fine\")")); // and the next one runs as usual
    }

    private static final String SCREENS = """
            on started(e) {
                screens.button("title", "Stock", "stock", "What there is")
                screens.display("bar", "top_right", 160, 40)
            }
            screen stock "Stock" (ui) {
                let rich = ui.toggle("Rich", load("rich", false))
                save("rich", rich)
                let much = ui.slider("How much", load("much", 5), 0, 10, 1)
                save("much", much)
                if ui.button("Take " + much, "Once") { empire.add("solarsim:credits", much) }
                let p = ui.buttons(["One", "Two"])
                if p != null { print("pressed " + p) }
                save("name", ui.field("Name", load("name", "")))
                ui.progress("Half", 0.5)
            }
            display bar(d) {
                d.rect(0, 0, d.width, d.height, "#80102030", 6)
                d.text("Hi", 4, 20, 14, "#FFFFFF", true)
            }
            """;

    @Test @SuppressWarnings("unchecked") public void screensAreDescribedAndAnswer() {
        List<Object[]> asked = new ArrayList<>();
        ui = fake(net.notaglitch.solarsim.api.client.ModUi.class, (m, a) -> {
            Object[] all = new Object[a == null ? 1 : a.length + 1];
            all[0] = m;
            if (a != null) System.arraycopy(a, 0, all, 1, a.length);
            asked.add(all);
            return null;
        });
        start(SCREENS);
        assertEquals("addMenuButton", asked.get(0)[0]);
        assertEquals("one screen can have a button in several places", "testmod:stock_on_title", "" + ((net.notaglitch.solarsim.api.client.ModMenuButton) asked.get(0)[1]).id());
        ((net.notaglitch.solarsim.api.client.ModMenuButton) asked.get(0)[1]).onPress().run();
        assertEquals("openScreen", asked.get(2)[0]);
        var screen = (net.notaglitch.solarsim.api.client.CustomScreen) asked.get(2)[1];
        assertEquals("Stock", screen.title());

        Map<String, Object> press = new HashMap<>();
        List<String> shown = new ArrayList<>();
        var layout = new net.notaglitch.solarsim.api.client.UiLayout[1];
        layout[0] = fake(net.notaglitch.solarsim.api.client.UiLayout.class, (m, a) -> {
            if (m.equals("columns")) for (Object c : (List<?>) a[1]) ((Consumer<Object>) c).accept(layout[0]);
            else if (m.equals("button")) {
                shown.add((String) a[1]);
                if (press.remove((String) a[1]) != null) ((Runnable) a[a.length - 1]).run();
            } else if (a.length > 2 && press.containsKey((String) a[1])) ((Consumer<Object>) a[a.length - 1]).accept(press.remove((String) a[1]));
            return null;
        });
        press.put("Rich", true);
        press.put("How much", 7f);
        press.put("Two", 1);
        press.put("Name", "Ada");
        screen.build(layout[0]);
        assertEquals("nothing until the next frame", "{}", printed.isEmpty() && stock.isEmpty() ? "{}" : "" + printed + stock);
        press.put("Take 7", 1); // the label changes with the slider, and is still the same button
        screen.build(layout[0]);
        assertEquals(List.of("Take 5", "One", "Two", "Take 7", "One", "Two"), shown);
        assertEquals(List.of("pressed Two"), printed);
        assertEquals("true 7 \"Ada\"", kept.get("rich") + " " + kept.get("much") + " " + kept.get("name"));
        screen.build(layout[0]);
        assertEquals("once", Map.of("solarsim:credits", 7.0), stock);
        screen.build(layout[0]);
        assertEquals("once", Map.of("solarsim:credits", 7.0), stock);

        List<String> drawn = new ArrayList<>();
        ((net.notaglitch.solarsim.api.client.ModHudWidget) asked.get(1)[1]).render(fake(net.notaglitch.solarsim.api.client.ModCanvas.class, (m, a) -> {
            drawn.add(m + java.util.Arrays.toString(a));
            return null;
        }), 100, 10, 320, 80, 2);
        assertEquals("[drawRoundRect[100.0, 10.0, 420.0, 90.0, 12.0, -2146426832, true, 0.0], drawText[Hi, 108.0, 50.0, 28.0, -1, true]]", drawn.toString());
    }

    @Test public void screensAreRefusedWhereThereAreNone() {
        fails("This platform has no screens", () -> start(SCREENS));
        elsewhere = true;
        start(SCREENS); // a dedicated server: the players have them
        fails("There is already a screen", () -> start("screen a \"A\" (ui) {}\nscreen a \"B\" (ui) {}"));
        fails("name it", () -> start("screen a \"A\" {}"));
        fails("There is no screen b", () -> { ui = fake(net.notaglitch.solarsim.api.client.ModUi.class, (m, a) -> null); start("on started { screens.open(\"b\") }"); });
        fails("Not a color", () -> ScriptScreens.color("#12345G"));
    }

    @Test public void platformsSayWhatTheyLack() {
        assertEquals("true|false", run("print(supports(\"scripts\"))\nprint(supports(\"screens\"))"));
        assertEquals(List.of(), ModCapability.missing(List.of("scripts", "data"), ModPlatform.WII));
        assertEquals(List.of("scripts that need a fast processor"), ModCapability.missing(List.of("heavy_scripts"), ModPlatform.VITA));
        assertEquals(List.of(), ModCapability.missing(List.of("heavy_scripts"), ModPlatform.IOS));
        assertEquals(1, ModCapability.missing(List.of("telepathy"), ModPlatform.DESKTOP).size());
        for (ModCapability c : ModCapability.values()) assertTrue(c.on(ModPlatform.DESKTOP));
    }

    @Test public void randomNumbersFollowTheGalaxy() {
        String once = run("for i in range(5) { print(random(1, 6)) }");
        assertEquals(once, run("for i in range(5) { print(random(1, 6)) }"));
        for (String s : once.split("\\|")) assertTrue(Integer.parseInt(s) >= 1 && Integer.parseInt(s) <= 6);
    }
}
