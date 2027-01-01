package net.notaglitch.solarsim.api.event;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.sim.BodyHandle;
import net.notaglitch.solarsim.api.sim.ColonyHandle;
import net.notaglitch.solarsim.api.sim.CraftHandle;
import net.notaglitch.solarsim.api.sim.EmpireHandle;
import net.notaglitch.solarsim.api.sim.GalaxyHandle;
import net.notaglitch.solarsim.api.sim.StarSystemHandle;

/** Simulation, galaxy lifecycle, economy, technology, craft, diplomacy, and world events. */
public final class SimulationEvents {
    private SimulationEvents() {}

    /** A new galaxy is ready, before {@link GalaxyLoadedEvent}. The game only sends it after generation. */
    public static final class GalaxyCreateEvent extends Event {
        public final GalaxyHandle galaxy;
        public final boolean postGeneration;
        public GalaxyCreateEvent(GalaxyHandle galaxy, boolean postGeneration) {
            this.galaxy = galaxy;
            this.postGeneration = postGeneration;
        }
    }

    /** A galaxy was opened or started, or its mods were changed. */
    public static final class GalaxyLoadedEvent extends Event {
        public final GalaxyHandle galaxy;
        public final EmpireHandle primaryEmpire;
        public final int saveSlot;
        public GalaxyLoadedEvent(GalaxyHandle galaxy, EmpireHandle primaryEmpire, int saveSlot) {
            this.galaxy = galaxy;
            this.primaryEmpire = primaryEmpire;
            this.saveSlot = saveSlot;
        }
    }

    /** The galaxy is about to be saved: the last chance to store something in it. */
    public static final class GalaxySavingEvent extends Event {
        public final GalaxyHandle galaxy;
        public final EmpireHandle primaryEmpire;
        public final int saveSlot;
        public GalaxySavingEvent(GalaxyHandle galaxy, EmpireHandle primaryEmpire, int saveSlot) {
            this.galaxy = galaxy;
            this.primaryEmpire = primaryEmpire;
            this.saveSlot = saveSlot;
        }
    }

    /** Time passed. How often this comes depends on the frame rate and the game speed, so use {@code deltaDays}. */
    public static final class SimulationTickEvent extends Event {
        public final GalaxyHandle galaxy;
        public final EmpireHandle primaryEmpire;
        public final long tickNumber;
        public final double deltaDays;
        public SimulationTickEvent(GalaxyHandle galaxy, EmpireHandle primaryEmpire, long tickNumber, double deltaDays) {
            this.galaxy = galaxy;
            this.primaryEmpire = primaryEmpire;
            this.tickNumber = tickNumber;
            this.deltaDays = deltaDays;
        }
    }

    /** A day ended. Every day is sent once, in order, at any speed. */
    public static final class DayElapsedEvent extends Event {
        public final GalaxyHandle galaxy;
        public final EmpireHandle empire;
        public final long day;
        public DayElapsedEvent(GalaxyHandle galaxy, EmpireHandle empire, long day) {
            this.galaxy = galaxy;
            this.empire = empire;
            this.day = day;
        }
    }

    /** The empire has a new colony, other than by conquest. */
    public static final class ColonyFoundedEvent extends Event {
        public final EmpireHandle empire;
        public final ColonyHandle colony;
        public ColonyFoundedEvent(EmpireHandle empire, ColonyHandle colony) {
            this.empire = empire;
            this.colony = colony;
        }
    }

    /** A world changed hands in a war. Sent instead of {@link ColonyFoundedEvent} and {@link ColonyLostEvent}. */
    public static final class ColonyCapturedEvent extends Event {
        public final EmpireHandle newOwner;
        public final EmpireHandle previousOwner;
        public final ColonyHandle colony;
        public ColonyCapturedEvent(EmpireHandle newOwner, EmpireHandle previousOwner, ColonyHandle colony) {
            this.newOwner = newOwner;
            this.previousOwner = previousOwner;
            this.colony = colony;
        }
    }

