package net.notaglitch.solarsim.api.contract;

import net.notaglitch.solarsim.api.ModCapability;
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
    private static final Pattern GAME = Pattern.compile("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(?:c(0|[1-9][0-9]*)(?:\\.(0|[1-9][0-9]*))?(?:-(0|[1-9][0-9]*))?)?(?:-snapshot([1-9][0-9]*))?");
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

    /** Game revisions use numeric components, never lexical ordering (c8.10 follows c8.9). A snapshot comes before the release it leads to. */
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
        int[] out = new int[7];
        out[6] = m.group(7) == null ? Integer.MAX_VALUE : Integer.parseInt(m.group(7));
        for (int i = 0; i < 6; i++) out[i] = m.group(i + 1) == null ? 0 : Integer.parseInt(m.group(i + 1));
        return out;
    }

    /**
     * The API versions this SDK's game runs mods of, one for each line. A line stays here for as long as {@code ApiBaselineTest}
     * holds for what it released, so a new line is added and the old ones are kept.
     */
    public static final List<Version> IMPLEMENTED = List.of(new Version(0, 1, 2), new Version(0, 2, 0), new Version(0, 3, 0));

    /** Why this mod can't run here, in words for the player, or null when it can. */
    public static String refusal(ModManifest m, ModPlatform platform, String gameVersion) {
        return refusal(m.apiVersion(), m.requestedCapabilities(), m.minGameVersion(), platform, gameVersion);
    }

    /** The same, for a loader that reads mod.json by itself. */
    public static String refusal(String apiVersion, Collection<String> capabilities, String minGameVersion, ModPlatform platform, String gameVersion) {
        String why = apiRefusal(apiVersion, IMPLEMENTED);
        return why != null ? why : refusal(capabilities, minGameVersion, platform, gameVersion);
    }

    static String apiRefusal(String requested, Collection<Version> implemented) {
        Version v;
        try {
            v = Version.parse(requested);
        } catch (IllegalArgumentException unknown) { return null; } // a version from before they were checked
        if (implemented.stream().anyMatch(i -> supports(i, v))) return null;
        return implemented.stream().allMatch(i -> i.compareTo(v) < 0) ? "Needs a newer version of SolarSim Civ (mod API " + v + ")"
                : "Made for mod API " + v + ", which this version doesn't run";
    }

    /** Why a mod that asks for this can't run here, in words for the player, or null when it can. */
    public static String refusal(Collection<String> capabilities, String minGameVersion, ModPlatform platform, String gameVersion) {
        List<String> missing = ModCapability.missing(capabilities, platform);
        if (!missing.isEmpty()) return "Needs " + String.join(" and ", missing);
        try {
            if (minGameVersion != null && compareGameVersions(gameVersion.replace("Alpha ", ""), minGameVersion) < 0) return "Needs SolarSim Civ " + minGameVersion + " or later";
        } catch (IllegalArgumentException unknown) { } // a version from before they were checked
        return null;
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
