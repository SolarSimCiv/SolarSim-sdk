package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;

/** The game's replaceable calculations, with what each is given and what it must answer. */
public final class SimulationSystems {
    private SimulationSystems() {}

    /** @param day the galaxy's day */
    public record EmpireInput(EmpireHandle empire, double day) {}

    /** @param fromSurface launched from a world rather than from orbit */
    public record LaunchInput(EmpireHandle empire, ModId craftKindId, double deltaV, boolean fromSurface) {}

    /**
     * One stretch of fighting at a war's front.
     *
     * @param youAttack        whether the empire is the attacker
     * @param yourStrength     the empire's strength there, defences included
     * @param theirStrength    the opponent's strength there, defences included
     * @param yourFleet        warships the empire has, in fleet units
     * @param theirFleet       warships the opponent has, in fleet units
     * @param siege            how close the attacker is to taking the world, 0 to 1
     * @param days             how long this stretch lasts
     */
    public record CombatInput(EmpireHandle empire, String opponent, int systemId, boolean youAttack,
                              double yourStrength, double theirStrength, double yourFleet, double theirFleet,
                              double siege, double days) {}

    /** @param siegeChange added to the siege; the world falls when it reaches 1 */
    public record CombatResult(double yourLosses, double theirLosses, double siegeChange) {}

    /** @param weariness how tired of the war the opponent is, 0 to 1 */
    public record PeaceInput(EmpireHandle empire, String opponent, double yourStrength, double theirStrength,
                             double weariness, double siege, double warDays, boolean youStartedIt) {}

    /** Work-days of research done per day. 0 to 100. */
    public static final SimulationSystem<EmpireInput, Double> RESEARCH_SPEED =
            new SimulationSystem<>("research_speed", 1, "Research speed", EmpireInput.class, Double.class);
    /** What every upkeep cost is multiplied by. 0 to 100. */
    public static final SimulationSystem<EmpireInput, Double> UPKEEP =
            new SimulationSystem<>("upkeep", 1, "Upkeep costs", EmpireInput.class, Double.class);
    /** Volatiles burned by a launch. 0 to 1,000,000. */
    public static final SimulationSystem<LaunchInput, Double> LAUNCH_FUEL =
            new SimulationSystem<>("launch_fuel", 1, "Launch fuel", LaunchInput.class, Double.class);
    /** Losses and progress at a front. Losses are 0 to the fleet's size; the siege changes by at most 1. */
    public static final SimulationSystem<CombatInput, CombatResult> COMBAT =
            new SimulationSystem<>("combat", 1, "War combat", CombatInput.class, CombatResult.class);
    /** Whether an opponent takes the empire's offer of peace. */
    public static final SimulationSystem<PeaceInput, Boolean> PEACE_ACCEPTANCE =
            new SimulationSystem<>("peace_acceptance", 1, "Peace talks", PeaceInput.class, Boolean.class);

    private static final List<SimulationSystem<?, ?>> ALL = List.of(RESEARCH_SPEED, UPKEEP, LAUNCH_FUEL, COMBAT, PEACE_ACCEPTANCE);

    public static List<SimulationSystem<?, ?>> all() { return ALL; }
}
