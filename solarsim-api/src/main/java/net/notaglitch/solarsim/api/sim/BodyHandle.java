package net.notaglitch.solarsim.api.sim;

import java.util.Optional;

public interface BodyHandle {
    /** The planet's place in its system, as in {@code ModActionButton}. */
    int index();
    int systemId();
    String name();
    int planetType();
    double mass();
    double radius();
    double orbitRadius();
    Optional<ColonyHandle> colony();
}
