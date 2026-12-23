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

    /** this mod's words in the player's language. Since 0.8.8c8.7-snapshot2 */
    default ModTexts texts() { throw new UnsupportedOperationException("Needs SolarSim Civ 0.8.8c8.7-snapshot2 or later"); }

    /** Since 0.8.8c8.7-snapshot2 */
    default ModAccessibility accessibility() { throw new UnsupportedOperationException("Needs SolarSim Civ 0.8.8c8.7-snapshot2 or later"); }
    /** Since 0.8.8c8.7-snapshot2 */
    default ModVisuals visuals() { throw new UnsupportedOperationException("Needs SolarSim Civ 0.8.8c8.7-snapshot2 or later"); }
}
