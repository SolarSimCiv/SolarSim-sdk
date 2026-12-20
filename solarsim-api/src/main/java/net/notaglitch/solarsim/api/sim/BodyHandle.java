package net.notaglitch.solarsim.api.sim;

import java.util.Optional;

public interface BodyHandle {
    int index();
    int systemId();
    String name();
    int planetType();
    double mass();
    double radius();
    double orbitRadius();
    Optional<ColonyHandle> colony();
}
