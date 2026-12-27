package net.notaglitch.solarsim.api;

import net.notaglitch.solarsim.api.json.ModJson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * Parsed metadata from a mod archive's {@code mod.json}.
 */
public final class ModManifest {
    // Omitted fields always describe the original manifest format, not the current SDK.
    private static final String LEGACY_API_VERSION = "0.1.0";
    private static final String LEGACY_MIN_GAME_VERSION = "0.8.8c8.6";
    private final String id;
    private final String name;
    private final String version;
    private final String apiVersion;
    private final ModSide side;
    private final String description;
    private final List<String> authors;
    private final String entrypoint;
    private final String clientEntrypoint;
    private final String serverEntrypoint;
    private final List<String> allowedPackages;
    private final List<ModDependency> dependencies;
    private final String downloadUrl;
    private final List<String> requestedCapabilities;
    private final List<ModPlatform> platforms;
    private final String minGameVersion;
    private final String startsAt;

    public ModManifest(
            String id,
            String name,
            String version,
            String apiVersion,
            ModSide side,
            String description,
            List<String> authors,
            String entrypoint,
            String clientEntrypoint,
            String serverEntrypoint,
            List<String> allowedPackages,
            List<ModDependency> dependencies,
            String downloadUrl,
            List<String> requestedCapabilities
    ) {
        this(id, name, version, apiVersion, side, description, authors,
                entrypoint, clientEntrypoint, serverEntrypoint, allowedPackages,
                dependencies, downloadUrl, requestedCapabilities, null, LEGACY_MIN_GAME_VERSION);
    }

    public ModManifest(
            String id,
            String name,
            String version,
            String apiVersion,
            ModSide side,
            String description,
            List<String> authors,
            String entrypoint,
            String clientEntrypoint,
            String serverEntrypoint,
            List<String> allowedPackages,
            List<ModDependency> dependencies,
            String downloadUrl,
            List<String> requestedCapabilities,
            List<ModPlatform> platforms,
            String minGameVersion
    ) {
        this(id, name, version, apiVersion, side, description, authors, entrypoint, clientEntrypoint, serverEntrypoint, allowedPackages,
                dependencies, downloadUrl, requestedCapabilities, platforms, minGameVersion, null);
    }

