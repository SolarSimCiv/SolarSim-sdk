package net.notaglitch.solarsim.api.contract;

import org.junit.Test;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.TreeSet;
import static org.junit.Assert.*;

/** Additions are allowed, but released signatures and implementor contracts cannot silently break. */
public class ApiBaselineTest {
    @Test public void releasedApiRemainsLinkCompatible() throws Exception {
        var baseline = new TreeSet<String>();
        try (var input = getClass().getResourceAsStream("/api-baseline-0.1.0.txt")) {
            assertNotNull("missing released API baseline", input);
            try (var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                reader.lines().filter(s -> !s.isBlank() && !s.startsWith("#")).forEach(baseline::add);
            }
        }
        assertTrue("baseline must not be empty or silently truncated", baseline.size() > 200);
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
