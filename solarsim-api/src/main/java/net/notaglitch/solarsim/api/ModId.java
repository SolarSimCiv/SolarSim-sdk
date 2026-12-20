package net.notaglitch.solarsim.api;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Validated namespaced identifier in {@code namespace:path} format (e.g. {@code solarsim:credits},
 * {@code mymod:warp_drive}). Only lowercase ASCII letters, digits, underscores, hyphens, dots,
 * and forward slashes (in path) are allowed.
 */
public final class ModId implements Comparable<ModId> {
    private static final Pattern NAMESPACE_PATTERN = Pattern.compile("^[a-z][a-z0-9_.-]{1,47}$");
    private static final Pattern PATH_PATTERN = Pattern.compile("^[a-z0-9_./-]{1,96}$");

    private final String namespace;
    private final String path;
    private final String full;

    public ModId(String namespace, String path) {
        if (namespace == null || !NAMESPACE_PATTERN.matcher(namespace).matches()) {
            throw new IllegalArgumentException("Invalid ModId namespace: '" + namespace + "'");
        }
        if (path == null || path.contains("..") || path.startsWith("/") || path.endsWith("/")
                || !PATH_PATTERN.matcher(path).matches()) {
            throw new IllegalArgumentException("Invalid ModId path: '" + path + "'");
        }
        this.namespace = namespace;
        this.path = path;
        this.full = namespace + ":" + path;
    }

    public static ModId of(String full) {
        if (full == null) {
            throw new IllegalArgumentException("ModId string cannot be null");
        }
        int colon = full.indexOf(':');
        if (colon < 0) {
            throw new IllegalArgumentException("ModId must contain ':' -> '" + full + "'");
        }
        if (full.indexOf(':', colon + 1) >= 0) {
            throw new IllegalArgumentException("ModId must contain only one ':' -> '" + full + "'");
        }
        return new ModId(full.substring(0, colon), full.substring(colon + 1));
    }

    public static ModId of(String namespace, String path) {
        return new ModId(namespace, path);
    }

    public static ModId parseWithDefaultNamespace(String raw, String defaultNamespace) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("ModId string cannot be blank");
        }
        return raw.indexOf(':') >= 0 ? of(raw) : new ModId(defaultNamespace, raw);
    }

    public static boolean isValid(String full) {
        if (full == null) return false;
        int colon = full.indexOf(':');
        if (colon < 0 || full.indexOf(':', colon + 1) >= 0) return false;
        String ns = full.substring(0, colon);
        String p = full.substring(colon + 1);
        return NAMESPACE_PATTERN.matcher(ns).matches()
                && !p.contains("..") && !p.startsWith("/") && !p.endsWith("/")
                && PATH_PATTERN.matcher(p).matches();
    }

    public static boolean isValidNamespace(String ns) {
        return ns != null && NAMESPACE_PATTERN.matcher(ns).matches();
    }

    public String namespace() {
        return namespace;
    }

    public String path() {
        return path;
    }

    @Override
    public String toString() {
        return full;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ModId other)) return false;
        return full.equals(other.full);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(full);
    }

    @Override
    public int compareTo(ModId o) {
        return this.full.compareTo(o.full);
    }
}
