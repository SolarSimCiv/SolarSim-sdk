package net.notaglitch.solarsim.api.contract;

import org.junit.Test;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.TreeSet;
import static org.junit.Assert.*;

/** Additions are allowed, but released signatures and implementor contracts cannot silently break. */
public class ApiBaselineTest {
    @Test public void mods010StillLink() throws Exception { check("0.1.0", 700); }
    @Test public void modsForSnapshot1StillLink() throws Exception { check("0.1.1-0.8.8c8.7-snapshot1", 700); }
    @Test public void modsForSnapshot2StillLink() throws Exception { check("0.1.2-0.8.8c8.7-snapshot2", 700); }
    @Test public void modsForSnapshot3StillLink() throws Exception { check("0.1.2-0.8.8c8.7-snapshot3", 1500); }
    @Test public void modsForSnapshot4StillLink() throws Exception { check("0.2.0-0.8.8c8.7-snapshot4", 1500); }

    /** a new SDK line has to be added to what the game says it runs, and the old ones have to stay */
    @Test public void theGameRunsWhatThisSdkIsFor() {
        String sdk = System.getProperty("solarsim.sdk.version").replaceFirst("-.*", "");
        for (String api : new String[]{"0.1.0", "0.1.1", "0.1.2", sdk})
            assertNull(api, ApiCompatibility.apiRefusal(api, ApiCompatibility.IMPLEMENTED));
        assertTrue(ApiCompatibility.IMPLEMENTED.contains(ApiCompatibility.Version.parse(sdk)));
    }

    private void check(String released, int atLeast) throws Exception {
        var baseline = new TreeSet<String>();
        try (var input = getClass().getResourceAsStream("/api-baseline-" + released + ".txt")) {
            assertNotNull("missing released API baseline", input);
            try (var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                reader.lines().filter(s -> !s.isBlank() && !s.startsWith("#")).forEach(baseline::add);
            }
        }
        assertTrue("baseline must not be empty or silently truncated: " + baseline.size(), baseline.size() > atLeast);
        var current = new TreeSet<String>();
        for (String line : baseline) {
            if (!line.startsWith("TYPE|")) continue;
            String name = line.split("\\|", 3)[1];
            current.addAll(ApiSurface.describe(Class.forName(name, false, getClass().getClassLoader())));
        }
        var removed = new TreeSet<>(baseline);
        removed.removeAll(current);
        assertTrue("Released API signatures removed or changed: " + removed, removed.isEmpty());
        var additions = new TreeSet<>(current);
        additions.removeAll(baseline);
        additions.removeIf(s -> !s.startsWith("ABSTRACT|"));
        assertTrue("New abstract members break existing implementors: " + additions, additions.isEmpty());
    }
}
