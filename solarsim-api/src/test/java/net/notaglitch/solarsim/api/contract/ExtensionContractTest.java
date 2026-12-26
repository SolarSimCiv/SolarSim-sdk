package net.notaglitch.solarsim.api.contract;

import net.notaglitch.solarsim.api.*;
import net.notaglitch.solarsim.api.json.ModJson;
import net.notaglitch.solarsim.api.registry.Registry;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ExtensionContractTest {
    private static ApiCompatibility.Version v(String s) { return ApiCompatibility.Version.parse(s); }

    @Test public void compatibleVersionsAndLegacyDefaults() {
        assertTrue(ApiCompatibility.supports(v("0.1.5"), v("0.1.0")));
        assertFalse(ApiCompatibility.supports(v("0.2.0"), v("0.1.0")));
        assertFalse(ApiCompatibility.supports(v("0.1.0"), v("0.1.1")));
        assertTrue(ApiCompatibility.supports(v("1.3.0"), v("1.0.2")));
        assertFalse(ApiCompatibility.supports(v("2.0.0"), v("1.9.0")));
        assertThrows(IllegalArgumentException.class, () -> v("0.1.0-0.8.8c8.6"));
        assertThrows(IllegalArgumentException.class, () -> v("0.01.0"));
        assertTrue(ApiCompatibility.compareGameVersions("0.8.8c8.10", "0.8.8c8.9") > 0);
        assertTrue(ApiCompatibility.compareGameVersions("0.8.8c8.1-4", "0.8.8c8.1") > 0);
        String[] inOrder = {"0.8.8c8.6", "0.8.8c8.6-1", "0.8.8c8.7-snapshot1", "0.8.8c8.7-snapshot2", "0.8.8c8.7-snapshot10", "0.8.8c8.7"};
        for (int i = 1; i < inOrder.length; i++) assertTrue(inOrder[i], ApiCompatibility.compareGameVersions(inOrder[i - 1], inOrder[i]) < 0);
        assertNull(ApiCompatibility.refusal(java.util.List.of("screens"), "0.8.8c8.7-snapshot4", ModPlatform.SERVER, "Alpha 0.8.8c8.7-snapshot4"));
        assertEquals("Needs screens of its own", ApiCompatibility.refusal(java.util.List.of("screens"), null, ModPlatform.WII, "0.8.8c8.7"));
        assertEquals("Needs SolarSim Civ 0.8.8c8.8 or later", ApiCompatibility.refusal(java.util.List.of(), "0.8.8c8.8", ModPlatform.WII, "0.8.8c8.7"));
        var legacy = ModManifest.fromJson("{\"id\":\"example\",\"name\":\"Example\",\"version\":\"1.0.0\"}");
        assertEquals("0.1.0", legacy.apiVersion());
        assertEquals("0.8.8c8.6", legacy.minGameVersion());
        assertTrue(ApiCompatibility.check(legacy,List.of(v("0.2.0"),v("0.1.0")), "0.8.8c8.7",
                ModPlatform.DESKTOP,ModSide.CLIENT,Set.of()).compatible());
        assertFalse(ApiCompatibility.check(legacy,List.of(v("0.2.0")), "0.8.8c8.7",
                ModPlatform.DESKTOP,ModSide.CLIENT,Set.of()).compatible());
    }

    @Test public void aModForAnotherApiIsRefusedInWords() {
        assertEquals("Needs a newer version of SolarSim Civ (mod API 0.3.0)", ApiCompatibility.apiRefusal("0.3.0", List.of(v("0.1.2"), v("0.2.0"))));
        assertEquals("Needs a newer version of SolarSim Civ (mod API 0.1.9)", ApiCompatibility.apiRefusal("0.1.9", List.of(v("0.1.2"))));
        assertEquals("Made for mod API 0.1.0, which this version doesn't run", ApiCompatibility.apiRefusal("0.1.0", List.of(v("0.2.0"))));
        assertNull(ApiCompatibility.apiRefusal("0.1.1", List.of(v("0.1.2"), v("0.2.0"))));
        assertNull("written before versions were checked", ApiCompatibility.apiRefusal("1", List.of(v("0.1.2"))));
        var m = ModManifest.fromJson("{\"id\":\"example\",\"name\":\"Example\",\"version\":\"1.0.0\",\"apiVersion\":\"9.0.0\",\"minGameVersion\":\"9.9.9\"}");
        assertEquals("Needs a newer version of SolarSim Civ (mod API 9.0.0)", ApiCompatibility.refusal(m, ModPlatform.WII, "0.8.8c8.7"));
    }

    @Test public void preflightFailsClosed() {
        var m = ModManifest.fromJson("{\"id\":\"example\",\"name\":\"Example\",\"version\":\"1.0.0\",\"apiVersion\":\"0.2.0\",\"minGameVersion\":\"0.8.8c8.7\",\"side\":\"server\",\"platforms\":[\"server\"],\"capabilities\":[\"custom.network\"]}");
        var r = ApiCompatibility.check(m,List.of(v("0.1.0")),"0.8.8c8.6",ModPlatform.DESKTOP,ModSide.CLIENT,Set.of());
        assertEquals(5,r.failures().size());
        assertTrue(ApiCompatibility.check(m,List.of(v("0.2.1")),"0.8.8c8.7",ModPlatform.SERVER,ModSide.SERVER,Set.of("custom.network")).compatible());
    }

    @Test public void extensionPointRequiresExactRevisionAndCapabilities() {
        ModId id=ModId.of("solarsim:screen"),input=ModId.of("solarsim:screen_input"),output=ModId.of("solarsim:screen_output");
        var point=new ExtensionPoint(id,1,input,output,ExtensionPoint.Scope.CLIENT_PRESENTATION,
                ExtensionPoint.RegistrationPhase.LOAD,Set.of(ModPlatform.DESKTOP,ModPlatform.ANDROID),
                Set.of(ExtensionPoint.Operation.REGISTER),Set.of("ui.screen"));
        assertTrue(point.supports(id,1,ModPlatform.DESKTOP,ExtensionPoint.Operation.REGISTER,Set.of("ui.screen")));
        assertFalse(point.supports(id,2,ModPlatform.DESKTOP,ExtensionPoint.Operation.REGISTER,Set.of("ui.screen")));
        assertFalse(point.supports(id,1,ModPlatform.SERVER,ExtensionPoint.Operation.REGISTER,Set.of("ui.screen")));
        assertFalse(point.supports(id,1,ModPlatform.DESKTOP,ExtensionPoint.Operation.REPLACE,Set.of("ui.screen")));
        assertFalse(point.supports(id,1,ModPlatform.DESKTOP,ExtensionPoint.Operation.REGISTER,Set.of()));
    }
    @Test public void scopedRegistryRejectsForeignAndDuplicateWrites() {
        var registry = new Registry<String>() {
            final Map<ModId,String> values = new HashMap<>();
            public void register(ModId id,String entry){values.put(id,entry);}
            public Optional<String> get(ModId id){return Optional.ofNullable(values.get(id));}
            public boolean contains(ModId id){return values.containsKey(id);}
            public Set<ModId> ids(){return values.keySet();}
            public Collection<String> all(){return values.values();}
        };
        var a = new OwnedRegistry<>("example", registry);
        var b = new OwnedRegistry<>("another", registry);
        var id = ModId.of("example:ship");
        a.register(id, "Original");
        assertEquals("Original", b.get(id).orElseThrow());
        assertThrows(IllegalArgumentException.class,() -> a.register(id,"duplicate"));
        assertThrows(IllegalArgumentException.class,() -> b.register(id,"override"));
        assertThrows(IllegalArgumentException.class,() -> a.register(ModId.of("solarsim:ship"),"override"));
        assertThrows(IllegalArgumentException.class,() -> new OwnedRegistry<>("solarsim",registry));
        assertEquals("Original",a.get(id).orElseThrow());
        assertThrows(UnsupportedOperationException.class, () -> a.ids().clear());
    }

    @Test public void migrationIsSequentialAndTransactional() {
        var original = StateMigration.Envelope.legacy("{\"score\":4,\"unknown\":{\"a\":1}}");
        Map<Integer,StateMigration.Step> steps = Map.of(0, p -> {p.put("score",8);return p;},
                1, p -> {p.put("unlocked",true);return p;});
        var migrated = StateMigration.migrate(original,2,steps);
        assertEquals(2,migrated.schema());
        var data = ModJson.parseObject(migrated.payload());
        assertEquals(8,ModJson.getInt(data,"score",0));
        assertEquals(1,ModJson.getInt(ModJson.getObject(data,"unknown"),"a",0));
        assertTrue(ModJson.getBoolean(data,"unlocked",false));
        assertEquals(migrated,StateMigration.Envelope.decode(migrated.encode()));
        assertEquals(4,ModJson.getInt(ModJson.parseObject(original.payload()),"score",0));
        assertThrows(IllegalArgumentException.class, () -> StateMigration.migrate(migrated,1,steps));
        assertThrows(IllegalArgumentException.class, () -> StateMigration.migrate(original,3,steps));
        assertThrows(IllegalStateException.class, () -> StateMigration.migrate(original,2,Map.of(
                0,p -> {p.put("score",99);return p;},1,p -> {throw new IllegalStateException("abort");})));
        assertEquals(4,ModJson.getInt(ModJson.parseObject(original.payload()),"score",0));
        assertThrows(IllegalArgumentException.class, () -> StateMigration.Envelope.decode("{\"schema\":1.5,\"payload\":{}}"));
    }
}
