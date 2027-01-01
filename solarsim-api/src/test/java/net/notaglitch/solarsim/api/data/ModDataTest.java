package net.notaglitch.solarsim.api.data;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.asset.VisualDef;
import net.notaglitch.solarsim.api.json.ModJson;
import net.notaglitch.solarsim.api.registry.*;
import net.notaglitch.solarsim.api.sim.ModifierKey;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModDataTest {
    /** everything filled in: each is read back and compared as it is added */
    @Test public void everythingComesBackAsItWas() {
        ModData d = new ModData("gen");
        ModId a = d.id("a"), ore = ModId.of("solarsim:credits");
        var cond = List.of(new GameModeDef.Condition("day", 5, null), new GameModeDef.Condition("tech", 0, a));
        var fx = List.of(new Effect("resource", ore, -5.5, null, "gone"), new Effect("modifier", null, 1.5, ModifierKey.values()[0].name(), ""), new Effect("message", null, 0, null, "hi"));
        d.resource(new ResourceTypeDef(a, "A", "AA", 0x01020304, "i.png", 1.25, 2, false, 3));
        d.resource(new ResourceTypeDef(d.id("late"), "L", "L", 0, null, 0, 1, true, 0.5, a));
        d.researchGalaxy(new ResearchGalaxyDef(a, "A", 0x112233));
        d.tech(new TechDef(a, "A", "about \"x\"\n", 3, 12.5, List.of(ore), Map.of(ModifierKey.values()[0], 1.1, ModifierKey.values()[1], 2.0), List.of(a), "i.png"));
        d.craft(new CraftDef(a, "A", "b", Map.of(ore, 5.0, a, 1.0), Map.of(ore, 0.1), a, 10, 2, true, Map.of(a, 3.0), null));
        d.species(new SpeciesDef(a, "A", "b", 0.1, 0.2, 0.3, Map.of("ice", 0.5), Map.of(ModifierKey.values()[2], 0.9), Map.of(ore, "Shells"), 0xFF00FF00, "ice"));
        d.species(new SpeciesDef(d.id("plain"), "P", "", 1, 1, 1, null, null, null, 0));
        d.event(new RandomEventDef(a, "A", "b", 2, 4, List.of(new RandomEventDef.EventChoiceDef("c", "L", "o", Map.of(ore, 4.0), a, fx), new RandomEventDef.EventChoiceDef("d", "M", "", null, null, List.of(new Effect("tech_hint", null, 0.3, null, ""), new Effect("meet_tribe", null, 0, null, "")), a)), new RandomEventDef.Spawn("day", 0.1, 9, cond, 3)));
        d.event(new RandomEventDef(d.id("plain"), "A", "", 1, 0, List.of()));
        d.lore(new LoreDef(a, "C", "T", "B"));
        d.rule(new RuleDef(a, "A", "day_elapsed", new RuleDef.Condition(2, 3, a, a, "solarsim:aquatic"), List.of(new RuleDef.Action("add_resource", ore, 4, null, "m"))));
        d.gameMode(new GameModeDef(a, "A", "b", new GameModeDef.Setup(100, 0, 0, 1, 2, 5L, false, true, VanillaIds.SP_AQUATIC, a),
                new GameModeDef.Start(Map.of(ore, 0.0), List.of(a), List.of(new GameModeDef.World(2, 3, 1, 0, true)), 4),
                new GameModeDef.Rules(Map.of(ModifierKey.values()[0].name(), 2.0), Set.of("war", "pirates"), List.of(a), List.of(a), true), cond, cond));
        d.gameMode(new GameModeDef(d.id("plain"), "P", null, null, null, null, null, null));
        d.worldGen(new WorldGenDef(a, "A", "b", Map.of("pulsar", 2.0), Map.of("terran", 1.0, "ice", 0.0), new WorldGenDef.Range(0, 5), 0, Map.of(ore, 2.0),
                List.of(new WorldGenDef.Place("Sol", "sun_like", "core", 2, 0.5, List.of(new WorldGenDef.World("ice"), new WorldGenDef.World("X", "gas", 50, 300, true, 2, Map.of(ore, 3.0))))), List.of("Foo", "Bar")));
        d.role(new RoleDef(a, "A", "b", List.of(VanillaIds.SP_ROBOTIC), 0, Map.of("reach", -3.0, "treaties", 0.0), Map.of("ice", 0.0)));
        d.civilization(new CivilizationDef(a, "Velari", "Concord", VanillaIds.SP_AQUATIC, 0xFF112233, a, new CivilizationDef.Start(5, 2, 3, 0.0), new CivilizationDef.Spawn(0, 5, 100, 4, true)));
        d.quest(new QuestDef(a, "A", new QuestDef.Start(-1, 0.5, cond, List.of(a), 9), List.of(
                new QuestDef.Stage("one", "t", cond, null, 5, fx, fx, "two", fx, "done"),
                new QuestDef.Stage("two", "", null, List.of(new QuestDef.Choice("L", fx, "failed"), new QuestDef.Choice("M", null, null)), 0, null, null, null, null, null))));
        d.script("a/b", "on day(e) { print(e.day) }").texts("de", Map.of("k", "ö"));
        d.nativePeople(new NativeDef(a, "Shardfolk", VanillaIds.SP_ROBOTIC, 2.0, 5, -10.0, 0.5, 20));
        d.age(new AgeDef(a, "A", "b", -9000, 500.5, 12, cond, 0x112233, 0x445566));
        d.age(new AgeDef(d.id("plain"), "P", null, 0, 1, 1, null, 0, 0));
        d.tech(new TechDef(d.id("early"), "E", "", 0, 5, List.of(), Map.of(), List.of(), null, a, Map.of("food", 0.1, "housing", 10.0)));
        d.choice(new ChoiceDef(a, "government", "A", "b", a, d.id("plain"), a, Map.of("stability", -4.0), Map.of(ModifierKey.values()[0], 1.05)));
        d.choice(new ChoiceDef(d.id("plain"), "belief", "P", null, null, null, null, null, null));
        var art = List.of(new VisualDef.IconShape(VisualDef.IconShape.Form.RING, List.of(0.1, -0.2), 0.5, 0.1, -90, 90, 2, 0x80112233),
                new VisualDef.IconShape(VisualDef.IconShape.Form.POLYGON, List.of(0.0, 0.0, 1.0, 0.0, 0.0, 1.0), 0, 0.06, 0, 360, 2, 0xFF112233));
        d.atlas(new AtlasDef(a, "A", "custom", List.of(
                new AtlasDef.Part("One", a, List.of(a), 1, 2, "cave", 3, "custom", List.of(-1.0, -1.0, 1.0, -1.0, 0.0, 1.0), 4, 5, "stepped", 6, true, art),
                new AtlasDef.Part(null, null, null, 0, 0, null, 0, null, null, 0, 0, null, 0, false, null)), Map.of(a, new AtlasDef.Place(1.5, -2))));
        d.gameMode(new GameModeDef(d.id("dawn"), "D", null, null, null, null, null, null, new GameModeDef.Home(List.of(a, d.id("plain")), 4, 45, 22, a, 2, 5,
                List.of("Kesh", "Tolmar"), Map.of("ocean", Map.of("stage1", "Reef camp"), "solarsim:aquatic", Map.of("gen:fire", "Warm Vents")), 3, List.of("Anu", "Reed People"), d.id("plain"), new GameModeDef.Family(4, Map.of("land", List.of("Aru"))))));
        d.checkScripts();
        assertEquals(27, d.files().size());
        assertTrue(d.files().containsKey("data/techs/a.json"));
    }

    @Test public void refusesWhatCantBeUsed() {
        ModData d = new ModData("gen").file("a/b.txt", "x");
        for (String bad : new String[]{"a/b.txt", "../x", "/x", "a//b", "C:/x", "a\\b", ""})
            assertThrows(bad, IllegalArgumentException.class, () -> d.file(bad, "y"));
        assertThrows("an age that ends before it begins", IllegalArgumentException.class, () -> new AgeDef(d.id("t"), "T", "", 5, 5, 1, null, 0, 0));
        assertThrows("too much for the space ages", IllegalArgumentException.class, () -> new ChoiceDef(d.id("t"), "g", "T", "", null, null, null, null, Map.of(ModifierKey.values()[0], 1.2)));
        assertThrows("no such part of life", IllegalArgumentException.class, () -> new ChoiceDef(d.id("t"), "g", "T", "", null, null, null, Map.of("luck", 1.0), null));
        assertThrows("nothing a new player could choose", IllegalArgumentException.class, () -> new RandomEventDef(d.id("t"), "T", "", 1, 0, List.of(new RandomEventDef.EventChoiceDef("c", "L", "", null, null, null, d.id("fire")))));
        assertThrows("free technology is the effect tech", IllegalArgumentException.class, () -> new Effect("tech_hint", null, 1, null, ""));
        assertThrows("no parts", IllegalArgumentException.class, () -> new AtlasDef(d.id("t"), "T", "rings", List.of(), null));
        assertThrows("no such layout", IllegalArgumentException.class, () -> RegistryJsonLoader.parseAtlas("{\"id\":\"t\",\"layout\":\"spiral\",\"parts\":[{}]}", "gen"));
        assertThrows("no such ground", IllegalArgumentException.class, () -> RegistryJsonLoader.parseMapRules(Map.of("map", Map.of("ground", List.of("sea"))), "gen"));
        assertThrows(IllegalArgumentException.class, () -> d.tech(new TechDef(d.id("t"), "T", "", 0, Double.NaN, null, null, null, null)));
    }

    private static Map<String, Object> schema(String name, String... to) throws Exception {
        Map<String, Object> o = ModJson.parseObject(Files.readString(Path.of("../solarsim-intellij-plugin/src/main/resources/schemas/" + name + ".schema.json")));
        for (String k : to) o = ModJson.getObject(o, k);
        return o;
    }

    private static void offers(java.util.Collection<String> all, Map<String, Object> field) {
        assertEquals(new java.util.TreeSet<>(all), new java.util.TreeSet<>(ModJson.getStringList(field, "enum")));
    }

    /** what the editor offers is what the game takes */
    @Test public void theEditorKnowsTheSameWords() throws Exception {
        String[] part = {"properties", "parts", "items", "properties"};
        offers(AtlasDef.LAYOUTS, schema("atlas", "properties", "layout"));
        offers(AtlasDef.PATTERNS, ModJson.getObject(schema("atlas", part), "pattern"));
        offers(AtlasDef.SHAPES, ModJson.getObject(schema("atlas", part), "shape"));
        offers(AtlasDef.LINES, ModJson.getObject(schema("atlas", part), "line"));
        offers(MapRules.GROUNDS, schema("building", "properties", "map", "properties", "ground", "items"));
        offers(MapRules.DEPOSITS, schema("building", "properties", "map", "properties", "needs"));
        offers(MapRules.DISTRICTS, schema("building", "properties", "map", "properties", "district"));
        offers(MapRules.SHAPES, schema("building", "properties", "map", "properties", "shape"));
        offers(GameModeDef.CONDITIONS, schema("age", "properties", "goals", "items", "properties", "type"));
        offers(GameModeDef.CONDITIONS, schema("gamemode", "properties", "victory", "items", "properties", "type"));
        offers(GameModeDef.SWITCHES, schema("gamemode", "properties", "rules", "properties", "off", "items"));
        offers(Effect.types(), schema("event", "properties", "choices", "items", "properties", "effects", "items", "properties", "type"));
        for (String key : schema("gamemode", "properties", "setup", "properties").keySet()) // refused by name if the game doesn't know it
            try {
                RegistryJsonLoader.parseGameMode("{\"id\":\"m\",\"setup\":{\"" + key + "\":null}}", "gen");
            } catch (IllegalArgumentException e) {
                assertFalse(e.getMessage(), e.getMessage().startsWith("Unknown"));
            }
    }
}
