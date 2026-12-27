package net.notaglitch.solarsim.api;

import net.notaglitch.solarsim.api.json.ModJson;
import net.notaglitch.solarsim.api.registry.*;
import net.notaglitch.solarsim.api.registry.RegistryJsonLoader;
import net.notaglitch.solarsim.api.registry.ResourceTypeDef;
import net.notaglitch.solarsim.api.registry.RuleDef;
import net.notaglitch.solarsim.api.registry.SpeciesDef;
import net.notaglitch.solarsim.api.registry.TechDef;
import net.notaglitch.solarsim.api.registry.VanillaIds;
import net.notaglitch.solarsim.api.sim.ModifierKey;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ApiCoreTest {

    @Test
    public void gameModesAreReadStrictly() {
        var d = RegistryJsonLoader.parseGameMode("""
                {"id":"stand","name":"Last stand","setup":{"stars":80,"seed":5,"rivals":false,"species":"terrestrial"},
                 "start":{"resources":{"solarsim:credits":100,"ore":3},"techs":["solarsim:ion_drives"],"worlds":[{"jumps":2,"population":40,"mine":1,"spaceport":true}],"warships":3},
                 "rules":{"modifiers":{"credits_income_mult":2},"off":["war"],"lockedTechs":["solarsim:ion_drives"],"only":["raid"]},
                 "victory":[{"type":"day","amount":50},{"type":"tech","target":"solarsim:ion_drives"}],"defeat":[{"type":"home_lost"}]}""", "my_mod");
        assertEquals("my_mod:stand", d.id().toString());
        assertEquals(80, (int) d.setup().stars());
        assertNull("left to the player", d.setup().habitable());
        assertEquals("solarsim:terrestrial", d.setup().speciesId().toString());
        assertEquals(3, d.start().resources().get(ModId.of("my_mod:ore")), 0);
        assertEquals(2, d.start().worlds().get(0).jumps());
        assertEquals(List.of(ModId.of("my_mod:raid")), List.copyOf(d.rules().only()));
        assertEquals(2, d.victory().size());
        for (String bad : new String[]{"{\"id\":\"a\",\"startt\":{}}", "{\"id\":\"a\",\"setup\":{\"stars\":5}}", "{\"id\":\"a\",\"rules\":{\"off\":[\"gravity\"]}}",
                "{\"id\":\"a\",\"rules\":{\"modifiers\":{\"LUCK\":2}}}", "{\"id\":\"a\",\"victory\":[{\"type\":\"luck\"}]}", "{\"id\":\"a\",\"victory\":[{\"type\":\"tech\"}]}", "{}"})
            try { RegistryJsonLoader.parseGameMode(bad, "my_mod"); fail(bad); } catch (IllegalArgumentException expected) { }
    }

    @Test
    public void forceFieldsAndChanceKeepToTheirLimits() {
        new net.notaglitch.solarsim.api.sim.ForceField(ModId.of("my_mod:f"), 1, null, 0, 0, -5, 2, 100);
        for (double[] bad : new double[][]{{Double.NaN, 0, 100}, {1, 3, 100}, {1, -1, 100}, {1, 0, 0}})
            try { new net.notaglitch.solarsim.api.sim.ForceField(ModId.of("my_mod:f"), 1, null, 0, 0, bad[0], bad[1], bad[2]); fail(); } catch (IllegalArgumentException expected) { }
        for (long n : new long[]{0, -1, Long.MIN_VALUE, Long.MAX_VALUE}) {
            net.notaglitch.solarsim.api.sim.SimRandom r = () -> n;
            assertTrue(r.nextDouble() >= 0 && r.nextDouble() < 1);
            assertTrue(r.nextInt(6) >= 0 && r.nextInt(6) < 6);
            assertFalse(r.chance(0));
            assertTrue(r.chance(1));
        }
    }

    @Test
    public void modIdValidation() {
        ModId id = ModId.of("example:antimatter_drive");
        assertEquals("example", id.namespace());
        assertEquals("antimatter_drive", id.path());
        assertEquals("example:antimatter_drive", id.toString());
        assertTrue(ModId.isValid("solarsim:credits"));
        assertFalse(ModId.isValid("BadCaps:test"));
        assertFalse(ModId.isValid("ns:../escape"));
        assertFalse(ModId.isValid("missing_colon"));
    }

    @Test
    public void manifestRoundTrip() {
        ModManifest m = new ModManifest(
                "example_mod", "Example Mod", "1.2.0", "0.1.0", ModSide.UNIVERSAL,
                "Test mod", List.of("NotAGlitch"), "com.example.Main",
                null, null, List.of("com.example"),
                List.of(new ModDependency("other_mod", ">=1.0.0 <2.0.0", false)),
                "https://example.com/mod.ssmod", List.of()
        );
        ModManifest parsed = ModManifest.fromJson(m.toJson());
        assertEquals("example_mod", parsed.id());
        assertEquals(ModSide.UNIVERSAL, parsed.side());
        assertEquals("com.example.Main", parsed.entrypointFor(true));
        assertTrue(parsed.dependencies().get(0).matches("1.5.2"));
        assertFalse(parsed.dependencies().get(0).matches("2.0.0"));
        assertEquals("0.8.8c8.6", parsed.minGameVersion());
        assertEquals(78, ModContext.MIN_PROTOCOL_VERSION);
        assertEquals(List.of(ModPlatform.ANDROID, ModPlatform.DESKTOP, ModPlatform.SERVER), parsed.platforms());
        assertTrue(parsed.supportsAndroid() && parsed.supportsDesktop() && parsed.supportsServer());

        // Explicit platform subset (e.g. Desktop-only)
        ModManifest desktopOnly = ModManifest.fromJson("""
                {
                  "id": "desk_only",
                  "name": "Desktop Only",
                  "version": "1.0.0",
                  "side": "client",
                  "platforms": ["desktop"]
                }
                """);
        assertEquals(List.of(ModPlatform.DESKTOP), desktopOnly.platforms());
        assertTrue(desktopOnly.supportsDesktop());
        assertFalse(desktopOnly.supportsAndroid());
        assertFalse(desktopOnly.supportsServer());

        // Side default when platforms is omitted
        ModManifest serverDefault = ModManifest.fromJson("""
                {"id":"srv_def","name":"Server Default","version":"1.0.0","side":"server"}
                """);
        assertEquals(List.of(ModPlatform.SERVER), serverDefault.platforms());

        // All 8 granular platforms (including consoles & Apple)
        ModManifest allEight = ModManifest.fromJson("""
                {
                  "id": "all_eight",
                  "name": "All Eight",
                  "version": "1.0.0",
                  "platforms": ["android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"]
                }
                """);
        assertEquals(ModPlatform.allPlatforms(), allEight.platforms());
        assertTrue(allEight.supportsIos() && allEight.supportsTvos() && allEight.supportsXbox()
                && allEight.supportsVita() && allEight.supportsWii() && allEight.supportsAnyConsoleOrApple());
        assertFalse(ModPlatform.WII.supportsJavaBytecode());
        assertTrue(ModPlatform.WII.isConsoleOrApple());
        assertTrue(ModPlatform.DESKTOP.supportsJavaBytecode());

        // Invalid platform rejected
        assertThrows(IllegalArgumentException.class, () -> ModManifest.fromJson("""
                {"id":"bad_plat","name":"Bad","version":"1.0.0","platforms":["ps2"]}
                """));
    }

    @Test
    public void registryJsonParsing() {
        ResourceTypeDef res = RegistryJsonLoader.parseResource("""
                {
                  "id": "antimatter",
                  "name": "Antimatter",
                  "shortCode": "AM",
                  "color": "#FFE040FB",
                  "startingAmount": 5.0,
                  "hudVisible": true
                }
                """, "example");
        assertEquals(ModId.of("example:antimatter"), res.id());
        assertEquals(0xFFE040FB, res.argbColor());

        TechDef tech = RegistryJsonLoader.parseTech("""
                {
                  "id": "am_drives",
                  "name": "Antimatter Drives",
                  "era": 2,
                  "scienceCost": 120,
                  "prerequisites": ["solarsim:credits"],
                  "modifiers": {"CRAFT_SPEED_MULT": 1.35},
                  "unlocksCraft": ["am_cruiser"]
                }
                """, "example");
        assertEquals(1.35, tech.modifiers().get(ModifierKey.CRAFT_SPEED_MULT), 0.001);
        assertEquals(List.of(ModId.of("example:am_cruiser")), tech.unlocksCraft());

        CraftDef craft = RegistryJsonLoader.parseCraft("""
                {
                  "id": "am_cruiser",
                  "name": "Antimatter Cruiser",
                  "costs": {"solarsim:structurals": 50, "antimatter": 10},
                  "requiredTech": "am_drives",
                  "hull": 250,
                  "speed": 2.4
                }
                """, "example");
        assertEquals(10.0, craft.buildCosts().get(ModId.of("example:antimatter")), 0.001);

        SpeciesDef sp = RegistryJsonLoader.parseSpecies("""
                {
                  "id": "crystalline",
                  "name": "Crystalline",
                  "zoneFit": {"ocean": 0.1, "land": 0.6, "rock": 1.0},
                  "accentColor": "#FF00E5FF"
                }
                """, "example");
        assertEquals(1.0, sp.rockFit(), 0.001);
        assertEquals("a living world unless it says otherwise", "bio", sp.homeworld());
        assertEquals("rocky", RegistryJsonLoader.parseSpecies("{\"id\":\"golem\",\"homeworld\":\"rocky\"}", "example").homeworld());
        for (String no : List.of("gas", "comet", "Rocky"))
            assertThrows(IllegalArgumentException.class, () -> RegistryJsonLoader.parseSpecies("{\"id\":\"golem\",\"homeworld\":\"" + no + "\"}", "example"));
        assertEquals(VanillaIds.RES_CREDITS, VanillaIds.resourceByIndex(0));

        ResearchGalaxyDef own = RegistryJsonLoader.parseResearchGalaxy("{\"id\":\"frontier\",\"color\":\"#46D9FF\"}", "example");
        assertEquals("frontier", own.name());
        assertEquals(0xFF46D9FF, own.color());
        assertThrows(IllegalArgumentException.class, () -> RegistryJsonLoader.parseResearchGalaxy("{\"id\":\"frontier\",\"colour\":\"#46D9FF\"}", "example"));
        assertNull(RegistryJsonLoader.parseResource("{\"id\":\"ore\"}", "example").requiredTech());
        assertEquals(ModId.of("example:mining"), RegistryJsonLoader.parseResource("{\"id\":\"ore\",\"requiredTech\":\"mining\"}", "example").requiredTech());

        RuleDef rule = RegistryJsonLoader.parseRule("""
                {
                  "id": "stipend",
                  "name": "Periodic Stipend",
                  "trigger": "day_elapsed",
                  "condition": { "everyDays": 10, "minDay": 10 },
                  "actions": [
                    { "type": "add_resource", "targetId": "antimatter", "amount": 2.5 },
                    { "type": "toast", "message": "Stipend received" }
                  ]
                }
                """, "example");
        assertEquals(ModId.of("example:stipend"), rule.id());
        assertEquals("day_elapsed", rule.trigger());
        assertEquals(10, rule.condition().everyDays());
        assertEquals(2, rule.actions().size());
        assertEquals(ModId.of("example:antimatter"), rule.actions().get(0).targetId());
        assertEquals(2.5, rule.actions().get(0).amount(), 0.001);
        assertThrows(IllegalArgumentException.class, () -> RegistryJsonLoader.parseRule("""
                {"id":"bad","trigger":"not_a_trigger","actions":[]}
                """, "example"));
    }

    @Test
    public void worldsRolesCivilizationsAndQuests() {
        WorldGenDef w = RegistryJsonLoader.parseWorldGen("""
                {"id":"cold","stars":{"red_dwarf":3},"planets":{"min":1,"max":4},"resources":{"food":0.5},
                 "systems":[{"name":"Cradle","star":"sun_like","worlds":["rocky",{"type":"bio","moons":1}]}]}
                """, "example");
        assertEquals(ModId.of("example:cold"), w.id());
        assertEquals(1, w.moons(), 0);
        assertEquals(0.5, w.resources().get(VanillaIds.RES_FOOD), 0);
        assertEquals("anywhere", w.systems().get(0).where());
        assertEquals(w.systems().get(0).worlds(), RegistryJsonLoader.parseWorlds(RegistryJsonLoader.worldsJson(w.systems().get(0).worlds())));
        assertThrows(IllegalArgumentException.class, () -> RegistryJsonLoader.parseWorldGen("{\"id\":\"a\",\"worlds\":{\"bio\":2}}", "example"));

        RoleDef r = RegistryJsonLoader.parseRole("{\"id\":\"raider\",\"species\":[\"robotic\"],\"policy\":{\"fleet\":3}}", "example");
        assertEquals(3, r.policy("fleet"), 0);
        assertEquals(-60, r.policy("warAttitude"), 0);
        assertEquals(VanillaIds.SP_ROBOTIC, r.species().get(0));

        CivilizationDef c = RegistryJsonLoader.parseCivilization("{\"id\":\"velari\",\"name\":\"Velari\",\"species\":\"aquatic\",\"role\":\"raider\",\"start\":{\"attitude\":0}}", "example");
        assertEquals(r.id(), c.role());
        assertEquals(0.0, c.start().attitude(), 0);
        assertEquals(1, c.spawn().chance(), 0);

        NativeDef n = RegistryJsonLoader.parseNative("{\"id\":\"shardfolk\",\"name\":\"Shardfolk\",\"species\":\"example:crystalline\",\"age\":\"iron\"}", "example");
        assertEquals(3.0, n.age(), 0);
        assertNull(n.attitude());
        assertEquals(ModId.of("example:crystalline"), n.speciesId());
        assertThrows(IllegalArgumentException.class, () -> RegistryJsonLoader.parseNative("{\"id\":\"a\",\"name\":\"A\",\"species\":\"aquatic\",\"age\":\"space\"}", "example"));

        QuestDef q = RegistryJsonLoader.parseQuest("""
                {"id":"signal","stages":[{"goals":[{"type":"warships","amount":5}],"days":30},
                 {"id":"end","choices":[{"label":"Go","effects":[{"type":"modifier","key":"science_rate_mult","amount":2}]}]}]}
                """, "example");
        assertEquals("end", q.after(q.stages().get(0)));
        assertEquals(QuestDef.DONE, q.after(q.stages().get(1)));
        assertEquals("SCIENCE_RATE_MULT", q.stages().get(1).choices().get(0).effects().get(0).key());

        RandomEventDef old = RegistryJsonLoader.parseRandomEvent("{\"id\":\"e\",\"title\":\"E\",\"choices\":[]}", "example");
        assertNull("events without a spawn are as they were", old.spawn());
    }

    @Test
    public void jsonRoundTrip() {
        Map<String, Object> obj = ModJson.parseObject("{\"a\":1,\"b\":[true,\"hi\\n\",null]}");
        String out = ModJson.stringify(obj);
        Map<String, Object> back = ModJson.parseObject(out);
        assertEquals(1, ModJson.getInt(back, "a", 0));
        assertEquals(3, ModJson.getArray(back, "b").size());
    }
}
