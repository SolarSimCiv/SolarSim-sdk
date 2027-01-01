package net.notaglitch.solarsim.sandbox;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

/** Data the game would refuse is refused before it gets there, with the file and the reason. */
public class ModDataCheckTest {
    private static final String AGE = "{'id':'reeds','name':'Reeds','from':-9000,'to':0,'minutes':5,'goals':[{'type':'people','amount':5}]}";

    private static String mode(String home) { return "{'id':'river','name':'River','home':{'ages':['reeds']," + home + "}}"; }
    private static String mill(String map) { return "{'id':'mill','name':'Mill','costs':{'solarsim:structurals':5},'map':{'ground':['home']," + map + "}}"; }

    private static void refused(String path, String json, String why) {
        List<String> p = ModDataCheck.problems(Map.of(path, json.replace('\'', '"'), "data/ages/reeds.json", AGE.replace('\'', '"')), "river");
        assertEquals(path + " " + json + " " + p, 1, p.size());
        assertTrue(p.get(0) + " should have: " + why, p.get(0).startsWith(path + ": ") && p.get(0).contains(why));
    }

    private static void fine(String path, String json) {
        assertEquals(List.of(), ModDataCheck.problems(Map.of(path, json.replace('\'', '"'), "data/ages/reeds.json", AGE.replace('\'', '"')), "river"));
    }

    @Test public void mistakesNameTheirFile() {
        fine("data/buildings/mill.json", mill("'district':'industry','interior':'observatory'"));
        refused("data/buildings/mill.json", mill("'district':'casino'"), "casino");
        refused("data/buildings/mill.json", mill("'interior':'disco'"), "disco");
        refused("data/buildings/mill.json", mill("'interior':{'shapes':[{'disc':[0,0]}]}"), "disc");
        refused("data/buildings/mill.json", mill("'interior':{'shapes':[],'people':[{'x':900}]}"), "x");
        refused("data/buildings/mill.json", "{'id':'mill','name':'Mill','maxLevel':0}", "maxLevel");
        fine("data/gamemodes/river.json", mode("'zones':'reeds','family':{'heirsPerAge':3}"));
        refused("data/gamemodes/river.json", mode("'zones':'iron'"), "zones has to be one of the ages");
        refused("data/gamemodes/river.json", mode("'family':{'heirsPerAge':0}"), "heirsPerAge");
        refused("data/gamemodes/river.json", "{'id':'river','name':'River','home':{'ages':['reeds','iron']}}", "no age river:iron");
        refused("data/people/folk.json", "{'id':'folk','name':'Folk','kind':'ghost'}", "ghost");
        refused("data/species/folk.json", "{'id':'folk','name':'Folk','people':'folk'}", "no people river:folk");
        fine("data/species/folk.json", "{'id':'folk','name':'Folk','people':'other_mod:folk'}");
        refused("data/events/oar.json", "{'id':'oar','title':'Oar','body':'','spawn':{'on':'funeral'},'choices':[{'id':'a','label':'A'}]}", "funeral");
        refused("data/events/oar.json", "{'id':'oar','title':'Oar','body':'','spawn':{'conditions':[{'type':'cousins'}]},'choices':[{'id':'a','label':'A'}]}", "cousins");
        assertEquals("others' folders are left alone", List.of(), ModDataCheck.problems(Map.of("data/notes/x.json", "{", "data/x.json", "{"), "river"));
    }

    private static Map<String, Object> upload(String... files) throws Exception {
        var to = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(to)) {
            for (int i = 0; i < files.length; i += 2) {
                zip.putNextEntry(new ZipEntry(files[i]));
                zip.write(files[i + 1].replace('\'', '"').getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return ModCheck.check(to.toByteArray());
    }

    @Test public void theSiteRefusesThemToo() throws Exception {
        String about = "{'id':'river','name':'River','version':'1.0.0','apiVersion':'0.2.0','side':'universal','platforms':['desktop']}";
        assertEquals(true, upload("mod.json", about, "data/buildings/mill.json", mill("'district':'industry'"), "scripts/a.solar", "on day(e) { say(empire.cities.size) }").get("passed"));
        var no = upload("mod.json", about, "data/buildings/mill.json", mill("'district':'casino'"), "scripts/a.solar", "on day(e) {");
        assertEquals(false, no.get("passed"));
        assertEquals(no.toString(), 2, ((List<?>) no.get("reasons")).size());
        assertTrue(no.toString(), no.get("reasons").toString().contains("data/buildings/mill.json: ") && no.get("reasons").toString().contains("scripts/a.solar"));
    }
}
