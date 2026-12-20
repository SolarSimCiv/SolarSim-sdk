package net.notaglitch.solarsim.sandbox;

/**
 * Structured security violation produced by {@link JvmClassVerifier}, {@link DexBytecodeVerifier},
 * {@link ModArchiveInspector}, and the IntelliJ live sandbox inspection.
 */
public record SandboxViolation(
        Severity severity,
        String location,
        String symbol,
        String reason,
        String suggestion
) {
    public enum Severity {
        ERROR,
        WARNING
    }

    @Override
    public String toString() {
        String base = "[" + severity + "] " + location + " -> " + symbol + ": " + reason;
        return (suggestion == null || suggestion.isEmpty()) ? base : base + " (Hint: " + suggestion + ")";
    }
}
