package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.sim.EmpireHandle;
import net.notaglitch.solarsim.api.sim.GalaxyHandle;

import java.util.Optional;

public interface ClientHandle {
    ModUi ui();
    ModAudio audio();
    int currentScreen();
    float screenWidth();
    float screenHeight();
    float density();
    Optional<GalaxyHandle> galaxy();
    Optional<EmpireHandle> primaryEmpire();
}
