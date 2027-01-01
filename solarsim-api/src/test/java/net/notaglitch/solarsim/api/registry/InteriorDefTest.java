package net.notaglitch.solarsim.api.registry;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;
import org.junit.Test;

public class InteriorDefTest {
    private static MapRules map(String rest) {
        return RegistryJsonLoader.parseMapRules(net.notaglitch.solarsim.api.json.ModJson.parseObject("{\"map\": {\"shape\": \"dome\"" + rest + "}}"), "mymod");
    }

    private static void refused(String rest, String why) {
        try {
            map(", \"interior\": " + rest);
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(why));
            return;
        }
        fail(rest + " was taken");
    }

    @Test public void namesAndOwnRooms() {
        assertNull(map("").interior());
        for (String room : InteriorDef.ROOMS) assertEquals(room, map(", \"interior\": \"" + room + "\"").interior().rooms());
        InteriorDef own = map(", \"interior\": {\"rooms\": \"library\", \"wall\": \"#8C7A5C\", \"shapes\": [{\"polygon\": [-10,0,0,-20,10,0], \"color\": \"#B8A47C\"}],"
                + " \"front\": [{\"line\": [-5,-4,5,-4], \"color\": \"metal\"}], \"people\": [{\"x\": -20, \"as\": \"worker\", \"item\": \"book\"}, {\"x\": 18, \"left\": true}]}").interior();
        assertTrue(own.own());
        assertEquals("library", own.rooms());
        assertEquals(0xFF8C7A5C, own.wall());
        assertEquals(1, own.front().size());
        assertEquals("worker", own.people().get(0).as());
        assertEquals("visitor", own.people().get(1).as());
        assertTrue(own.people().get(1).left());
    }

    @Test public void mistakesAreExplained() {
        refused("\"kitchen\"", "Unknown interior kitchen");
        refused("{}", "needs rooms or shapes");
        refused("{\"rooms\": \"home\", \"wall\": \"#FFFFFF\"}", "shapes of its own");
        refused("{\"shapes\": [{\"disc\": [0,-5,2]}]}", "belongs to a body");
        refused("{\"shapes\": [{\"disc\": [0,-5,99], \"color\": \"#FFFFFF\"}]}", "99");
        refused("{\"shapes\": [{\"disc\": [0,-5,2], \"color\": \"#FFFFFF\"}], \"people\": [{\"x\": 50}]}", "x");
        refused("{\"shapes\": [{\"disc\": [0,-5,2], \"color\": \"#FFFFFF\"}], \"people\": [{\"x\": 5, \"as\": \"king\"}]}", "Unknown role king");
        try {
            map(", \"settlement\": true, \"interior\": \"home\"");
            fail();
        } catch (IllegalArgumentException e) { assertTrue(e.getMessage().contains("settlement")); }
    }

    @Test public void districtsAndZones() {
        assertNull(map("").district());
        for (String d : MapRules.DISTRICTS) assertEquals(d, map(", \"district\": \"" + d + "\"").district());
        for (String[] bad : new String[][]{{", \"district\": \"harbour\"", "Unknown district harbour"}, {", \"settlement\": true, \"district\": \"homes\"", "stands in none"}})
            assertTrue(assertThrows(IllegalArgumentException.class, () -> map(bad[0])).getMessage().contains(bad[1]));
        String mode = "{\"id\": \"m\", \"home\": {\"ages\": [\"one\", \"two\"]%s}}";
        assertNull(RegistryJsonLoader.parseGameMode(String.format(mode, ""), "mymod").home().zones());
        assertEquals("mymod:two", RegistryJsonLoader.parseGameMode(String.format(mode, ", \"zones\": \"two\""), "mymod").home().zones().toString());
        assertTrue(assertThrows(IllegalArgumentException.class, () -> RegistryJsonLoader.parseGameMode(String.format(mode, ", \"zones\": \"three\""), "mymod")).getMessage().contains("one of the ages"));
    }

    @Test public void families() {
        String mode = "{\"id\": \"m\", \"home\": {\"ages\": [\"one\"]%s}}";
        assertNull(RegistryJsonLoader.parseGameMode(String.format(mode, ""), "mymod").home().family());
        assertEquals(5, RegistryJsonLoader.parseGameMode(String.format(mode, ", \"family\": {}"), "mymod").home().family().heirs());
        GameModeDef d = RegistryJsonLoader.parseGameMode(String.format(mode, ", \"family\": {\"heirsPerAge\": 3, \"names\": {\"land\": [\"Aru\"], \"mymod:moles\": [\"Digger\"]}}"), "mymod");
        assertEquals(java.util.List.of("Digger"), d.home().family().names().get("mymod:moles"));
        String told = new String(new net.notaglitch.solarsim.api.data.ModData("mymod").gameMode(d).files().values().iterator().next(), java.nio.charset.StandardCharsets.UTF_8);
        assertEquals(d.home().family(), RegistryJsonLoader.parseGameMode(told, "mymod").home().family());
        for (String[] bad : new String[][]{{"\"heirsPerAge\": 0", "heirs"}, {"\"names\": {\"sky\": [\"A\"]}", "ocean, land or rock"}, {"\"names\": {\"land\": [\"\"]}", "24"}, {"\"house\": 1", "house"}}) {
            String why = assertThrows(IllegalArgumentException.class, () -> RegistryJsonLoader.parseGameMode(String.format(mode, ", \"family\": {" + bad[0] + "}"), "mymod")).getMessage();
            assertTrue(why, why.contains(bad[1]));
        }
        assertEquals("heir", new RandomEventDef.Spawn("heir", 1, 0, null, 0).on());
        for (String e : new String[]{"heir", "suitor", "wedding", "change_heir", "succession"}) assertEquals(e, new Effect(e, null, 0, null, null).type());
    }

    /** a mod built against an earlier version calls this constructor */
    @Test public void theOldConstructorStays() throws Exception {
        assertNotNull(MapRules.class.getConstructor(Set.class, boolean.class, String.class, int.class, double.class, String.class, double.class, String.class,
                net.notaglitch.solarsim.api.ModId.class, net.notaglitch.solarsim.api.ModId.class, double.class, Map.class, Map.class));
        assertNull(new MapRules(null, false, null, 0, 2, null, 1, null, null, null, 0, null, null).interior());
    }
}
