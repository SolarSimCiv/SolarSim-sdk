package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.data.ModData;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class PersonDefTest {
    @Test
    public void parsesFullPersonDefWithAllShapeFormsAndRoundTripsModData() {
        String json = """
                {
                  "id": "mymod:sky_kin",
                  "name": "Sky Kin",
                  "kind": "animal",
                  "sub": "cat",
                  "body": {
                    "tallMin": 0.94,
                    "tallMax": 1.08,
                    "wideMin": 0.88,
                    "wideMax": 1.12,
                    "digitigrade": true,
                    "scaly": false,
                    "eggs": false,
                    "shoes": false,
                    "extraArms": false
                  },
                  "palettes": [
                    {
                      "skin": "#F0D8B8",
                      "belly": "#FFFFFF",
                      "mark": "#B06838",
                      "hair": "#9A5228",
                      "eye": "#4CB45C",
                      "glow": "#64F4FF"
                    }
                  ],
                  "clothes": {
                    "stone": {
                      "tops": ["bare", "one_shoulder"],
                      "bottoms": ["loincloth", "skirt"],
                      "extras": ["belt", "beads"],
                      "items": ["spear", "basket"],
                      "hats": ["none", "headband"],
                      "colors": ["#6A4630", "#8A6040"],
                      "trimColors": ["#E8B84C"]
                    }
                  },
                  "parts": [
                    {
                      "slot": "behind",
                      "replace": false,
                      "detail": "normal",
                      "sway": 4.5,
                      "shapes": [
                        { "disc": [-2.0, -10.0, 1.2], "color": "skin" },
                        { "oval": [0.0, -12.0, 1.5, 2.5], "color": "skin_shade", "alpha": 0.8 },
                        { "polygon": [-1.0, -14.0, 0.0, -17.0, 1.0, -14.0], "color": "mark" },
                        { "blob": [-2.0, -10.0, 0.0, -12.0, 2.0, -10.0, 0.0, -8.0], "color": "#4488FF" },
                        { "line": [-1.0, -10.0, 1.0, -10.0], "width": 0.35, "color": "trim" },
                        { "arc": [0.0, -15.0, 2.0, 1.0], "from": 20.0, "sweep": 140.0, "width": 0.2, "color": "ink" },
                        { "limb": [0.0, -10.0, 0.6, 2.0, -12.0, 0.3], "color": "hair_bright" },
                        { "glow": [0.0, -16.0, 2.0], "alpha": 0.4, "color": "glow", "unlit": true }
                      ]
                    }
                  ],
                  "named": [
                    {
                      "name": "Molly",
                      "oneIn": 30,
                      "look": "kind=1;sub=0;coat=6;molly=true;wide=1.1;tall=0.97;",
                      "palette": {
                        "skin": "#F8F5F0",
                        "mark": "#66656E",
                        "eye": "#A39448"
                      },
                      "extraParts": [
                        {
                          "slot": "head",
                          "replace": true,
                          "detail": "fine",
                          "shapes": [
                            { "disc": [0.0, -3.2, 0.5], "color": "#FFA0B8" }
                          ]
                        }
                      ]
                    }
                  ]
                }
                """;

        PersonDef def = RegistryJsonLoader.parsePerson(json, "mymod");
        assertEquals(ModId.of("mymod:sky_kin"), def.id());
        assertEquals("animal", def.kind());
        assertEquals("cat", def.sub());
        assertEquals(8, def.parts().get(0).shapes().size());
        assertTrue(def.parts().get(0).shapes().get(7).unlit());
        assertEquals(1, def.named().size());
        assertEquals("Molly", def.named().get(0).name());
        assertEquals(30, def.named().get(0).oneIn());

        ModData data = new ModData("mymod").person(def);
        String written = new String(data.files().get("data/people/sky_kin.json"), StandardCharsets.UTF_8);
        assertEquals(def, RegistryJsonLoader.parsePerson(written, "mymod"));
    }

    @Test
    public void speciesAndNativeDefsSupportOptionalPeopleId() {
        ModId peopleId = ModId.of("mymod:star_folk");
        SpeciesDef s = new SpeciesDef(
                ModId.of("mymod:star"),
                "Starborn",
                "Test species",
                0.2, 0.8, 0.4,
                Map.of("bio", 0.9),
                Map.of(),
                Map.of(),
                0xFF44CCFF,
                "terran",
                peopleId
        );
        NativeDef n = new NativeDef(
                ModId.of("mymod:velari"),
                "the Velari",
                ModId.of("solarsim:terrestrial"),
                2.0, 12.0, 10.0, 0.5, 4,
                peopleId
        );

        ModData data = new ModData("mymod").species(s).nativePeople(n);
        String sJson = new String(data.files().get("data/species/star.json"), StandardCharsets.UTF_8);
        String nJson = new String(data.files().get("data/natives/velari.json"), StandardCharsets.UTF_8);
        assertTrue(sJson.contains("\"people\": \"mymod:star_folk\""));
        assertTrue(nJson.contains("\"people\": \"mymod:star_folk\""));
        assertEquals(s, RegistryJsonLoader.parseSpecies(sJson, "mymod"));
        assertEquals(n, RegistryJsonLoader.parseNative(nJson, "mymod"));

        // Existing constructors without people remain valid and omit the field in JSON
        SpeciesDef legacySpecies = new SpeciesDef(
                ModId.of("mymod:legacy"), "Legacy", "", 0.5, 0.5, 0.5,
                Map.of(), Map.of(), Map.of(), 0xFFFFFFFF
        );
        assertNull(legacySpecies.people());
        assertEquals(legacySpecies, RegistryJsonLoader.parseSpecies(
                new String(new ModData("mymod").species(legacySpecies).files().get("data/species/legacy.json"), StandardCharsets.UTF_8),
                "mymod"
        ));
    }

    @Test
    public void rejectsInvalidKindSubSlotColorCoordsAndUnknownFields() {
        assertThrows(IllegalArgumentException.class, () ->
                RegistryJsonLoader.parsePerson("{\"id\":\"mymod:a\",\"name\":\"A\",\"kind\":\"dragon\"}", "mymod"));
        assertThrows(IllegalArgumentException.class, () ->
                RegistryJsonLoader.parsePerson("{\"id\":\"mymod:a\",\"name\":\"A\",\"kind\":\"avian\",\"sub\":\"cat\"}", "mymod"));
        assertThrows(IllegalArgumentException.class, () ->
                RegistryJsonLoader.parsePerson("{\"id\":\"mymod:a\",\"name\":\"A\",\"kind\":\"custom\",\"parts\":[{\"slot\":\"wings\",\"shapes\":[{\"disc\":[0,0,1]}]}]}", "mymod"));
        assertThrows(IllegalArgumentException.class, () ->
                RegistryJsonLoader.parsePerson("{\"id\":\"mymod:a\",\"name\":\"A\",\"kind\":\"custom\",\"parts\":[{\"slot\":\"head\",\"shapes\":[{\"disc\":[0,0,1],\"color\":\"neon_rainbow\"}]}]}", "mymod"));
        assertThrows(IllegalArgumentException.class, () ->
                RegistryJsonLoader.parsePerson("{\"id\":\"mymod:a\",\"name\":\"A\",\"kind\":\"custom\",\"parts\":[{\"slot\":\"head\",\"shapes\":[{\"disc\":[99,0,1]}]}]}", "mymod"));
        assertThrows(IllegalArgumentException.class, () ->
                RegistryJsonLoader.parsePerson("{\"id\":\"mymod:a\",\"name\":\"A\",\"kind\":\"custom\",\"bogus\":true}", "mymod"));
        assertThrows(IllegalArgumentException.class, () ->
                RegistryJsonLoader.parsePerson("{\"id\":\"mymod:a\",\"name\":\"A\",\"kind\":\"custom\",\"parts\":[{\"slot\":\"head\",\"shapes\":[{\"disc\":[0,0,1],\"oval\":[0,0,1,1]}]}]}", "mymod"));
        assertThrows(IllegalArgumentException.class, () ->
                RegistryJsonLoader.parsePerson("{\"id\":\"mymod:a\",\"name\":\"A\",\"kind\":\"custom\",\"named\":[{\"name\":\"Bad\",\"look\":\"bad;script=alert()\"}]}", "mymod"));
    }

    /** eight crowns of one people: only the largest counts for what one person draws */
    @Test
    public void eachPersonHasOneOfTheVariants() throws Exception {
        String json;
        try (var in = getClass().getResourceAsStream("/crystalline-crowns.json")) { json = new String(in.readAllBytes(), StandardCharsets.UTF_8); }
        PersonDef d = RegistryJsonLoader.parsePerson(json, "antimatter_frontier");
        assertEquals(1, d.variants().size());
        assertEquals("Crown", d.variants().get(0).name());
        assertEquals(8, d.variants().get(0).options().size());
        assertEquals(15, d.parts().stream().filter(p -> p.variant() != null).count());
        ModData data = new ModData("antimatter_frontier").person(d);
        String again = new String(data.files().values().iterator().next(), StandardCharsets.UTF_8);
        assertEquals(d, RegistryJsonLoader.parsePerson(again, "antimatter_frontier"));
    }

    @Test
    public void variantsAreChecked() {
        String[][] bad = {
                {"'variants':[{'id':'crown','name':'Crown','options':[{'id':'a','name':'A'}]}]", "2 to 32 options"},
                {"'variants':[{'id':'crown','name':'Crown','options':[{'id':'a','name':'A'},{'id':'a','name':'B'}]}]", "two options"},
                {"'variants':[{'id':'crown','name':'Crown','options':[{'id':'a','name':'A','weight':0},{'id':'b','name':'B','weight':0}]}]", "weight above 0"},
                {"'variants':[{'id':'Big Crown','name':'Crown','options':[{'id':'a','name':'A'},{'id':'b','name':'B'}]}]", "a-z, 0-9"},
                {"'variants':[{'id':'crown','name':'Crown','options':[{'id':'a','name':'A'},{'id':'b','name':'B'}]}],'parts':[{'slot':'head','variant':'crown.c','shapes':[{'disc':[0,0,1]}]}]", "crown.c"},
                {"'parts':[{'slot':'head','variant':'crown.a','shapes':[{'disc':[0,0,1]}]}]", "crown.a"},
                {"'named':[{'name':'Opal','extraParts':[{'slot':'head','variant':'crown.a','shapes':[{'disc':[0,0,1]}]}]}]", "extraParts"},
        };
        for (String[] b : bad) {
            var e = assertThrows(b[0], IllegalArgumentException.class, () ->
                    RegistryJsonLoader.parsePerson(("{'id':'mymod:a','name':'A','kind':'custom'," + b[0] + "}").replace('\'', '"'), "mymod"));
            assertTrue(e.getMessage(), e.getMessage().contains(b[1]));
        }
        PersonDef.Shape dot = new PersonDef.Shape(PersonDef.Shape.Form.DISC, List.of(0.0, -10.0, 1.0), 0.25, 0.0, 180.0, 1.0, "skin", false);
        List<PersonDef.Variant> two = List.of(new PersonDef.Variant("crown", "Crown", List.of(new PersonDef.Option("a", "A"), new PersonDef.Option("b", "B"))));
        PersonDef.Part all = new PersonDef.Part("torso", false, "always", 0, java.util.Collections.nCopies(64, dot));
        PersonDef.Part a = new PersonDef.Part("head", false, "always", 0, java.util.Collections.nCopies(64, dot), "crown.a");
        PersonDef.Part b = new PersonDef.Part("head", false, "always", 0, java.util.Collections.nCopies(64, dot), "crown.b");
        new PersonDef(ModId.of("mymod:fits"), "Fits", "custom", null, null, List.of(), Map.of(), List.of(all, a, b), List.of(), two);
        assertThrows(IllegalArgumentException.class, () -> new PersonDef(ModId.of("mymod:big"), "Big", "custom", null, null, List.of(), Map.of(),
                List.of(all, a, b, new PersonDef.Part("hat", false, "always", 0, List.of(dot), "crown.b")), List.of(), two));
        List<PersonDef.Option> many = new java.util.ArrayList<>();
        List<PersonDef.Part> parts = new java.util.ArrayList<>();
        for (int i = 0; i < 17; i++) {
            many.add(new PersonDef.Option("o" + i, "O" + i));
            parts.add(new PersonDef.Part("head", false, "always", 0, java.util.Collections.nCopies(64, dot), "crown.o" + i));
        }
        assertThrows("a file has a limit of its own", IllegalArgumentException.class, () -> new PersonDef(ModId.of("mymod:file"), "File", "custom", null, null, List.of(), Map.of(),
                parts, List.of(), List.of(new PersonDef.Variant("crown", "Crown", many))));
    }

    @Test
    public void enforcesShapeBudgetAcrossParts() {
        List<PersonDef.Shape> sixtyFour = java.util.Collections.nCopies(
                64,
                new PersonDef.Shape(PersonDef.Shape.Form.DISC, List.of(0.0, -10.0, 1.0), 0.25, 0.0, 180.0, 1.0, "skin", false)
        );
        PersonDef.Part p1 = new PersonDef.Part("behind", false, "always", 0.0, sixtyFour);
        PersonDef.Part p2 = new PersonDef.Part("torso", false, "always", 0.0, sixtyFour);
        PersonDef.Part p3 = new PersonDef.Part("head", false, "always", 0.0, List.of(sixtyFour.get(0)));
        assertThrows(IllegalArgumentException.class, () ->
                new PersonDef(ModId.of("mymod:huge"), "Huge", "custom", null, null, List.of(), Map.of(), List.of(p1, p2, p3), List.of()));
    }
}
