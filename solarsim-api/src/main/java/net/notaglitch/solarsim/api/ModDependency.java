package net.notaglitch.solarsim.api;

/**
 * Dependency declaration inside {@code mod.json}.
 */
public record ModDependency(
        String id,
        String versionRange,
        boolean optional
) {
    public ModDependency {
        if (id == null || !ModId.isValidNamespace(id)) {
            throw new IllegalArgumentException("Invalid dependency mod id: " + id);
        }
        if (versionRange == null || versionRange.isBlank()) {
            versionRange = "*";
        }
    }

    /**
     * Checks a concrete version string (e.g. {@code 1.2.3}) against simple range expressions
     * ({@code *}, {@code 1.2.3}, {@code >=1.0.0}, {@code >=1.0.0 <2.0.0}, {@code ^1.2.0}).
     */
    public boolean matches(String version) {
        String r = versionRange.trim();
        if (r.equals("*")) return true;
        if (version == null || version.isBlank()) return false;
        if (r.startsWith("^")) {
            int[] base = parseSemver(r.substring(1));
            int[] actual = parseSemver(version);
            return actual[0] == base[0] && compareSemver(actual, base) >= 0;
        }
        String[] parts = r.split("\\s+");
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (part.startsWith(">=")) {
                if (compareSemver(parseSemver(version), parseSemver(part.substring(2))) < 0) return false;
            } else if (part.startsWith("<=")) {
                if (compareSemver(parseSemver(version), parseSemver(part.substring(2))) > 0) return false;
            } else if (part.startsWith(">")) {
                if (compareSemver(parseSemver(version), parseSemver(part.substring(1))) <= 0) return false;
            } else if (part.startsWith("<")) {
                if (compareSemver(parseSemver(version), parseSemver(part.substring(1))) >= 0) return false;
            } else if (part.startsWith("=")) {
                if (compareSemver(parseSemver(version), parseSemver(part.substring(1))) != 0) return false;
            } else {
                if (!version.trim().equals(part)) return false;
            }
        }
        return true;
    }

    private static int[] parseSemver(String v) {
        String cleaned = v.trim();
        int dash = cleaned.indexOf('-');
        if (dash >= 0) cleaned = cleaned.substring(0, dash);
        String[] tokens = cleaned.split("\\.");
        int[] out = new int[3];
        for (int i = 0; i < Math.min(3, tokens.length); i++) {
            try {
                out[i] = Integer.parseInt(tokens[i].replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {
                out[i] = 0;
            }
        }
        return out;
    }

    private static int compareSemver(int[] a, int[] b) {
        for (int i = 0; i < 3; i++) {
            int cmp = Integer.compare(a[i], b[i]);
            if (cmp != 0) return cmp;
        }
        return 0;
    }
}