    /** @param startsAt see {@link #startsAt()} */
    public ModManifest(
            String id,
            String name,
            String version,
            String apiVersion,
            ModSide side,
            String description,
            List<String> authors,
            String entrypoint,
            String clientEntrypoint,
            String serverEntrypoint,
            List<String> allowedPackages,
            List<ModDependency> dependencies,
            String downloadUrl,
            List<String> requestedCapabilities,
            List<ModPlatform> platforms,
            String minGameVersion,
            String startsAt
    ) {
        if (id == null || !ModId.isValidNamespace(id)) {
            throw new IllegalArgumentException("Invalid mod id in mod.json: '" + id + "'");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("mod.json 'name' is required");
        }
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("mod.json 'version' is required");
        }
        this.id = id;
        this.name = name.trim();
        this.version = version.trim();
        this.apiVersion = (apiVersion == null || apiVersion.isBlank()) ? LEGACY_API_VERSION : apiVersion.trim();
        this.side = side == null ? ModSide.UNIVERSAL : side;
        this.description = description == null ? "" : description;
        this.authors = authors == null ? Collections.emptyList() : List.copyOf(authors);
        this.entrypoint = blankToNull(entrypoint);
        this.clientEntrypoint = blankToNull(clientEntrypoint);
        this.serverEntrypoint = blankToNull(serverEntrypoint);
        this.allowedPackages = allowedPackages == null ? Collections.emptyList() : List.copyOf(allowedPackages);
        this.dependencies = dependencies == null ? Collections.emptyList() : List.copyOf(dependencies);
        this.downloadUrl = blankToNull(downloadUrl);
        this.requestedCapabilities = requestedCapabilities == null ? Collections.emptyList() : List.copyOf(requestedCapabilities);
        if (platforms == null || platforms.isEmpty()) {
            this.platforms = ModPlatform.defaultForSide(this.side);
        } else {
            this.platforms = List.copyOf(new LinkedHashSet<>(platforms));
        }
        this.minGameVersion = (minGameVersion == null || minGameVersion.isBlank())
                ? LEGACY_MIN_GAME_VERSION : minGameVersion.trim();
        this.startsAt = blankToNull(startsAt);
        if (this.startsAt != null && !SPACE_AGES.contains(this.startsAt) && !ModId.isValid(this.startsAt)) {
            throw new IllegalArgumentException("mod.json 'startsAt' is one of " + SPACE_AGES + " or the id of an age: " + startsAt);
        }
    }

    public static ModManifest fromJson(String json) {
        Map<String, Object> obj = ModJson.parseObject(json);
        String id = ModJson.getString(obj, "id", null);
        String name = ModJson.getString(obj, "name", null);
        String version = ModJson.getString(obj, "version", null);
        String apiVersion = ModJson.getString(obj, "apiVersion", LEGACY_API_VERSION);
        String minGameVersion = ModJson.getString(obj, "minGameVersion", LEGACY_MIN_GAME_VERSION);
        ModSide side = ModSide.parse(ModJson.getString(obj, "side", "universal"));
        List<ModPlatform> platforms = null;
        if (obj.containsKey("platforms")) {
            List<String> rawPlatforms = ModJson.getStringList(obj, "platforms");
            if (rawPlatforms.isEmpty()) {
                throw new IllegalArgumentException("mod.json 'platforms' must not be empty when specified");
            }
            List<ModPlatform> parsed = new ArrayList<>(rawPlatforms.size());
            for (String p : rawPlatforms) {
                parsed.add(ModPlatform.parse(p));
            }
            platforms = parsed;
        }
        String desc = ModJson.getString(obj, "description", "");
        List<String> authors = ModJson.getStringList(obj, "authors");
        String entry = ModJson.getString(obj, "entrypoint", null);
        String clientEntry = ModJson.getString(obj, "clientEntrypoint", null);
        String serverEntry = ModJson.getString(obj, "serverEntrypoint", null);
        List<String> packages = ModJson.getStringList(obj, "packages");
        String downloadUrl = ModJson.getString(obj, "downloadUrl", null);
        List<String> caps = ModJson.getStringList(obj, "capabilities");

        List<ModDependency> deps = new ArrayList<>();
        for (Object item : ModJson.getArray(obj, "dependencies")) {
            if (item instanceof Map<?, ?> m) {
                @SuppressWarnings("unchecked")
                Map<String, Object> dm = (Map<String, Object>) m;
                deps.add(new ModDependency(
                        ModJson.getString(dm, "id", null),
                        ModJson.getString(dm, "version", "*"),
                        ModJson.getBoolean(dm, "optional", false)
                ));
            }
        }
        return new ModManifest(id, name, version, apiVersion, side, desc, authors,
                entry, clientEntry, serverEntry, packages, deps, downloadUrl, caps, platforms, minGameVersion,
                ModJson.getString(obj, "startsAt", null));
    }

    public String toJson() {
        Map<String, Object> obj = new LinkedHashMap<>();
        obj.put("id", id);
        obj.put("name", name);
        obj.put("version", version);
        obj.put("apiVersion", apiVersion);
        obj.put("minGameVersion", minGameVersion);
        if (startsAt != null) obj.put("startsAt", startsAt);
        obj.put("side", side.name().toLowerCase());
        List<String> platformIds = new ArrayList<>(platforms.size());
        for (ModPlatform p : platforms) platformIds.add(p.id());
        obj.put("platforms", platformIds);
        if (!description.isEmpty()) obj.put("description", description);
        if (!authors.isEmpty()) obj.put("authors", authors);
        if (entrypoint != null) obj.put("entrypoint", entrypoint);
        if (clientEntrypoint != null) obj.put("clientEntrypoint", clientEntrypoint);
        if (serverEntrypoint != null) obj.put("serverEntrypoint", serverEntrypoint);
        if (!allowedPackages.isEmpty()) obj.put("packages", allowedPackages);
        if (downloadUrl != null) obj.put("downloadUrl", downloadUrl);
        if (!requestedCapabilities.isEmpty()) obj.put("capabilities", requestedCapabilities);
        if (!dependencies.isEmpty()) {
            List<Map<String, Object>> depList = new ArrayList<>(dependencies.size());
            for (ModDependency d : dependencies) {
                Map<String, Object> dm = new LinkedHashMap<>();
                dm.put("id", d.id());
                dm.put("version", d.versionRange());
                if (d.optional()) dm.put("optional", true);
                depList.add(dm);
            }
            obj.put("dependencies", depList);
        }
        return ModJson.stringifyPretty(obj);
    }

    public String id() { return id; }
    public String name() { return name; }
    public String version() { return version; }
    public String apiVersion() { return apiVersion; }
    public ModSide side() { return side; }
    public String description() { return description; }
    public List<String> authors() { return authors; }
    public String entrypoint() { return entrypoint; }
    public String clientEntrypoint() { return clientEntrypoint; }
    public String serverEntrypoint() { return serverEntrypoint; }
    public List<String> allowedPackages() { return allowedPackages; }
    public List<ModDependency> dependencies() { return dependencies; }
    public String downloadUrl() { return downloadUrl; }
    public List<String> requestedCapabilities() { return requestedCapabilities; }
    public List<ModPlatform> platforms() { return platforms; }
    public String minGameVersion() { return minGameVersion; }

    /** what {@link #startsAt()} can be for the ages of the usual game */
    public static final List<String> SPACE_AGES = List.of("planetary", "orbital", "interplanetary", "interstellar", "ascendant");

    /**
     * In a galaxy that began before space travel, the age in which everything of this mod opens: one of {@link #SPACE_AGES} or
     * the id of an {@link net.notaglitch.solarsim.api.registry.AgeDef}. Null for the first age its technologies ask for.
     */
    public String startsAt() { return startsAt; }
    public boolean supportsPlatform(ModPlatform platform) { return platform != null && platforms.contains(platform); }
    public boolean supportsAndroid() { return platforms.contains(ModPlatform.ANDROID); }
    public boolean supportsDesktop() { return platforms.contains(ModPlatform.DESKTOP); }
    public boolean supportsServer() { return platforms.contains(ModPlatform.SERVER); }
    public boolean supportsIos() { return platforms.contains(ModPlatform.IOS); }
    public boolean supportsTvos() { return platforms.contains(ModPlatform.TVOS); }
    public boolean supportsXbox() { return platforms.contains(ModPlatform.XBOX); }
    public boolean supportsVita() { return platforms.contains(ModPlatform.VITA); }
    public boolean supportsWii() { return platforms.contains(ModPlatform.WII); }
    public boolean supportsAnyConsoleOrApple() {
        for (ModPlatform p : platforms) {
            if (p.isConsoleOrApple()) return true;
        }
        return false;
    }

    public String entrypointFor(boolean isClient) {
        if (isClient && clientEntrypoint != null) return clientEntrypoint;
        if (!isClient && serverEntrypoint != null) return serverEntrypoint;
        return entrypoint;
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
