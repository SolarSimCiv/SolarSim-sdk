package net.notaglitch.solarsim.api.script;

import java.util.List;
import java.util.function.Consumer;
import net.notaglitch.solarsim.api.event.CancellableEvent;
import net.notaglitch.solarsim.api.event.Event;
import net.notaglitch.solarsim.api.event.EventBus;
import net.notaglitch.solarsim.api.event.SimulationEvents.*;
import net.notaglitch.solarsim.api.script.ScriptWorld.Facts;

import static net.notaglitch.solarsim.api.script.ScriptWorld.*;

/** The events scripts can listen to. Every one but the tick, which comes as often as a device manages. */
final class ScriptEvents {
    private ScriptEvents() {}

    static final List<String> NAMES = List.of("started", "galaxy_created", "galaxy_loaded", "galaxy_saving", "day", "colony_founded", "colony_captured", "colony_lost",
            "research", "researched", "launch", "craft_arrived", "craft_destroyed", "battle", "war", "peace", "relations", "demand", "demand_answered",
            "goal", "victory", "raid", "hazard", "build", "trade", "treaty", "mode_ended", "quest", "civilization", "native_met", "native_changed", "age_began",
            "city_founded", "family_changed");

    /** those that are asked first, and can be cancelled */
    static final List<String> ASKED = List.of("research", "launch", "battle", "war", "peace", "demand", "raid", "hazard", "build", "trade", "treaty");

    private interface Tell<T> { void facts(T e, Facts f); }

    private static <T extends Event> void on(EventBus bus, Class<T> type, String name, Consumer<Object> listener, Tell<T> tell) {
        bus.subscribe(type, e -> {
            Facts f = new Facts(name);
            if (e instanceof CancellableEvent) f.cancels = (CancellableEvent) e;
            tell.facts(e, f);
            listener.accept(f);
        });
    }

    static void listen(EventBus bus, String name, Consumer<Object> to) {
        switch (name) {
            case "galaxy_created": on(bus, GalaxyCreateEvent.class, name, to, (e, f) -> {}); break;
            case "galaxy_loaded": on(bus, GalaxyLoadedEvent.class, name, to, (e, f) -> {}); break;
            case "galaxy_saving": on(bus, GalaxySavingEvent.class, name, to, (e, f) -> {}); break;
            case "day": on(bus, DayElapsedEvent.class, name, to, (e, f) -> f.with("day", n(e.day))); break;
            case "colony_founded": on(bus, ColonyFoundedEvent.class, name, to, (e, f) -> f.with("colony", colony(e.colony))); break;
            case "colony_captured": on(bus, ColonyCapturedEvent.class, name, to, (e, f) -> f.with("colony", colony(e.colony))
                    .with("newOwner", empire(e.newOwner)).with("previousOwner", empire(e.previousOwner))); break;
            case "colony_lost": on(bus, ColonyLostEvent.class, name, to, (e, f) -> f.with("colony", colony(e.colony)).with("reason", e.reason)); break;
            case "research": on(bus, TechResearchStartEvent.class, name, to, (e, f) -> f.with("tech", e.techId.toString())); break;
            case "researched": on(bus, TechResearchedEvent.class, name, to, (e, f) -> f.with("tech", e.techId.toString())); break;
            case "launch": on(bus, CraftLaunchedEvent.class, name, to, (e, f) -> f.with("type", e.craftKindId.toString()).with("system", n(e.systemId)).with("body", n(e.targetBodyId))); break;
            case "craft_arrived": on(bus, CraftArrivedEvent.class, name, to, (e, f) -> f.with("craft", craft(e.craft)).with("world", world(e.body))); break;
            case "craft_destroyed": on(bus, CraftDestroyedEvent.class, name, to, (e, f) -> f.with("craft", craft(e.craft)).with("reason", e.reason)); break;
            case "battle": on(bus, CombatClashEvent.class, name, to, (e, f) -> f.with("system", system(e.system)).with("attacker", e.attackerName).with("defender", e.defenderName)
                    .with("attackerStrength", n(e.attackerStrength)).with("defenderStrength", n(e.defenderStrength))); break;
            case "war": on(bus, WarDeclaredEvent.class, name, to, (e, f) -> f.with("aggressor", e.aggressor).with("target", e.target)); break;
            case "peace": on(bus, PeaceProposedEvent.class, name, to, (e, f) -> f.with("proposer", e.proposer).with("target", e.target)); break;
            case "relations": on(bus, DiplomacyChangedEvent.class, name, to, (e, f) -> f.with("civilization", e.empireB).with("state", e.newState)); break;
            case "demand": on(bus, RivalDemandEvent.class, name, to, (e, f) -> f.with("civilization", e.civilization).with("demand", e.demand).with("system", n(e.systemId))
                    .with("amount", n(e.amount)).with("daysToAnswer", n(e.daysToAnswer))); break;
            case "demand_answered": on(bus, RivalDemandAnsweredEvent.class, name, to, (e, f) -> f.with("civilization", e.civilization).with("demand", e.demand).with("answer", e.answer)); break;
            case "goal": on(bus, GoalCompletedEvent.class, name, to, (e, f) -> f.with("goal", n(e.goalIndex)).with("name", e.goalName)); break;
            case "victory": on(bus, AscensionVictoryEvent.class, name, to, (e, f) -> f.with("day", n(e.day))); break;
            case "raid": on(bus, PirateRaidEvent.class, name, to, (e, f) -> f.with("system", system(e.system)).with("severity", n(e.severity))); break;
            case "hazard": on(bus, HazardTriggeredEvent.class, name, to, (e, f) -> f.with("system", system(e.system)).with("type", e.hazardType)); break;
            case "build": on(bus, ConstructionStartEvent.class, name, to, (e, f) -> f.with("colony", colony(e.colony)).with("building", e.buildingId.toString()).with("level", n(e.level))); break;
            case "trade": on(bus, TradeEvent.class, name, to, (e, f) -> f.with("partner", e.partner).with("resource", e.resourceId.toString()).with("buying", e.buying)
                    .with("amount", n(e.amount)).with("credits", n(e.credits))); break;
            case "treaty": on(bus, TreatySigningEvent.class, name, to, (e, f) -> f.with("partner", rival(e.partner)).with("treaty", lower(e.treaty.name()))); break;
            case "mode_ended": on(bus, GameModeEndedEvent.class, name, to, (e, f) -> f.with("mode", e.gameModeId.toString()).with("won", e.won)); break;
            case "quest": on(bus, QuestChangedEvent.class, name, to, (e, f) -> f.with("quest", e.questId.toString()).with("stage", e.stage)); break;
            case "civilization": on(bus, CivilizationAppearedEvent.class, name, to, (e, f) -> f.with("rival", rival(e.rival))); break;
            case "native_met": on(bus, NativesMetEvent.class, name, to, (e, f) -> f.with("people", people(e.people))); break;
            case "native_changed": on(bus, NativesChangedEvent.class, name, to, (e, f) -> f.with("people", people(e.people))); break;
            case "age_began": on(bus, AgeBeganEvent.class, name, to, (e, f) -> f.with("age", e.ageId.toString())); break;
            case "city_founded": on(bus, CityFoundedEvent.class, name, to, (e, f) -> f.with("city", city(e.city))); break;
            case "family_changed": on(bus, FamilyChangedEvent.class, name, to, (e, f) -> f.with("change", lower(e.change.name())).with("person", person(e.person)).with("family", family(e.family))); break;
            default: throw new ScriptException("There is no event " + name);
        }
    }

    private static String lower(String s) { return s.toLowerCase(java.util.Locale.ROOT); }
}