    /** A colony is gone, other than by conquest. Reasons: {@code supernova}, {@code star_collision}, {@code impact}, {@code lost}. */
    public static final class ColonyLostEvent extends Event {
        public final EmpireHandle owner;
        public final ColonyHandle colony;
        public final String reason;
        public ColonyLostEvent(EmpireHandle owner, ColonyHandle colony, String reason) {
            this.owner = owner;
            this.colony = colony;
            this.reason = reason == null ? "" : reason;
        }
    }

    /** The player starts research. Cancelling costs nothing. */
    public static final class TechResearchStartEvent extends CancellableEvent {
        public final EmpireHandle empire;
        public final ModId techId;
        public TechResearchStartEvent(EmpireHandle empire, ModId techId) {
            this.empire = empire;
            this.techId = techId;
        }
    }

    /** The empire has a new technology. */
    public static final class TechResearchedEvent extends Event {
        public final EmpireHandle empire;
        public final ModId techId;
        public TechResearchedEvent(EmpireHandle empire, ModId techId) {
            this.empire = empire;
            this.techId = techId;
        }
    }

    /** The player launches a craft, or sends one to another star. Cancelling costs nothing. {@code targetBodyId} is -1 unless the transfer autopilot was given a world. */
    public static final class CraftLaunchedEvent extends CancellableEvent {
        public final EmpireHandle empire;
        public final ModId craftKindId;
        public final int systemId;
        public final int targetBodyId;
        public CraftLaunchedEvent(EmpireHandle empire, ModId craftKindId, int systemId, int targetBodyId) {
            this.empire = empire;
            this.craftKindId = craftKindId;
            this.systemId = systemId;
            this.targetBodyId = targetBodyId;
        }
    }

    /** A craft settled into orbit, or reached another star ({@code body} is null). */
    public static final class CraftArrivedEvent extends Event {
        public final EmpireHandle empire;
        public final CraftHandle craft;
        public final BodyHandle body;
        public CraftArrivedEvent(EmpireHandle empire, CraftHandle craft, BodyHandle body) {
            this.empire = empire;
            this.craft = craft;
            this.body = body;
        }
    }

    /** A craft is gone. Reasons: {@code crash}, {@code supernova}, {@code star_collision}, {@code war}, {@code mod}, {@code lost}. */
    public static final class CraftDestroyedEvent extends Event {
        public final EmpireHandle empire;
        public final CraftHandle craft;
        public final String reason;
        public CraftDestroyedEvent(EmpireHandle empire, CraftHandle craft, String reason) {
            this.empire = empire;
            this.craft = craft;
            this.reason = reason == null ? "" : reason;
        }
    }

    /** A day of fighting at a war's front is about to be worked out. Cancelling makes it a quiet day. */
    public static final class CombatClashEvent extends CancellableEvent {
        public final StarSystemHandle system;
        public final String attackerName;
        public final String defenderName;
        public final double attackerStrength;
        public final double defenderStrength;
        public CombatClashEvent(StarSystemHandle system, String attackerName, String defenderName,
                                double attackerStrength, double defenderStrength) {
            this.system = system;
            this.attackerName = attackerName;
            this.defenderName = defenderName;
            this.attackerStrength = attackerStrength;
            this.defenderStrength = defenderStrength;
        }
    }

    /** The player or another civilization is about to declare war. Cancelling keeps the peace and costs nothing. */
    public static final class WarDeclaredEvent extends CancellableEvent {
        public final String aggressor;
        public final String target;
        public WarDeclaredEvent(String aggressor, String target) {
            this.aggressor = aggressor;
            this.target = target;
        }
    }

    /** The player or another civilization is about to offer peace. */
    public static final class PeaceProposedEvent extends CancellableEvent {
        public final String proposer;
        public final String target;
        public PeaceProposedEvent(String proposer, String target) {
            this.proposer = proposer;
            this.target = target;
        }
    }

    /** Relations changed. States: {@code war}, {@code truce}, {@code peace}, {@code trade}, {@code cohabitation}, {@code gone}. */
    public static final class DiplomacyChangedEvent extends Event {
        public final String empireA;
        public final String empireB;
        public final String newState;
        public DiplomacyChangedEvent(String empireA, String empireB, String newState) {
            this.empireA = empireA;
            this.empireB = empireB;
            this.newState = newState;
        }
    }

