package net.notaglitch.solarsim.api.script;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.event.CancellableEvent;
import net.notaglitch.solarsim.api.registry.WorldGenDef;
import net.notaglitch.solarsim.api.sim.*;

/** The game's handles as scripts see them. The names here are part of the script API: add, but don't rename. */
final class ScriptWorld {
    private ScriptWorld() {}

    /** a few values under their names, as events and calculations bring them */
    static final class Facts extends ScriptObject {
        private final String kind;
        private final Map<String, Object> all = new LinkedHashMap<>();
        CancellableEvent cancels;
        Facts(String kind) { this.kind = kind; }
        Facts with(String name, Object v) { all.put(name, v); return this; }
        @Override String kind() { return kind; }
        @Override Object get(String name) {
            if (name.equals("cancelled") && cancels != null) return cancels.isCancelled();
            return all.containsKey(name) ? all.get(name) : UNKNOWN;
        }
        @Override Object call(String name, ScriptArgs a) {
            if (!name.equals("cancel")) return UNKNOWN;
            if (cancels == null) throw new ScriptException("A " + kind + " has already happened and can't be cancelled");
            a.count(0, 1);
            if (a.count() == 1) cancels.cancel(a.text(0)); else cancels.cancel();
            return null;
        }
    }

    static Double n(double d) { return d; }
    private static String s(ModId id) { return id == null ? null : id.toString(); }
    private static String s(Optional<ModId> id) { return id.map(ModId::toString).orElse(null); }

    private static <T> ScriptList list(Iterable<T> all, Function<T, Object> as) {
        ScriptList l = new ScriptList();
        for (T x : all) l.add(as.apply(x));
        return l;
    }

    /** in order of name: some maps come in another order each time */
    private static ScriptMap map(Map<ModId, ?> all) {
        TreeMap<String, Object> in = new TreeMap<>();
        for (Map.Entry<ModId, ?> e : all.entrySet()) in.put(e.getKey().toString(), e.getValue());
        ScriptMap m = new ScriptMap();
        for (Map.Entry<String, Object> e : in.entrySet()) m.put(e.getKey(), e.getValue());
        return m;
    }

    static Object empire(EmpireHandle h) { return h == null ? null : new Empire(h); }
    static Object colony(ColonyHandle h) { return h == null ? null : new Colony(h); }
    static Object craft(CraftHandle h) { return h == null ? null : new Craft(h); }
    static Object rival(RivalHandle h) { return h == null ? null : new Rival(h); }
    static Object people(NativeHandle h) { return h == null ? null : new People(h); }
    static Object system(StarSystemHandle h) { return h == null ? null : new Star(h); }
    static Object world(BodyHandle h) { return h == null ? null : new World(h); }
    static Object city(CityHandle h) { return h == null ? null : new City(h); }
    static Object family(FamilyHandle h) { return h == null ? null : new Family(h); }
    static Object person(Person p) {
        return p == null ? null : new ScriptMap().put("id", n(p.id())).put("name", p.name()).put("kind", p.kind()).put("sub", p.sub()).put("people", s(p.people())).put("from", p.from());
    }
    private static Object result(OrderResult r) { return new ScriptMap().put("done", r.done()).put("message", r.message()); }
    private static Object point(MapPoint p) { return p == null ? null : new ScriptMap().put("longitude", n(p.longitude())).put("latitude", n(p.latitude())); }

    private static Object motion(Optional<Motion> m) {
        if (!m.isPresent()) return null;
        Motion v = m.get();
        return new ScriptMap().put("x", n(v.x())).put("y", n(v.y())).put("vx", n(v.vx())).put("vy", n(v.vy())).put("mass", n(v.mass()));
    }

    private static String type(int t) { return WorldGenDef.WORLDS.get(Math.max(0, Math.min(WorldGenDef.WORLDS.size() - 1, t))); }

