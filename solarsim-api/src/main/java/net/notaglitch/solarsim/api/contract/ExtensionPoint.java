package net.notaglitch.solarsim.api.contract;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.ModPlatform;

import java.util.Objects;
import java.util.Set;

/**
 * Stable, platform-neutral descriptor of a host extension point. Schema IDs describe the
 * contract rather than JVM classes, allowing future native and portable-runtime adapters.
 * This metadata is not a permission grant or an execution engine.
 */
public record ExtensionPoint(
        ModId id, int revision, ModId inputSchema, ModId outputSchema,
        Scope scope, RegistrationPhase registrationPhase,
        Set<ModPlatform> platforms, Set<Operation> operations, Set<String> requiredCapabilities) {
    public enum Scope { CLIENT_PRESENTATION, SIMULATION_AUTHORITY, SHARED_READ_ONLY }
    public enum RegistrationPhase { LOAD, ACTIVE }
    public enum Operation { REGISTER, PATCH, REPLACE }

    public ExtensionPoint {
        Objects.requireNonNull(id);
        if (revision < 1) throw new IllegalArgumentException("Contract revision must be positive");
        Objects.requireNonNull(inputSchema);
        Objects.requireNonNull(outputSchema);
        Objects.requireNonNull(scope);
        Objects.requireNonNull(registrationPhase);
        platforms = Set.copyOf(platforms);
        operations = Set.copyOf(operations);
        requiredCapabilities = Set.copyOf(requiredCapabilities);
        if (platforms.isEmpty() || operations.isEmpty()) throw new IllegalArgumentException("Extension point must declare platforms and operations");
        if (scope == Scope.CLIENT_PRESENTATION && platforms.contains(ModPlatform.SERVER))
            throw new IllegalArgumentException("Client presentation cannot execute on dedicated servers");
        if (requiredCapabilities.stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("Blank capability");
    }

    /** Structural compatibility only: the host separately grants patch/replacement and enforces authority. */
    public boolean supports(ModId requestedId, int requestedRevision, ModPlatform platform,
                            Operation operation, Set<String> grantedCapabilities) {
        return id.equals(requestedId) && revision == requestedRevision
                && platforms.contains(platform) && operations.contains(operation)
                && grantedCapabilities.containsAll(requiredCapabilities);
    }
}