    /**
     * Another civilization is about to make a demand of the player. Cancelling costs nothing; they may ask again later.
     * Demands: {@code passage} (free passage through closed gates), {@code supply} (food and volatiles for a world of
     * theirs) and {@code settlers} (room for their people).
     */
    public static final class RivalDemandEvent extends CancellableEvent {
        public final String civilization;
        public final String target;
        public final String demand;
        /** where the world it is about is, or -1 */
        public final int systemId;
        /** units of each resource, or how many settlers; 0 for passage */
        public final double amount;
        public final double daysToAnswer;
        public RivalDemandEvent(String civilization, String target, String demand, int systemId, double amount, double daysToAnswer) {
            this.civilization = civilization;
            this.target = target;
            this.demand = demand;
            this.systemId = systemId;
            this.amount = amount;
            this.daysToAnswer = daysToAnswer;
        }
    }

    /**
     * A demand was answered. Answers: {@code accepted}, {@code settled} (for less, after haggling), and when it was
     * refused or its time ran out, {@code embargoed} or {@code backed_down}. Not sent when they drop it themselves.
     */
    public static final class RivalDemandAnsweredEvent extends Event {
        public final String civilization;
        public final String target;
        public final String demand;
        public final String answer;
        public RivalDemandAnsweredEvent(String civilization, String target, String demand, String answer) {
            this.civilization = civilization;
            this.target = target;
            this.demand = demand;
            this.answer = answer;
        }
    }

    /** The empire reached one of its goals. */
    public static final class GoalCompletedEvent extends Event {
        public final EmpireHandle empire;
        public final int goalIndex;
        public final String goalName;
        public GoalCompletedEvent(EmpireHandle empire, int goalIndex, String goalName) {
            this.empire = empire;
            this.goalIndex = goalIndex;
            this.goalName = goalName;
        }
    }

    /** The Ascension Gate is complete. */
    public static final class AscensionVictoryEvent extends Event {
        public final EmpireHandle empire;
        public final long day;
        public AscensionVictoryEvent(EmpireHandle empire, long day) {
            this.empire = empire;
            this.day = day;
        }
    }

    /** Pirates are about to send a raider to a system. {@code severity} is the raiders already out, plus one. */
    public static final class PirateRaidEvent extends CancellableEvent {
        public final StarSystemHandle system;
        public final double severity;
        public PirateRaidEvent(StarSystemHandle system, double severity) {
            this.system = system;
            this.severity = severity;
        }
    }

    /** A star is about to act up. Types: {@code flare}, {@code great_storm}, {@code supernova}, {@code starquake}. Cancelling prevents it. */
    public static final class HazardTriggeredEvent extends CancellableEvent {
        public final StarSystemHandle system;
        public final String hazardType;
        public HazardTriggeredEvent(StarSystemHandle system, String hazardType) {
            this.system = system;
            this.hazardType = hazardType;
        }
    }

    /**
     * The player is about to build or improve something on a world. Cancelling prevents it and costs nothing.
     * Ids as in {@code ColonyHandle.buildingLevel}. What a drop pod carries was decided at launch, so it isn't asked again.
     */
    public static final class ConstructionStartEvent extends CancellableEvent {
        public final EmpireHandle empire;
        public final ColonyHandle colony;
        public final ModId buildingId;
        /** the level it will have */
        public final int level;
        public ConstructionStartEvent(EmpireHandle empire, ColonyHandle colony, ModId buildingId, int level) {
            this.empire = empire;
            this.colony = colony;
            this.buildingId = buildingId;
            this.level = level;
        }
    }

    /** The player is about to trade. Cancelling prevents it. */
    public static final class TradeEvent extends CancellableEvent {
        public final EmpireHandle empire;
        /** {@code market}, or the merchant's name */
        public final String partner;
        public final ModId resourceId;
        public final boolean buying;
        public final double amount;
        public final double credits;
        public TradeEvent(EmpireHandle empire, String partner, ModId resourceId, boolean buying, double amount, double credits) {
            this.empire = empire;
            this.partner = partner;
            this.resourceId = resourceId;
            this.buying = buying;
            this.amount = amount;
            this.credits = credits;
        }
    }

