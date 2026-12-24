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

    /** @param day the galaxy's day */
    public record ColonyInput(EmpireHandle empire, ColonyHandle colony, double day) {}

    /** Amounts of the game's six resources. */
    public record Goods(double credits, double food, double structurals, double volatiles, double exotics, double science) {}

    /** @param buying the price the empire pays, or else the price it is paid */
    public record PriceInput(EmpireHandle empire, ModId resourceId, boolean buying, double day) {}

    public record RivalInput(EmpireHandle empire, RivalHandle rival, double day) {}

    /** @param reason {@code none}, or a short name of the reason given for the war */
    public record StanceInput(EmpireHandle empire, RivalHandle judge, RivalHandle opponent, String reason) {}

    public record ResearchInput(EmpireHandle empire, ModId techId) {}

    /**
     * A world a civilization could settle now.
     *
     * @param worldType one of {@code WorldGenDef.WORLDS}
     * @param capacity  how many of its people it has room for, in millions
     * @param jumps     from its nearest world
     * @param worth     what the game thinks of it; higher is better
     */
    public record WorldChoice(int systemId, String body, String worldType, double capacity, int jumps, double worth) {}

    public record ExpansionInput(EmpireHandle empire, RivalHandle rival, List<WorldChoice> choices, double day) {}

    /** @param colony one of the civilization's worlds, only to read */
    public record RivalColonyInput(EmpireHandle empire, RivalHandle rival, ColonyHandle colony, double day) {}

    /**
     * @param ready    whether the game would let them start a war at all: they are met, at peace, without a truce
     * @param theirStrength what they could field
     */
    public record WarInput(EmpireHandle empire, RivalHandle rival, boolean ready, double yourStrength, double theirStrength, double day) {}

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

    /** How fast stars, worlds and craft move against the calendar, as a multiple of the galaxy's own pace. 0.01 to 10. */
    public static final SimulationSystem<EmpireInput, Double> ORBIT_SPEED =
            new SimulationSystem<>("orbit_speed", 1, "Speed of the orbits", EmpireInput.class, Double.class);
    /** Days a starship takes for one jump. 0.1 to 1,000. */
    public static final SimulationSystem<EmpireInput, Double> JUMP_DAYS =
            new SimulationSystem<>("jump_days", 1, "Starship travel time", EmpireInput.class, Double.class);
    /** How many people a world has room for, in millions. 1 to 1,000,000. */
    public static final SimulationSystem<ColonyInput, Double> COLONY_CAPACITY =
            new SimulationSystem<>("colony_capacity", 1, "Room on worlds", ColonyInput.class, Double.class);
    /** Millions of people a fed world gains in a day. -10,000 to 10,000. */
    public static final SimulationSystem<ColonyInput, Double> COLONY_GROWTH =
            new SimulationSystem<>("colony_growth", 1, "Population growth", ColonyInput.class, Double.class);
    /** What a world makes in a day, before what it uses. Three quarters of the science counts, as always. Each 0 to 1,000,000. */
    public static final SimulationSystem<ColonyInput, Goods> COLONY_OUTPUT =
            new SimulationSystem<>("colony_output", 1, "What worlds make", ColonyInput.class, Goods.class);
    /** Credits a unit costs or brings on the market. 0 to 1,000,000. */
    public static final SimulationSystem<PriceInput, Double> MARKET_PRICE =
            new SimulationSystem<>("market_price", 1, "Market prices", PriceInput.class, Double.class);
    /** Credits a day from a trade pact. 0 to 1,000,000. */
    public static final SimulationSystem<RivalInput, Double> TRADE_INCOME =
            new SimulationSystem<>("trade_income", 1, "Trade pacts", RivalInput.class, Double.class);
    /** The attitude another civilization settles at. -100 to 100. */
    public static final SimulationSystem<RivalInput, Double> ATTITUDE =
            new SimulationSystem<>("attitude", 1, "What others think of you", RivalInput.class, Double.class);
    /** The side another civilization takes in a war: -2 embargo, -1 condemn, 0 neutral, 1 support, 2 aid. */
    public static final SimulationSystem<StanceInput, Integer> WAR_STANCE =
            new SimulationSystem<>("war_stance", 1, "Taking sides in wars", StanceInput.class, Integer.class);
    /** Work-days a technology takes. 0.1 to 1,000,000. */
    public static final SimulationSystem<ResearchInput, Double> RESEARCH_TIME =
            new SimulationSystem<>("research_time", 1, "Research time", ResearchInput.class, Double.class);
    /** Whether the empire has won. The game's own answer is whether the Ascension Gate is complete. */
    public static final SimulationSystem<EmpireInput, Boolean> VICTORY =
            new SimulationSystem<>("victory", 1, "Winning the game", EmpireInput.class, Boolean.class);

    /** Which of the choices a civilization settles next, by its place in the list, or -1 for none. */
    public static final SimulationSystem<ExpansionInput, Integer> RIVAL_EXPANSION =
            new SimulationSystem<>("rival_expansion", 1, "Where others settle", ExpansionInput.class, Integer.class);
    /** Share by which another civilization's world grows in a day while it has room. 0 to 1. */
    public static final SimulationSystem<RivalColonyInput, Double> RIVAL_GROWTH =
            new SimulationSystem<>("rival_growth", 1, "How others grow", RivalColonyInput.class, Double.class);
    /** Ages another civilization advances in a day. 0 to 1. */
    public static final SimulationSystem<RivalInput, Double> RIVAL_PROGRESS =
            new SimulationSystem<>("rival_progress", 1, "How others advance", RivalInput.class, Double.class);
    /** Warships another civilization builds in a day of war, in fleet units. 0 to 1,000. */
    public static final SimulationSystem<RivalInput, Double> RIVAL_SHIPBUILDING =
            new SimulationSystem<>("rival_shipbuilding", 1, "How others arm", RivalInput.class, Double.class);
    /** Whether another civilization starts a war now. Asked every day; yes counts only when they are {@code ready}. */
    public static final SimulationSystem<WarInput, Boolean> RIVAL_WAR =
            new SimulationSystem<>("rival_war", 1, "When others attack", WarInput.class, Boolean.class);
    /**
     * What another civilization proposes when it is about to: {@code none}, {@code trade}, {@code cohabitation}, {@code passage},
     * or the game's own answer, which can also be {@code migrants}, {@code tenants} or {@code buy_passage}.
     */
    public static final SimulationSystem<RivalInput, String> RIVAL_OFFER =
            new SimulationSystem<>("rival_offer", 1, "What others propose", RivalInput.class, String.class);

    private static final List<SimulationSystem<?, ?>> ALL = List.of(RESEARCH_SPEED, UPKEEP, LAUNCH_FUEL, COMBAT, PEACE_ACCEPTANCE,
            ORBIT_SPEED, JUMP_DAYS, COLONY_CAPACITY, COLONY_GROWTH, COLONY_OUTPUT, MARKET_PRICE, TRADE_INCOME, ATTITUDE, WAR_STANCE,
            RESEARCH_TIME, VICTORY, RIVAL_EXPANSION, RIVAL_GROWTH, RIVAL_PROGRESS, RIVAL_SHIPBUILDING, RIVAL_WAR, RIVAL_OFFER);

    public static List<SimulationSystem<?, ?>> all() { return ALL; }
}
