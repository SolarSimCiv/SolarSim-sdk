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

    public static final class GalaxyCreateEvent extends Event {
        public final GalaxyHandle galaxy;
        public final boolean postGeneration;
        public GalaxyCreateEvent(GalaxyHandle galaxy, boolean postGeneration) {
            this.galaxy = galaxy;
            this.postGeneration = postGeneration;
        }
    }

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

    public static final class ColonyFoundedEvent extends Event {
        public final EmpireHandle empire;
        public final ColonyHandle colony;
        public ColonyFoundedEvent(EmpireHandle empire, ColonyHandle colony) {
            this.empire = empire;
            this.colony = colony;
        }
    }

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

    public static final class TechResearchStartEvent extends CancellableEvent {
        public final EmpireHandle empire;
        public final ModId techId;
        public TechResearchStartEvent(EmpireHandle empire, ModId techId) {
            this.empire = empire;
            this.techId = techId;
        }
    }

    public static final class TechResearchedEvent extends Event {
        public final EmpireHandle empire;
        public final ModId techId;
        public TechResearchedEvent(EmpireHandle empire, ModId techId) {
            this.empire = empire;
            this.techId = techId;
        }
    }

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

    public static final class WarDeclaredEvent extends CancellableEvent {
        public final String aggressor;
        public final String target;
        public WarDeclaredEvent(String aggressor, String target) {
            this.aggressor = aggressor;
            this.target = target;
        }
    }

    public static final class PeaceProposedEvent extends CancellableEvent {
        public final String proposer;
        public final String target;
        public PeaceProposedEvent(String proposer, String target) {
            this.proposer = proposer;
            this.target = target;
        }
    }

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

    public static final class AscensionVictoryEvent extends Event {
        public final EmpireHandle empire;
        public final long day;
        public AscensionVictoryEvent(EmpireHandle empire, long day) {
            this.empire = empire;
            this.day = day;
        }
    }

    public static final class PirateRaidEvent extends CancellableEvent {
        public final StarSystemHandle system;
        public final double severity;
        public PirateRaidEvent(StarSystemHandle system, double severity) {
            this.system = system;
            this.severity = severity;
        }
    }

    public static final class HazardTriggeredEvent extends CancellableEvent {
        public final StarSystemHandle system;
        public final String hazardType;
        public HazardTriggeredEvent(StarSystemHandle system, String hazardType) {
            this.system = system;
            this.hazardType = hazardType;
        }
    }
}