    /** The player is about to sign a treaty with another civilization, whoever proposed it. Cancelling prevents it and costs nothing. */
    public static final class TreatySigningEvent extends CancellableEvent {
        public final EmpireHandle empire;
        public final net.notaglitch.solarsim.api.sim.RivalHandle partner;
        public final net.notaglitch.solarsim.api.sim.RivalHandle.Treaty treaty;
        public TreatySigningEvent(EmpireHandle empire, net.notaglitch.solarsim.api.sim.RivalHandle partner,
                                  net.notaglitch.solarsim.api.sim.RivalHandle.Treaty treaty) {
            this.empire = empire;
            this.partner = partner;
            this.treaty = treaty;
        }
    }

    /** The galaxy's game mode has been won or lost. */
    public static final class GameModeEndedEvent extends Event {
        public final EmpireHandle empire;
        public final ModId gameModeId;
        public final boolean won;
        public GameModeEndedEvent(EmpireHandle empire, ModId gameModeId, boolean won) {
            this.empire = empire;
            this.gameModeId = gameModeId;
            this.won = won;
        }
    }

    /** A quest has begun, moved on or ended. */
    public static final class QuestChangedEvent extends Event {
        public final EmpireHandle empire;
        public final ModId questId;
        /** the stage it is in now, or {@code done} or {@code failed} */
        public final String stage;
        public QuestChangedEvent(EmpireHandle empire, ModId questId, String stage) {
            this.empire = empire;
            this.questId = questId;
            this.stage = stage;
        }
    }

    /** Another civilization has appeared in a galaxy under way. */
    public static final class CivilizationAppearedEvent extends Event {
        public final EmpireHandle empire;
        public final net.notaglitch.solarsim.api.sim.RivalHandle rival;
        public CivilizationAppearedEvent(EmpireHandle empire, net.notaglitch.solarsim.api.sim.RivalHandle rival) {
            this.empire = empire;
            this.rival = rival;
        }
    }

    /** The empire has found a people without space travel. */
    public static final class NativesMetEvent extends Event {
        public final EmpireHandle empire;
        public final net.notaglitch.solarsim.api.sim.NativeHandle people;
        public NativesMetEvent(EmpireHandle empire, net.notaglitch.solarsim.api.sim.NativeHandle people) {
            this.empire = empire;
            this.people = people;
        }
    }

    /** A people without space travel has entered a new age, or is something else to the empire than before. */
    public static final class NativesChangedEvent extends Event {
        public final EmpireHandle empire;
        public final net.notaglitch.solarsim.api.sim.NativeHandle people;
        public NativesChangedEvent(EmpireHandle empire, net.notaglitch.solarsim.api.sim.NativeHandle people) {
            this.empire = empire;
            this.people = people;
        }
    }

    /** An age before space travel has begun, or {@code solarsim:planetary} once they are over. */
    public static final class AgeBeganEvent extends Event {
        public final EmpireHandle empire;
        public final ModId ageId;
        public AgeBeganEvent(EmpireHandle empire, ModId ageId) {
            this.empire = empire;
            this.ageId = ageId;
        }
    }

    /** A city was founded, or before space travel a settlement. Those that grow by themselves aren't told of. */
    public static final class CityFoundedEvent extends Event {
        public final EmpireHandle empire;
        public final net.notaglitch.solarsim.api.sim.CityHandle city;
        public CityFoundedEvent(EmpireHandle empire, net.notaglitch.solarsim.api.sim.CityHandle city) {
            this.empire = empire;
            this.city = city;
        }
    }

    /** Something has happened in the family that leads before space travel. */
    public static final class FamilyChangedEvent extends Event {
        /** BIRTH: a child was born; WEDDING: a partner was found; NEW_HEAD: an heir leads now */
        public enum Change { BIRTH, WEDDING, NEW_HEAD }

        public final EmpireHandle empire;
        public final net.notaglitch.solarsim.api.sim.FamilyHandle family;
        public final Change change;
        /** the child, the partner, or whoever leads now */
        public final net.notaglitch.solarsim.api.sim.Person person;
        public FamilyChangedEvent(EmpireHandle empire, net.notaglitch.solarsim.api.sim.FamilyHandle family, Change change, net.notaglitch.solarsim.api.sim.Person person) {
            this.empire = empire;
            this.family = family;
            this.change = change;
            this.person = person;
        }
    }
}
