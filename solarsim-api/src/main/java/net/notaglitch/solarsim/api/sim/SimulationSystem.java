package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.ModPlatform;
import net.notaglitch.solarsim.api.contract.ExtensionPoint;

import java.util.Objects;
import java.util.Set;

/** One of the game's calculations that a mod may replace, once the galaxy's owner allows it. See {@link SimulationSystems}. */
public final class SimulationSystem<I, O> {
    private final ExtensionPoint point;
    private final String title;
    private final Class<I> input;
    private final Class<O> output;

    SimulationSystem(String path, int revision, String title, Class<I> input, Class<O> output) {
        this.point = new ExtensionPoint(ModId.of("solarsim", path), revision,
                ModId.of("solarsim", path + "/input"), ModId.of("solarsim", path + "/output"),
                ExtensionPoint.Scope.SIMULATION_AUTHORITY, ExtensionPoint.RegistrationPhase.LOAD,
                Set.of(ModPlatform.ANDROID, ModPlatform.DESKTOP, ModPlatform.SERVER),
                Set.of(ExtensionPoint.Operation.REPLACE), Set.of());
        this.title = Objects.requireNonNull(title);
        this.input = input;
        this.output = output;
    }

    public ModId id() { return point.id(); }
    public int revision() { return point.revision(); }
    public ExtensionPoint point() { return point; }
    /** what players see when they are asked to allow a replacement */
    public String title() { return title; }
    public Class<I> inputType() { return input; }
    public Class<O> outputType() { return output; }

    @Override public String toString() { return id() + "@" + revision(); }
}