    static final class Galaxy extends ScriptObject {
        private final GalaxyHandle h;
        Galaxy(GalaxyHandle h) { this.h = h; }
        @Override String kind() { return "galaxy"; }
        @Override String key() { return ""; }
        @Override Object get(String name) {
            switch (name) {
                case "name": return h.name();
                case "seed": return Long.toString(h.seed()); // too long for a number
                case "systems": return list(h.systems(), ScriptWorld::system);
                case "systemCount": return n(h.systemCount());
                case "rivals": return list(h.rivals(), ScriptWorld::rival);
                case "natives": return list(h.natives(), ScriptWorld::people);
                case "gameMode": return s(h.gameMode());
                case "worldGen": return s(h.worldGen());
                case "quests": return map(h.quests());
                default: return UNKNOWN;
            }
        }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "system": a.count(1, 1); return system(h.system(a.whole(0)).orElse(null));
                case "find": a.count(1, 1); return system(h.findSystemByName(a.text(0)).orElse(null));
                case "spawnCivilization": a.count(1, 1); return rival(h.spawnCivilization(a.id(0)).orElse(null));
                case "startQuest": a.count(1, 1); return h.startQuest(a.id(0));
                case "setQuestStage": a.count(2, 2); return h.setQuestStage(a.id(0), a.text(1));
                case "setField": { // id, system, {body, x, y, pull, drag, radius}
                    a.count(3, 3);
                    if (!(a.any(2) instanceof ScriptMap)) throw new ScriptException("setField() needs a map as value 3");
                    Map<String, Object> f = ((ScriptMap) a.any(2)).items;
                    Object body = f.get("body");
                    if (body != null && !(body instanceof String)) throw new ScriptException("A field's body is a name");
                    h.setForceField(new ForceField(a.id(0), a.whole(1), (String) body, number(f, "x"), number(f, "y"), number(f, "pull"), number(f, "drag"), number(f, "radius")));
                    return null;
                }
                case "removeField": a.count(2, 2); return h.removeForceField(a.whole(1), a.id(0));
                default: return UNKNOWN;
            }
        }
    }

    private static double number(Map<String, Object> of, String name) {
        Object v = of.get(name);
        if (v == null) return 0;
        if (!(v instanceof Double)) throw new ScriptException(name + " must be a number, not " + ScriptText.kind(v));
        return (Double) v;
    }

    private static ModifierKey modifierKey(String s) {
        for (ModifierKey k : ModifierKey.values()) if (k.name().equalsIgnoreCase(s)) return k;
        throw new ScriptException("There is no modifier " + s);
    }

    private static final class Empire extends ScriptObject {
        private final EmpireHandle h;
        Empire(EmpireHandle h) { this.h = h; }
        @Override String kind() { return "empire"; }
        @Override String key() { return h.name(); }
        @Override Object get(String name) {
            switch (name) {
                case "name": return h.name();
                case "species": return s(h.speciesId());
                case "day": return n(h.day());
                case "won": return h.hasWon();
                case "resources": return map(h.allResources());
                case "population": return n(h.totalPopulation());
                case "colonySystems": return n(h.colonySystems());
                case "colonies": return list(h.colonies(), ScriptWorld::colony);
                case "craft": return list(h.craft(), ScriptWorld::craft);
                case "techs": return list(h.researchedTechs(), ModId::toString);
                case "warships": return n(h.warships());
                case "reputation": return n(h.reputation());
                case "commander": return person(h.commander().orElse(null));
                case "family": return family(h.family().orElse(null));
                case "cities": return list(h.cities(), ScriptWorld::city);
                case "goals": return list(h.completedGoals(), g -> n(g));
                case "gateProgress": return n(h.gateProgress());
                case "research": {
                    ResearchStatus r = h.research().orElse(null);
                    return r == null ? null : new ScriptMap().put("tech", s(r.techId())).put("done", n(r.workDone())).put("needed", n(r.workNeeded()));
                }
                case "supplyLines": return list(h.supplyLines(), l -> new ScriptMap().put("from", n(l.fromSystem())).put("to", n(l.toSystem())).put("jumps", n(l.jumps())));
                case "cargoShips": return list(h.cargoShips(), c -> new ScriptMap().put("name", c.name()).put("kind", c.kind()).put("home", n(c.homeSystem()))
                        .put("destination", n(c.destination())).put("state", c.state()).put("daysLeft", n(c.daysLeft())).put("cargo", n(c.cargo())));
                default: return UNKNOWN;
            }
        }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "resource": a.count(1, 1); return n(h.resource(a.id(0)));
                case "add": a.count(2, 2); h.addResource(a.id(0), a.num(1)); return null;
                case "set": a.count(2, 2); h.setResource(a.id(0), a.num(1)); return null;
                case "spend": a.count(2, 2); return h.consumeResource(a.id(0), a.num(1));
                case "rate": a.count(1, 1); return n(h.dailyRate(a.id(0)));
                case "price": a.count(1, 1); return n(h.marketPrice(a.id(0)));
                case "setPrice": a.count(2, 2); h.setMarketPrice(a.id(0), a.num(1)); return null;
                case "hasTech": a.count(1, 1); return h.hasTech(a.id(0));
                case "unlockTech": a.count(1, 1); h.unlockTech(a.id(0)); return null;
                case "addResearchWork": a.count(1, 1); h.addResearchWork(a.num(0)); return null;
                case "modifier": a.count(1, 1); return n(h.modifier(modifierKey(a.text(0))));
                case "setModifier": a.count(3, 3); h.addModifier(a.id(0), modifierKey(a.text(1)), a.num(2)); return null;
                case "removeModifier": a.count(2, 2); h.removeModifier(a.id(0), modifierKey(a.text(1))); return null;
                case "setWarships": a.count(1, 1); h.setWarships(a.num(0)); return null;
                case "setReputation": a.count(1, 1); h.setReputation(a.num(0)); return null;
                case "sendCargoShip": a.count(2, 2); return h.sendCargoShip(a.text(0), a.whole(1));
                case "foundColony": a.count(3, 3); return colony(h.foundColony(a.whole(0), a.whole(1), a.num(2)).orElse(null));
                case "declareVictory": a.count(0, 0); h.declareVictory(); return null;
                default: return UNKNOWN;
            }
        }
    }

    private static final class Colony extends ScriptObject {
        private final ColonyHandle h;
        Colony(ColonyHandle h) { this.h = h; }
        @Override String kind() { return "colony"; }
        @Override String key() { return h.systemId() + "|" + h.bodyName(); }
        @Override Object get(String name) {
            switch (name) {
                case "name": return h.bodyName();
                case "system": return n(h.systemId());
                case "body": return n(h.bodyIndex());
                case "population": return n(h.population());
                case "capacity": return n(h.maxPopulation());
                case "morale": return n(h.morale());
                case "settled": return h.isSettled();
                case "supplied": return h.isSupplied();
                case "pollution": return n(h.pollution());
                case "customRates": return map(h.customDailyRates());
                case "cities": return list(h.cities(), ScriptWorld::city);
                case "cityCost": return map(h.cityCost());
                default: return UNKNOWN;
            }
        }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "findCityPlace": a.count(2, 2); return point(h.findCityPlace(new MapPoint(a.num(0), a.num(1))).orElse(null));
                case "foundCity": a.count(2, 2); return result(h.foundCity(new MapPoint(a.num(0), a.num(1))));
                case "addPopulation": a.count(1, 1); h.addPopulation(a.num(0)); return null;
                case "setMorale": a.count(1, 1); h.setMorale(a.num(0)); return null;
                case "setRate": a.count(2, 2); h.setCustomDailyRate(a.id(0), a.num(1)); return null;
                case "stock": a.count(1, 1); return n(h.localStock(a.id(0)));
                case "net": a.count(1, 1); return n(h.dailyNet(a.id(0)));
                case "level": a.count(1, 1); return n(h.buildingLevel(a.id(0)));
                case "maxLevel": a.count(1, 1); return n(h.maxBuildingLevel(a.id(0)));
                case "setLevel": a.count(2, 2); h.setBuildingLevel(a.id(0), a.whole(1)); return null;
                default: return UNKNOWN;
            }
        }
    }

    private static final class City extends ScriptObject {
        private final CityHandle h;
        City(CityHandle h) { this.h = h; }
        @Override String kind() { return "city"; }
        @Override String key() { return h.systemId() + "|" + h.bodyName() + "|" + h.name(); }
        @Override Object get(String name) {
            switch (name) {
                case "name": return h.name();
                case "system": return n(h.systemId());
                case "world": return h.bodyName();
                case "longitude": return n(h.place().longitude());
                case "latitude": return n(h.place().latitude());
                case "country": return h.country();
                case "capital": return h.capital();
                case "founded": return h.founded();
                case "population": return n(h.population());
                case "size": return h.size();
                case "canBeZoned": return h.canBeZoned();
                case "districts": return list(h.districts(), z -> z);
                case "lots": return list(h.lots(), l -> new ScriptMap().put("id", n(l.id())).put("column", n(l.column())).put("row", n(l.row())).put("side", l.side())
                        .put("district", n(l.district())).put("zone", l.zone()).put("built", n(l.built())));
                case "roads": return list(h.drawnRoads(), r -> new ScriptMap().put("across", r.across()).put("column", n(r.column())).put("row", n(r.row())));
                case "roadLimit": return n(h.roadLimit());
                default: return UNKNOWN;
            }
        }
        private static ScriptList items(ScriptArgs a, int i, String of) {
            if (!(a.any(i) instanceof ScriptList)) throw new ScriptException("This needs a list of " + of);
            return (ScriptList) a.any(i);
        }
        private static int whole(Object v, String what) {
            if (!(v instanceof Double) || (Double) v != Math.floor((Double) v) || Math.abs((Double) v) > 1e9) throw new ScriptException(what + " must be a whole number, not " + ScriptText.kind(v));
            return (int) (double) (Double) v;
        }
        private static List<CityRoad> roads(ScriptArgs a) {
            a.count(1, 1);
            List<CityRoad> out = new ArrayList<>();
            for (Object o : items(a, 0, "roads").items) {
                if (!(o instanceof ScriptMap)) throw new ScriptException("A road is a map such as {across: true, column: 3, row: 0}");
                Map<String, Object> m = ((ScriptMap) o).items;
                if (!(m.get("across") instanceof Boolean)) throw new ScriptException("A road's across is true or false");
                out.add(new CityRoad((Boolean) m.get("across"), whole(m.get("column"), "A road's column"), whole(m.get("row"), "A road's row")));
            }
            return out;
        }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "zoneDistricts": {
                    a.count(1, 1);
                    List<String> z = new ArrayList<>();
                    for (Object o : items(a, 0, "zones").items) {
                        if (!(o instanceof String)) throw new ScriptException("A zone is a name, not " + ScriptText.kind(o));
                        z.add((String) o);
                    }
                    return result(h.zoneDistricts(z));
                }
                case "zoneLots": {
                    a.count(2, 2);
                    List<Integer> ids = new ArrayList<>();
                    for (Object o : items(a, 1, "lots' ids").items) ids.add(whole(o, "A lot's id"));
                    return result(h.zoneLots(a.text(0), ids));
                }
                case "balance": a.count(0, 0); return result(h.balance());
                case "drawRoads": return result(h.drawRoads(roads(a)));
                case "removeRoads": return result(h.removeRoads(roads(a)));
                default: return UNKNOWN;
            }
        }
    }

    private static final class Family extends ScriptObject {
        private final FamilyHandle h;
        Family(FamilyHandle h) { this.h = h; }
        @Override String kind() { return "family"; }
        @Override String key() { return ""; }
        @Override Object get(String name) {
            switch (name) {
                case "leads": return h.leads();
                case "generation": return n(h.generation());
                case "heads": return list(h.heads(), ScriptWorld::person);
                case "partner": return person(h.partner().orElse(null));
                case "children": return list(h.children(), ScriptWorld::person);
                case "heir": return person(h.heir().orElse(null));
                case "suitors": return list(h.suitors(), ScriptWorld::person);
                case "timeGone": return n(h.timeGone());
                default: return UNKNOWN;
            }
        }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "choosePartner": a.count(1, 1); return result(h.choosePartner(a.number(0)));
                case "letFamilyChoose": a.count(0, 0); return result(h.letFamilyChoose());
                case "chooseHeir": a.count(1, 1); return result(h.chooseHeir(a.number(0)));
                default: return UNKNOWN;
            }
        }
    }

    private static final class Craft extends ScriptObject {
        private final CraftHandle h;
        Craft(CraftHandle h) { this.h = h; }
        @Override String kind() { return "craft"; }
        @Override String key() { return h.id(); }
        @Override Object get(String name) {
            switch (name) {
                case "id": return h.id();
                case "type": return s(h.kindId());
                case "system": return n(h.systemId());
                case "body": return n(h.targetBodyIndex());
                case "fuel": return n(h.fuel());
                case "hull": return n(h.hull());
                case "station": return h.isStation();
                case "motion": return motion(h.motion());
                case "orbit": {
                    OrbitInfo o = h.orbit().orElse(null);
                    return o == null ? null : new ScriptMap().put("around", o.around()).put("size", n(o.semiMajorAxis())).put("eccentricity", n(o.eccentricity()))
                            .put("nearest", n(o.periapsis())).put("farthest", n(o.apoapsis())).put("locked", o.locked());
                }
                default: return UNKNOWN;
            }
        }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "setHull": a.count(1, 1); h.setHull(a.num(0)); return null;
                case "setFuel": a.count(1, 1); h.setFuel(a.num(0)); return null;
                case "push": a.count(2, 2); return h.push(a.num(0), a.num(1));
                default: return UNKNOWN;
            }
        }
    }

    private static final class Rival extends ScriptObject {
        private final RivalHandle h;
        Rival(RivalHandle h) { this.h = h; }
        @Override String kind() { return "rival"; }
        @Override String key() { return "" + h.id(); }
        @Override Object get(String name) {
            switch (name) {
                case "id": return n(h.id());
                case "name": return h.name();
                case "species": return s(h.speciesId());
                case "met": return h.met();
                case "gone": return h.gone();
                case "home": return n(h.homeSystem());
                case "population": return n(h.population());
                case "colonies": return list(h.colonies(), ScriptWorld::colony);
                case "techAge": return n(h.techAge());
                case "attitude": return n(h.attitude());
                case "relation": return h.relation();
                case "atWar": return h.atWar();
                case "warships": return n(h.warships());
                case "weariness": return n(h.weariness());
                case "siege": return n(h.siege());
                case "stance": return n(h.stance());
                case "role": return s(h.role());
                case "civilization": return s(h.civilizationId());
                default: return UNKNOWN;
            }
        }
        private static RivalHandle.Treaty treaty(String s) {
            for (RivalHandle.Treaty t : RivalHandle.Treaty.values()) if (t.name().equalsIgnoreCase(s)) return t;
            throw new ScriptException("There is no treaty " + s + ": trade, cohabitation or passage");
        }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "setTechAge": a.count(1, 1); h.setTechAge(a.num(0)); return null;
                case "setAttitude": a.count(1, 1); h.setAttitude(a.num(0)); return null;
                case "setWarships": a.count(1, 1); h.setWarships(a.num(0)); return null;
                case "hasTreaty": a.count(1, 1); return h.hasTreaty(treaty(a.text(0)));
                case "setTreaty": a.count(2, 2); return h.setTreaty(treaty(a.text(0)), a.bool(1));
                case "startWar": a.count(1, 1); return h.startWar(a.bool(0));
                case "makePeace": a.count(0, 0); h.makePeace(); return null;
                case "setRole": a.count(1, 1); h.setRole(a.any(0) == null ? null : a.id(0)); return null;
                default: return UNKNOWN;
            }
        }
    }

    private static final class People extends ScriptObject {
        private final NativeHandle h;
        People(NativeHandle h) { this.h = h; }
        @Override String kind() { return "native people"; }
        @Override String key() { return "" + h.id(); }
        @Override Object get(String name) {
            switch (name) {
                case "id": return n(h.id());
                case "name": return h.name();
                case "species": return s(h.speciesId());
                case "met": return h.met();
                case "system": return n(h.systemId());
                case "world": return h.bodyName();
                case "population": return n(h.population());
                case "age": return n(h.age());
                case "ageName": return h.ageName();
                case "attitude": return n(h.attitude());
                case "unrest": return n(h.unrest());
                case "relation": return lower(h.relation());
                case "native": return s(h.nativeId());
                default: return UNKNOWN;
            }
        }
        private static String lower(NativeHandle.Relation r) { return r.name().toLowerCase(java.util.Locale.ROOT); }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "setPopulation": a.count(1, 1); h.setPopulation(a.num(0)); return null;
                case "setAge": a.count(1, 1); h.setAge(a.num(0)); return null;
                case "setAttitude": a.count(1, 1); h.setAttitude(a.num(0)); return null;
                case "setUnrest": a.count(1, 1); h.setUnrest(a.num(0)); return null;
                case "setRelation": {
                    a.count(1, 1);
                    for (NativeHandle.Relation r : NativeHandle.Relation.values()) if (lower(r).equals(a.text(0))) return h.setRelation(r);
                    throw new ScriptException("There is no relation " + a.text(0) + ": neutral, studied, trading, allied, subjugated or joined");
                }
                default: return UNKNOWN;
            }
        }
    }

    private static final class Star extends ScriptObject {
        private final StarSystemHandle h;
        Star(StarSystemHandle h) { this.h = h; }
        @Override String kind() { return "system"; }
        @Override String key() { return "" + h.id(); }
        @Override Object get(String name) {
            switch (name) {
                case "id": return n(h.id());
                case "name": return h.name();
                case "x": return n(h.x());
                case "y": return n(h.y());
                case "starType": return n(h.starType());
                case "hazard": return h.isHazard();
                case "visited": return h.isVisited();
                case "worlds": return list(h.bodies(), ScriptWorld::world);
                case "neighbors": return list(h.hyperlaneNeighbors(), i -> n(i));
                default: return UNKNOWN;
            }
        }
        @Override Object call(String name, ScriptArgs a) {
            switch (name) {
                case "rename": a.count(1, 1); h.setName(a.text(0)); return null;
                case "setVisited": a.count(1, 1); h.setVisited(a.bool(0)); return null;
                default: return UNKNOWN;
            }
        }
    }

    private static final class World extends ScriptObject {
        private final BodyHandle h;
        World(BodyHandle h) { this.h = h; }
        @Override String kind() { return "world"; }
        @Override String key() { return h.systemId() + "|" + h.name(); }
        @Override Object get(String name) {
            switch (name) {
                case "index": return n(h.index());
                case "system": return n(h.systemId());
                case "name": return h.name();
                case "type": return type(h.planetType());
                case "mass": return n(h.mass());
                case "radius": return n(h.radius());
                case "orbit": return n(h.orbitRadius());
                case "colony": return colony(h.colony().orElse(null));
                case "motion": return motion(h.motion());
                default: return UNKNOWN;
            }
        }
    }
}
