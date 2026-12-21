package net.notaglitch.solarsim.api.contract;

import net.notaglitch.solarsim.api.ModManifest;
import net.notaglitch.solarsim.api.ModPlatform;
import net.notaglitch.solarsim.api.ModSide;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Version negotiation shared by mod tooling and future host adapters. No artifact-version suffixes. */
public final class ApiCompatibility {
    private static final Pattern API = Pattern.compile("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)");
    private static final Pattern GAME = Pattern.compile("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(?:c(0|[1-9][0-9]*)(?:\\.(0|[1-9][0-9]*))?(?:-(0|[1-9][0-9]*))?)?");
    private ApiCompatibility() {}

    /** A supported API implementation version, not the SDK artifact or game version. */
    public record Version(int major, int minor, int patch) implements Comparable<Version> {
        public Version {
            if (major < 0 || minor < 0 || patch < 0) throw new IllegalArgumentException("Negative API version");
        }
        public static Version parse(String text) {
            if (text == null) throw new IllegalArgumentException("Missing API version");
            var m = API.matcher(text);
            if (!m.matches()) throw new IllegalArgumentException("Expected API version MAJOR.MINOR.PATCH: " + text);
            return new Version(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
        }
        @Override public int compareTo(Version other) {
            int n = Integer.compare(major, other.major);
            if (n == 0) n = Integer.compare(minor, other.minor);
            if (n == 0) n = Integer.compare(patch, other.patch);
            return n;
        }
        @Override public String toString() { return major + "." + minor + "." + patch; }
    }

    /** Pre-1.0 minor lines are independent; at 1.0+ a major line is backward-compatible. */
    public static boolean supports(Version implemented, Version requested) {
        return implemented.major == requested.major &&
                (implemented.major != 0 || implemented.minor == requested.minor) &&
                implemented.compareTo(requested) >= 0;
    }

    /** Game revisions use numeric components, never lexical ordering (c8.10 follows c8.9). */
    public static int compareGameVersions(String a, String b) {
        int[] left = gameParts(a), right = gameParts(b);
        for (int i = 0; i < left.length; i++) {
            int v = Integer.compare(left[i], right[i]);
            if (v != 0) return v;
        }
        return 0;
    }
    private static int[] gameParts(String text) {
        if (text == null) throw new IllegalArgumentException("Missing game version");
        var m = GAME.matcher(text);
        if (!m.matches()) throw new IllegalArgumentException("Invalid game version: " + text);
        int[] out = new int[6];
        for (int i = 0; i < out.length; i++) out[i] = m.group(i + 1) == null ? 0 : Integer.parseInt(m.group(i + 1));
        return out;
    }

    public record Result(List<String> failures) {
        public Result { failures = List.copyOf(failures); }
        public boolean compatible() { return failures.isEmpty(); }
    }

    /**
     * Compatibility is a preflight, not authorization to execute code. A host supplies only
     * versions actually implemented (including explicitly tested adapters) and granted capabilities.
     * A host must separately verify archives, signatures, dependencies and sandbox limits.
     */
    public static Result check(ModManifest manifest, Collection<Version> implementedApis, String gameVersion,
                               ModPlatform platform, ModSide executionSide, Set<String> grantedCapabilities) {
        if (executionSide == null || executionSide == ModSide.UNIVERSAL) throw new IllegalArgumentException("Execution side must be client or server");
        if (manifest == null || implementedApis == null || platform == null || grantedCapabilities == null)
            throw new IllegalArgumentException("Missing compatibility input");
        List<String> failures = new ArrayList<>();
        try {
            Version requested = Version.parse(manifest.apiVersion());
            if (implementedApis.stream().noneMatch(v -> supports(v, requested)))
                failures.add("Unsupported API " + requested);
        } catch (IllegalArgumentException e) { failures.add("Invalid API version: " + manifest.apiVersion()); }
        try {
            if (compareGameVersions(gameVersion, manifest.minGameVersion()) < 0)
                failures.add("Requires game " + manifest.minGameVersion());
        } catch (IllegalArgumentException e) { failures.add("Invalid game compatibility version"); }
        if (!manifest.supportsPlatform(platform)) failures.add("Unsupported platform " + platform.id());
        if (manifest.side() != ModSide.UNIVERSAL && manifest.side() != executionSide)
            failures.add("Unsupported execution side " + executionSide);
        if (platform == ModPlatform.SERVER && executionSide == ModSide.CLIENT)
            failures.add("Dedicated servers cannot execute client extensions");
        for (String capability : manifest.requestedCapabilities())
            if (!grantedCapabilities.contains(capability)) failures.add("Capability not granted: " + capability);
        return new Result(failures);
    }
}
