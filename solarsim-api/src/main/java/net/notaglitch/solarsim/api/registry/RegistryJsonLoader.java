package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.json.ModJson;
import net.notaglitch.solarsim.api.sim.ModifierKey;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads declarative {@code data/{resources,techs,craft,species,events,lore}/*.json} definitions
 * into typed SDK records. Shared between the runtime mod loader and the IntelliJ visual designers.
 */
public final class RegistryJsonLoader {
    private RegistryJsonLoader() {}

    public static ResourceTypeDef parseResource(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        int color = parseColor(ModJson.getString(o, "color", "#FFFFFFFF"), 0xFFFFFFFF);
        String tech = ModJson.getString(o, "requiredTech", null);
        return new ResourceTypeDef(
                id,
                ModJson.getString(o, "name", id.path()),
                ModJson.getString(o, "shortCode", id.path().substring(0, Math.min(4, id.path().length())).toUpperCase()),
                color,
                ModJson.getString(o, "icon", null),
                ModJson.getDouble(o, "startingAmount", 0.0),
                ModJson.getDouble(o, "tradeValue", 1.0),
                ModJson.getBoolean(o, "hudVisible", true),
                ModJson.getDouble(o, "defaultDailyPerColony", 0.0),
                tech == null || tech.isBlank() ? null : ModId.parseWithDefaultNamespace(tech, defaultNamespace)
        );
    }

    public static ResearchGalaxyDef parseResearchGalaxy(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "color");
        return new ResearchGalaxyDef(ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace),
                ModJson.getString(o, "name", null), parseColor(ModJson.getString(o, "color", null), 0xFFB79CFF));
    }

    public static TechDef parseTech(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        List<ModId> prereqs = parseIdList(ModJson.getStringList(o, "prerequisites"), defaultNamespace);
        List<ModId> unlocks = parseIdList(ModJson.getStringList(o, "unlocksCraft"), defaultNamespace);
        Map<ModifierKey, Double> mods = parseModifiers(ModJson.getObject(o, "modifiers"));
        return new TechDef(
                id,
                ModJson.getString(o, "name", id.path()),
                ModJson.getString(o, "description", ""),
                ModJson.getInt(o, "era", 0),
                ModJson.getDouble(o, "scienceCost", 10.0),
                prereqs,
                mods,
                unlocks,
                ModJson.getString(o, "icon", null),
                id(o, "age", defaultNamespace),
                numbers(o, "home")
        );
    }

    public static CraftDef parseCraft(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        String reqTechStr = ModJson.getString(o, "requiredTech", null);
        ModId reqTech = (reqTechStr == null || reqTechStr.isBlank()) ? null
                : ModId.parseWithDefaultNamespace(reqTechStr, defaultNamespace);
        return new CraftDef(
                id,
                ModJson.getString(o, "name", id.path()),
                ModJson.getString(o, "description", ""),
                parseIdDoubleMap(ModJson.getObject(o, "costs"), defaultNamespace),
                parseIdDoubleMap(ModJson.getObject(o, "upkeep"), defaultNamespace),
                reqTech,
                ModJson.getDouble(o, "hull", 100.0),
                ModJson.getDouble(o, "speed", 1.0),
                ModJson.getBoolean(o, "orbitalStation", false),
                parseIdDoubleMap(ModJson.getObject(o, "dailyProduction"), defaultNamespace),
                ModJson.getString(o, "icon", null)
        );
    }

    public static SpeciesDef parseSpecies(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        Map<String, Object> zones = ModJson.getObject(o, "zoneFit");
        double ocean = ModJson.getDouble(zones, "ocean", 0.5);
        double land = ModJson.getDouble(zones, "land", 0.5);
        double rock = ModJson.getDouble(zones, "rock", 0.5);

        Map<String, Double> worldFit = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : ModJson.getObject(o, "worldTypeFit").entrySet()) {
            if (e.getValue() instanceof Number n) worldFit.put(e.getKey(), n.doubleValue());
        }

        Map<ModId, String> overrides = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : ModJson.getObject(o, "resourceNameOverrides").entrySet()) {
            if (e.getValue() instanceof String s) {
                overrides.put(ModId.parseWithDefaultNamespace(e.getKey(), VanillaIds.NAMESPACE), s);
            }
        }
        int accent = parseColor(ModJson.getString(o, "accentColor", "#FF66C8FF"), 0xFF66C8FF);
        return new SpeciesDef(
                id,
                ModJson.getString(o, "name", id.path()),
                ModJson.getString(o, "description", ""),
                ocean, land, rock,
                worldFit,
                parseModifiers(ModJson.getObject(o, "modifiers")),
                overrides,
                accent,
                ModJson.getString(o, "homeworld", null),
                id(o, "people", defaultNamespace)
        );
    }

    public static RandomEventDef parseRandomEvent(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        List<RandomEventDef.EventChoiceDef> choices = new ArrayList<>();
        for (Object item : ModJson.getArray(o, "choices")) {
            if (item instanceof Map<?, ?> m) {
                @SuppressWarnings("unchecked")
                Map<String, Object> cm = (Map<String, Object>) m;
                String techStr = ModJson.getString(cm, "unlockTech", null);
                ModId tech = (techStr == null || techStr.isBlank()) ? null
                        : ModId.parseWithDefaultNamespace(techStr, defaultNamespace);
                choices.add(new RandomEventDef.EventChoiceDef(
                        ModJson.getString(cm, "id", "choice"),
                        ModJson.getString(cm, "label", "Continue"),
                        ModJson.getString(cm, "outcomeText", ""),
                        parseIdDoubleMap(ModJson.getObject(cm, "resourceDeltas"), defaultNamespace),
                        tech,
                        effects(cm, "effects", defaultNamespace),
                        id(cm, "requires", defaultNamespace)
                ));
            }
        }
        return new RandomEventDef(
                id,
                ModJson.getString(o, "title", id.path()),
                ModJson.getString(o, "body", ""),
                ModJson.getDouble(o, "weight", 1.0),
                ModJson.getInt(o, "minDay", 0),
                choices,
                spawn(o, defaultNamespace)
        );
    }

    public static LoreDef parseLore(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        return new LoreDef(
                id,
                ModJson.getString(o, "category", "General"),
                ModJson.getString(o, "title", id.path()),
                ModJson.getString(o, "body", "")
        );
    }

    public static RuleDef parseRule(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        String name = ModJson.getString(o, "name", id.path());
        String trigger = ModJson.getString(o, "trigger", null);

        Map<String, Object> condObj = ModJson.getObject(o, "condition");
        String techStr = ModJson.getString(condObj, "techId", null);
        String craftStr = ModJson.getString(condObj, "craftId", null);
        ModId techId = (techStr == null || techStr.isBlank()) ? null
                : ModId.parseWithDefaultNamespace(techStr, defaultNamespace);
        ModId craftId = (craftStr == null || craftStr.isBlank()) ? null
                : ModId.parseWithDefaultNamespace(craftStr, defaultNamespace);
        RuleDef.Condition condition = new RuleDef.Condition(
                ModJson.getInt(condObj, "everyDays", 0),
                ModJson.getInt(condObj, "minDay", 0),
                techId,
                craftId,
                ModJson.getString(condObj, "speciesId", null)
        );

        List<RuleDef.Action> actions = new ArrayList<>();
        for (Object item : ModJson.getArray(o, "actions")) {
            if (item instanceof Map<?, ?> m) {
                @SuppressWarnings("unchecked")
                Map<String, Object> am = (Map<String, Object>) m;
                String targetStr = ModJson.getString(am, "targetId", null);
                ModId targetId = (targetStr == null || targetStr.isBlank()) ? null
                        : ModId.parseWithDefaultNamespace(targetStr, defaultNamespace);
                actions.add(new RuleDef.Action(
                        ModJson.getString(am, "type", null),
                        targetId,
                        ModJson.getDouble(am, "amount", 0.0),
                        ModJson.getString(am, "modifierKey", null),
                        ModJson.getString(am, "message", null)
                ));
            }
        }
        return new RuleDef(id, name, trigger, condition, actions);
    }

    /** One game mode from {@code data/gamemodes/*.json}. Names what is wrong rather than leaving anything out. */
    public static GameModeDef parseGameMode(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "description", "setup", "start", "rules", "victory", "defeat", "home");
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        Map<String, Object> s = part(o, "setup"), b = part(o, "start"), r = part(o, "rules");
        only(s, "stars", "habitable", "shape", "lanes", "hazards", "seed", "rivals", "reveal", "species", "worldgen");
        only(b, "resources", "techs", "worlds", "warships");
        only(r, "modifiers", "off", "lockedTechs", "only", "overrides");
        String species = ModJson.getString(s, "species", null);
        GameModeDef.Setup setup = new GameModeDef.Setup(whole(s, "stars"), whole(s, "habitable"), whole(s, "shape"), whole(s, "lanes"),
                whole(s, "hazards"), s.containsKey("seed") ? (long) number(s.get("seed"), "seed") : null, flag(s, "rivals"), flag(s, "reveal"),
                species == null ? null : ModId.parseWithDefaultNamespace(species, "solarsim"), id(s, "worldgen", defaultNamespace));
        Map<ModId, Double> resources = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, Object> e : part(b, "resources").entrySet())
            resources.put(ModId.parseWithDefaultNamespace(e.getKey(), defaultNamespace), number(e.getValue(), e.getKey()));
        List<GameModeDef.World> worlds = new ArrayList<>();
        for (Object w : list(b, "worlds")) {
            Map<String, Object> m = object(w, "worlds");
            only(m, "jumps", "population", "mine", "farm", "spaceport");
            worlds.add(new GameModeDef.World((int) number(m.getOrDefault("jumps", 0), "jumps"), number(m.getOrDefault("population", 0), "population"),
                    (int) number(m.getOrDefault("mine", 0), "mine"), (int) number(m.getOrDefault("farm", 0), "farm"),
                    Boolean.TRUE.equals(flag(m, "spaceport"))));
        }
        GameModeDef.Start start = new GameModeDef.Start(resources, ids(b, "techs", defaultNamespace), worlds,
                b.containsKey("warships") ? number(b.get("warships"), "warships") : 0);
        Map<String, Double> modifiers = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, Object> e : part(r, "modifiers").entrySet())
            modifiers.put(e.getKey().trim().toUpperCase(java.util.Locale.ROOT), number(e.getValue(), e.getKey()));
        java.util.Set<String> off = new java.util.LinkedHashSet<>();
        for (Object x : list(r, "off")) off.add(text(x, "off"));
        GameModeDef.Rules rules = new GameModeDef.Rules(modifiers, off, ids(r, "lockedTechs", defaultNamespace), ids(r, "only", defaultNamespace),
                Boolean.TRUE.equals(flag(r, "overrides")));
        return new GameModeDef(id, ModJson.getString(o, "name", id.path()), ModJson.getString(o, "description", ""), setup, start, rules,
                conditions(o, "victory", defaultNamespace), conditions(o, "defeat", defaultNamespace), home(o, defaultNamespace));
    }

    private static GameModeDef.Home home(Map<String, Object> o, String namespace) {
        if (!o.containsKey("home")) return null;
        Map<String, Object> h = part(o, "home"), c = part(h, "countries"), t = part(h, "tribes");
        only(h, "ages", "people", "food", "materials", "countries", "words", "tribes", "zones", "family");
        only(c, "from", "least", "most", "names");
        only(t, "count", "names");
        return new GameModeDef.Home(ids(h, "ages", namespace), number(h, "people", 3), number(h, "food", 40), number(h, "materials", 20),
                id(c, "from", namespace), whole(c, "least", 0), whole(c, "most", whole(c, "least", 0)), texts(c, "names"), words(h, namespace),
                whole(t, "count", 0), texts(t, "names"), id(h, "zones", namespace), family(h));
    }

    private static GameModeDef.Family family(Map<String, Object> h) {
        if (!h.containsKey("family")) return null;
        Map<String, Object> f = part(h, "family");
        only(f, "heirsPerAge", "names");
        Map<String, List<String>> names = new LinkedHashMap<>();
        for (String who : part(f, "names").keySet()) names.put(who, texts(part(f, "names"), who));
        return new GameModeDef.Family(whole(f, "heirsPerAge", 5), names);
    }

    private static Map<String, Map<String, String>> words(Map<String, Object> h, String namespace) {
        Map<String, Map<String, String>> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> who : part(h, "words").entrySet()) {
            Map<String, String> names = new LinkedHashMap<>();
            for (Map.Entry<String, Object> e : object(who.getValue(), "words").entrySet()) {
                if (!(e.getValue() instanceof String name)) throw new IllegalArgumentException("The word for " + e.getKey() + " is a text");
                names.put(e.getKey().matches("stage[1-5]") ? e.getKey() : ModId.parseWithDefaultNamespace(e.getKey(), namespace).toString(), name);
            }
            out.put(who.getKey(), names);
        }
        return out;
    }

    /** One age before space travel from {@code data/ages/*.json}. */
    public static AgeDef parseAge(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "description", "from", "to", "minutes", "goals", "sky", "accent");
        return new AgeDef(ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace), ModJson.getString(o, "name", null),
                ModJson.getString(o, "description", ""), number(o, "from", 0), number(o, "to", 0), number(o, "minutes", 30), conditions(o, "goals", defaultNamespace),
                parseColor(ModJson.getString(o, "sky", null), 0xFF101830), parseColor(ModJson.getString(o, "accent", null), 0xFFFFB347));
    }

    /** One way of life from {@code data/choices/*.json}. */
    public static ChoiceDef parseChoice(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "group", "name", "description", "age", "lastAge", "requires", "home", "legacy");
        return new ChoiceDef(ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace), ModJson.getString(o, "group", null),
                ModJson.getString(o, "name", null), ModJson.getString(o, "description", ""), id(o, "age", defaultNamespace), id(o, "lastAge", defaultNamespace),
                id(o, "requires", defaultNamespace), numbers(o, "home"), legacy(o));
    }

    /** {@code "map"} of a building, or null without one. */
    public static MapRules parseMapRules(Map<String, Object> building, String defaultNamespace) {
        if (!building.containsKey("map")) return null;
        Map<String, Object> o = part(building, "map");
        only(o, "ground", "settlement", "needs", "limit", "spacing", "group", "size", "shape", "age", "lastAge", "workers", "home", "legacy", "interior", "district");
        return new MapRules(new java.util.LinkedHashSet<>(texts(o, "ground")), Boolean.TRUE.equals(flag(o, "settlement")), ModJson.getString(o, "needs", null),
                whole(o, "limit", 0), number(o, "spacing", 2), ModJson.getString(o, "group", null), number(o, "size", 1), ModJson.getString(o, "shape", null),
                id(o, "age", defaultNamespace), id(o, "lastAge", defaultNamespace), number(o, "workers", 0), numbers(o, "home"), legacy(o), interior(o.get("interior")), ModJson.getString(o, "district", null));
    }

    /** the name of a room, or an object */
    private static InteriorDef interior(Object x) {
        if (x == null) return null;
        if (x instanceof String s) return InteriorDef.of(s);
        Map<String, Object> o = object(x, "interior");
        only(o, "rooms", "wall", "floor", "shapes", "front", "people");
        List<InteriorDef.Place> people = new ArrayList<>();
        for (Object y : list(o, "people")) {
            Map<String, Object> m = object(y, "people");
            only(m, "x", "left", "as", "item");
            people.add(new InteriorDef.Place(number(m, "x", 0), Boolean.TRUE.equals(flag(m, "left")), ModJson.getString(m, "as", null), ModJson.getString(m, "item", null)));
        }
        return new InteriorDef(ModJson.getString(o, "rooms", null), parseColor(ModJson.getString(o, "wall", null), 0), parseColor(ModJson.getString(o, "floor", null), 0),
                roomShapes(o, "shapes"), roomShapes(o, "front"), people);
    }

    private static List<PersonDef.Shape> roomShapes(Map<String, Object> o, String key) {
        List<PersonDef.Shape> all = new ArrayList<>();
        for (Object s : list(o, key)) all.add(parsePersonShape(object(s, key)));
        return all;
    }

    /** How the atlas shows a mod's technologies, from {@code data/atlas/*.json}. */
    public static AtlasDef parseAtlas(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "layout", "parts", "places");
        List<AtlasDef.Part> parts = new ArrayList<>();
        for (Object x : list(o, "parts")) {
            Map<String, Object> p = object(x, "parts");
            only(p, "name", "age", "techs", "top", "bottom", "pattern", "ink", "shape", "outline", "fill", "edge", "line", "lineColor", "dashed", "art");
            List<Double> outline = new ArrayList<>();
            for (Object n : list(p, "outline")) outline.add(number(n, "outline"));
            parts.add(new AtlasDef.Part(ModJson.getString(p, "name", ""), id(p, "age", defaultNamespace), ids(p, "techs", defaultNamespace),
                    parseColor(ModJson.getString(p, "top", null), 0xFF101830), parseColor(ModJson.getString(p, "bottom", null), 0xFF05070F),
                    ModJson.getString(p, "pattern", null), parseColor(ModJson.getString(p, "ink", null), 0x40FFFFFF), ModJson.getString(p, "shape", null), outline,
                    parseColor(ModJson.getString(p, "fill", null), 0xFF3A6EA5), parseColor(ModJson.getString(p, "edge", null), 0xFFFFFFFF),
                    ModJson.getString(p, "line", null), parseColor(ModJson.getString(p, "lineColor", null), 0x80FFFFFF), Boolean.TRUE.equals(flag(p, "dashed")),
                    net.notaglitch.solarsim.api.asset.VisualDef.shapes(list(p, "art"))));
        }
        Map<ModId, AtlasDef.Place> places = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : part(o, "places").entrySet()) {
            if (!(e.getValue() instanceof List<?> l) || l.size() != 2) throw new IllegalArgumentException("A place is [x, y]: " + e.getKey());
            places.put(ModId.parseWithDefaultNamespace(e.getKey(), defaultNamespace), new AtlasDef.Place(number(l.get(0), "x"), number(l.get(1), "y")));
        }
        return new AtlasDef(ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace), ModJson.getString(o, "name", null),
                ModJson.getString(o, "layout", null), parts, places);
    }

    private static List<GameModeDef.Condition> conditions(Map<String, Object> o, String key, String namespace) {
        List<GameModeDef.Condition> out = new ArrayList<>();
        for (Object x : list(o, key)) {
            Map<String, Object> m = object(x, key);
            only(m, "type", "amount", "target");
            String target = ModJson.getString(m, "target", null);
            out.add(new GameModeDef.Condition(text(m.get("type"), "type"), m.containsKey("amount") ? number(m.get("amount"), "amount") : 0,
                    target == null ? null : ModId.parseWithDefaultNamespace(target, namespace)));
        }
        return out;
    }

    private static RandomEventDef.Spawn spawn(Map<String, Object> o, String namespace) {
        if (!o.containsKey("spawn")) return null;
        Map<String, Object> s = part(o, "spawn");
        only(s, "on", "chance", "maxDay", "conditions", "repeatEvery");
        return new RandomEventDef.Spawn(ModJson.getString(s, "on", null), number(s, "chance", 1), whole(s, "maxDay", 0), conditions(s, "conditions", namespace), whole(s, "repeatEvery", 0));
    }

    /** One way to make a galaxy from {@code data/worldgen/*.json}. Names what is wrong rather than leaving anything out. */
    public static WorldGenDef parseWorldGen(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "description", "stars", "worlds", "planets", "moons", "resources", "systems", "names");
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        WorldGenDef.Range planets = null;
        if (o.containsKey("planets")) {
            Map<String, Object> p = part(o, "planets");
            only(p, "min", "max");
            planets = new WorldGenDef.Range(whole(p, "min", 0), whole(p, "max", WorldGenDef.MAX_WORLDS));
        }
        List<WorldGenDef.Place> systems = new ArrayList<>();
        for (Object x : list(o, "systems")) {
            Map<String, Object> m = object(x, "systems");
            only(m, "name", "star", "where", "count", "chance", "worlds");
            systems.add(new WorldGenDef.Place(ModJson.getString(m, "name", null), ModJson.getString(m, "star", null), ModJson.getString(m, "where", null),
                    whole(m, "count", 1), number(m, "chance", 1), parseWorlds(list(m, "worlds"))));
        }
        return new WorldGenDef(id, ModJson.getString(o, "name", id.path()), ModJson.getString(o, "description", ""), numbers(o, "stars"), numbers(o, "worlds"),
                planets, number(o, "moons", 1), yields(o), systems, texts(o, "names"));
    }

    /** Worlds as in {@code data/worldgen/*.json}: a type alone, or an object. */
    public static List<WorldGenDef.World> parseWorlds(List<?> worlds) {
        List<WorldGenDef.World> out = new ArrayList<>();
        for (Object x : worlds) {
            if (x instanceof String type) {
                out.add(new WorldGenDef.World(type));
                continue;
            }
            Map<String, Object> m = object(x, "worlds");
            only(m, "name", "type", "mass", "orbit", "rings", "moons", "resources");
            out.add(new WorldGenDef.World(ModJson.getString(m, "name", null), ModJson.getString(m, "type", null), number(m, "mass", 0), number(m, "orbit", 0),
                    Boolean.TRUE.equals(flag(m, "rings")), whole(m, "moons", 0), yields(m)));
        }
        return out;
    }

    /** The reverse of {@link #parseWorlds}. */
    public static List<Object> worldsJson(List<WorldGenDef.World> worlds) {
        List<Object> out = new ArrayList<>();
        for (WorldGenDef.World w : worlds) {
            Map<String, Object> m = new LinkedHashMap<>();
            if (w.name() != null) m.put("name", w.name());
            m.put("type", w.type());
            if (w.mass() != 0) m.put("mass", w.mass());
            if (w.orbit() != 0) m.put("orbit", w.orbit());
            if (w.rings()) m.put("rings", true);
            if (w.moons() != 0) m.put("moons", w.moons());
            if (!w.resources().isEmpty()) {
                Map<String, Object> r = new LinkedHashMap<>();
                for (Map.Entry<ModId, Double> e : w.resources().entrySet()) r.put(e.getKey().path(), e.getValue());
                m.put("resources", r);
            }
            out.add(m);
        }
        return out;
    }

    /** One way for computer civilizations to behave from {@code data/roles/*.json}. */
    public static RoleDef parseRole(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "description", "species", "weight", "policy", "worlds");
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        return new RoleDef(id, ModJson.getString(o, "name", id.path()), ModJson.getString(o, "description", ""), ids(o, "species", VanillaIds.NAMESPACE),
                number(o, "weight", 0), numbers(o, "policy"), numbers(o, "worlds"));
    }

    /** One computer civilization from {@code data/civilizations/*.json}. */
    public static CivilizationDef parseCivilization(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "polity", "species", "color", "role", "start", "spawn");
        Map<String, Object> b = part(o, "start"), s = part(o, "spawn");
        only(b, "population", "techAge", "warships", "attitude");
        only(s, "chance", "day", "minStars", "distance", "only");
        return new CivilizationDef(ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace), ModJson.getString(o, "name", null),
                ModJson.getString(o, "polity", ""), id(o, "species", VanillaIds.NAMESPACE), parseColor(ModJson.getString(o, "color", null), 0), id(o, "role", defaultNamespace),
                new CivilizationDef.Start(number(b, "population", 0), number(b, "techAge", 1), number(b, "warships", 0), b.containsKey("attitude") ? (Double) number(b, "attitude", 0) : null),
                new CivilizationDef.Spawn(number(s, "chance", 1), whole(s, "day", 0), whole(s, "minStars", 0), whole(s, "distance", 2), Boolean.TRUE.equals(flag(s, "only"))));
    }

    /** One people without space travel from {@code data/natives/*.json}. */
    public static NativeDef parseNative(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "species", "age", "population", "attitude", "chance", "minStars", "people");
        Object age = o.get("age");
        if (age instanceof String) {
            int at = NativeDef.AGES.indexOf(age);
            if (at < 0) throw new IllegalArgumentException("Unknown age " + age + " (expected one of " + NativeDef.AGES + ")");
            age = (double) at;
        } else if (age != null) age = number(o, "age", 0);
        return new NativeDef(ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace), ModJson.getString(o, "name", null),
                id(o, "species", VanillaIds.NAMESPACE), (Double) age, number(o, "population", 0), o.containsKey("attitude") ? (Double) number(o, "attitude", 0) : null,
                number(o, "chance", 1), whole(o, "minStars", 0), id(o, "people", defaultNamespace));
    }

    /** One custom people definition from {@code data/people/*.json}. */
    public static PersonDef parsePerson(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "name", "kind", "sub", "body", "palettes", "clothes", "parts", "named", "variants");
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        String name = ModJson.getString(o, "name", null);
        String kind = ModJson.getString(o, "kind", null);
        String sub = ModJson.getString(o, "sub", null);

        PersonDef.Body body = PersonDef.Body.DEFAULT;
        if (o.containsKey("body")) {
            Map<String, Object> b = part(o, "body");
            only(b, "tallMin", "tallMax", "wideMin", "wideMax", "digitigrade", "scaly", "eggs", "shoes", "extraArms");
            body = new PersonDef.Body(
                    number(b, "tallMin", PersonDef.Body.DEFAULT.tallMin()),
                    number(b, "tallMax", PersonDef.Body.DEFAULT.tallMax()),
                    number(b, "wideMin", PersonDef.Body.DEFAULT.wideMin()),
                    number(b, "wideMax", PersonDef.Body.DEFAULT.wideMax()),
                    flag(b, "digitigrade"),
                    flag(b, "scaly"),
                    flag(b, "eggs"),
                    flag(b, "shoes"),
                    flag(b, "extraArms")
            );
        }

        List<PersonDef.Palette> palettes = new ArrayList<>();
        for (Object x : list(o, "palettes")) {
            palettes.add(parsePalette(object(x, "palettes")));
        }

        Map<String, PersonDef.Outfit> clothes = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : part(o, "clothes").entrySet()) {
            String era = e.getKey().trim().toLowerCase(java.util.Locale.ROOT);
            Map<String, Object> cm = object(e.getValue(), "clothes." + era);
            only(cm, "tops", "bottoms", "extras", "items", "hats", "colors", "trimColors");
            clothes.put(era, new PersonDef.Outfit(
                    texts(cm, "tops"),
                    texts(cm, "bottoms"),
                    texts(cm, "extras"),
                    texts(cm, "items"),
                    texts(cm, "hats"),
                    colorList(cm, "colors"),
                    colorList(cm, "trimColors")
            ));
        }

        List<PersonDef.Part> parts = parsePersonParts(list(o, "parts"));

        List<PersonDef.Named> named = new ArrayList<>();
        for (Object x : list(o, "named")) {
            Map<String, Object> n = object(x, "named");
            only(n, "name", "oneIn", "look", "palette", "extraParts");
            PersonDef.Palette np = n.containsKey("palette") ? parsePalette(part(n, "palette")) : null;
            named.add(new PersonDef.Named(
                    ModJson.getString(n, "name", null),
                    whole(n, "oneIn", 0),
                    ModJson.getString(n, "look", null),
                    np,
                    parsePersonParts(list(n, "extraParts"))
            ));
        }

        List<PersonDef.Variant> variants = new ArrayList<>();
        for (Object x : list(o, "variants")) {
            Map<String, Object> v = object(x, "variants");
            only(v, "id", "name", "options");
            List<PersonDef.Option> options = new ArrayList<>();
            for (Object y : list(v, "options")) {
                Map<String, Object> m = object(y, "options");
                only(m, "id", "name", "weight");
                options.add(new PersonDef.Option(ModJson.getString(m, "id", null), ModJson.getString(m, "name", null), whole(m, "weight", 1)));
            }
            variants.add(new PersonDef.Variant(ModJson.getString(v, "id", null), ModJson.getString(v, "name", null), options));
        }

        return new PersonDef(id, name, kind, sub, body, palettes, clothes, parts, named, variants);
    }

    private static PersonDef.Palette parsePalette(Map<String, Object> m) {
        only(m, "skin", "belly", "mark", "hair", "eye", "glow");
        return new PersonDef.Palette(
                strictColor(m, "skin"),
                strictColor(m, "belly"),
                strictColor(m, "mark"),
                strictColor(m, "hair"),
                strictColor(m, "eye"),
                strictColor(m, "glow")
        );
    }

    private static int strictColor(Map<String, Object> m, String key) {
        if (!m.containsKey(key) || m.get(key) == null) return 0;
        String raw = ModJson.getString(m, key, null);
        if (raw == null || raw.isBlank()) return 0;
        String clean = raw.trim();
        if (!clean.matches("^#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")) {
            throw new IllegalArgumentException(key + " must be a #RRGGBB or #AARRGGBB hex color, not \"" + raw + "\"");
        }
        return parseColor(clean, 0);
    }

    private static List<Integer> colorList(Map<String, Object> m, String key) {
        List<Integer> out = new ArrayList<>();
        for (Object x : list(m, key)) {
            if (!(x instanceof String s) || !s.trim().matches("^#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")) {
                throw new IllegalArgumentException(key + " entries must be #RRGGBB or #AARRGGBB hex colors");
            }
            out.add(parseColor(s.trim(), 0));
        }
        return out;
    }

    private static List<PersonDef.Part> parsePersonParts(List<?> rawParts) {
        List<PersonDef.Part> out = new ArrayList<>();
        for (Object x : rawParts) {
            Map<String, Object> pm = object(x, "parts");
            only(pm, "slot", "replace", "detail", "sway", "shapes", "variant");
            List<PersonDef.Shape> shapes = new ArrayList<>();
            for (Object sx : list(pm, "shapes")) {
                shapes.add(parsePersonShape(object(sx, "shapes")));
            }
            out.add(new PersonDef.Part(
                    ModJson.getString(pm, "slot", null),
                    Boolean.TRUE.equals(flag(pm, "replace")),
                    ModJson.getString(pm, "detail", "always"),
                    number(pm, "sway", 0.0),
                    shapes,
                    ModJson.getString(pm, "variant", null)
            ));
        }
        return out;
    }

    private static PersonDef.Shape parsePersonShape(Map<String, Object> sm) {
        only(sm, "disc", "oval", "polygon", "blob", "line", "arc", "limb", "glow", "width", "from", "sweep", "alpha", "color", "unlit");
        PersonDef.Shape.Form form = null;
        for (PersonDef.Shape.Form f : PersonDef.Shape.Form.values()) {
            String key = f.name().toLowerCase(java.util.Locale.ROOT);
            if (sm.containsKey(key)) {
                if (form != null) throw new IllegalArgumentException("A shape uses one of disc, oval, polygon, blob, line, arc, limb or glow, not two");
                form = f;
            }
        }
        if (form == null) throw new IllegalArgumentException("A shape needs one of disc, oval, polygon, blob, line, arc, limb or glow");
        String key = form.name().toLowerCase(java.util.Locale.ROOT);
        List<Double> pts = new ArrayList<>();
        for (Object n : list(sm, key)) pts.add(number(n, key));
        return new PersonDef.Shape(
                form,
                pts,
                number(sm, "width", 0.25),
                number(sm, "from", 0.0),
                number(sm, "sweep", 180.0),
                number(sm, "alpha", 1.0),
                ModJson.getString(sm, "color", "skin"),
                Boolean.TRUE.equals(flag(sm, "unlit"))
        );
    }

    /** One quest from {@code data/quests/*.json}. */
    public static QuestDef parseQuest(String json, String defaultNamespace) {
        Map<String, Object> o = ModJson.parseObject(json);
        only(o, "id", "title", "start", "stages");
        ModId id = ModId.parseWithDefaultNamespace(ModJson.getString(o, "id", null), defaultNamespace);
        Map<String, Object> s = part(o, "start");
        only(s, "day", "chance", "conditions", "after", "repeatEvery");
        QuestDef.Start start = new QuestDef.Start(whole(s, "day", 0), number(s, "chance", 1), conditions(s, "conditions", defaultNamespace),
                ids(s, "after", defaultNamespace), whole(s, "repeatEvery", 0));
        List<QuestDef.Stage> stages = new ArrayList<>();
        for (Object x : list(o, "stages")) {
            Map<String, Object> m = object(x, "stages");
            only(m, "id", "text", "goals", "choices", "days", "begin", "effects", "next", "late", "onLate");
            List<QuestDef.Choice> choices = new ArrayList<>();
            for (Object y : list(m, "choices")) {
                Map<String, Object> c = object(y, "choices");
                only(c, "label", "effects", "next");
                choices.add(new QuestDef.Choice(ModJson.getString(c, "label", null), effects(c, "effects", defaultNamespace), ModJson.getString(c, "next", null)));
            }
            stages.add(new QuestDef.Stage(ModJson.getString(m, "id", "stage" + (stages.size() + 1)), ModJson.getString(m, "text", ""), conditions(m, "goals", defaultNamespace),
                    choices, whole(m, "days", 0), effects(m, "begin", defaultNamespace), effects(m, "effects", defaultNamespace), ModJson.getString(m, "next", null),
                    effects(m, "late", defaultNamespace), ModJson.getString(m, "onLate", null)));
        }
        return new QuestDef(id, ModJson.getString(o, "title", id.path()), start, stages);
    }

    private static List<Effect> effects(Map<String, Object> o, String key, String namespace) {
        List<Effect> out = new ArrayList<>();
        for (Object x : list(o, key)) {
            Map<String, Object> m = object(x, key);
            only(m, "type", "target", "amount", "key", "text");
            String k = ModJson.getString(m, "key", null);
            out.add(new Effect(text(m.get("type"), "type"), id(m, "target", namespace), number(m, "amount", 0), k == null ? null : k.trim().toUpperCase(java.util.Locale.ROOT),
                    ModJson.getString(m, "text", "")));
        }
        return out;
    }

    private static ModId id(Map<String, Object> o, String key, String namespace) {
        Object x = o.get(key);
        if (x == null) return null;
        if (!(x instanceof String s)) throw new IllegalArgumentException(key + " must be an id");
        return ModId.parseWithDefaultNamespace(s, namespace);
    }
    private static double number(Map<String, Object> o, String key, double usual) { return o.containsKey(key) ? number(o.get(key), key) : usual; }
    private static int whole(Map<String, Object> o, String key, int usual) {
        Integer n = whole(o, key);
        return n == null ? usual : n;
    }
    private static Map<String, Double> numbers(Map<String, Object> o, String key) {
        Map<String, Double> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : part(o, key).entrySet()) out.put(e.getKey(), number(e.getValue(), e.getKey()));
        return out;
    }
    private static Map<ModId, Double> yields(Map<String, Object> o) {
        Map<ModId, Double> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : part(o, "resources").entrySet()) out.put(ModId.parseWithDefaultNamespace(e.getKey(), VanillaIds.NAMESPACE), number(e.getValue(), e.getKey()));
        return out;
    }
    private static List<String> texts(Map<String, Object> o, String key) {
        List<String> out = new ArrayList<>();
        for (Object x : list(o, key)) {
            if (!(x instanceof String s)) throw new IllegalArgumentException(key + " must be a list of texts");
            out.add(s);
        }
        return out;
    }

    private static void only(Map<String, Object> o, String... known) {
        for (String k : o.keySet()) if (!java.util.Arrays.asList(known).contains(k)) throw new IllegalArgumentException("Unknown field " + k);
    }
    private static Map<String, Object> part(Map<String, Object> o, String key) { return o.containsKey(key) ? object(o.get(key), key) : Map.of(); }
    @SuppressWarnings("unchecked")
    private static Map<String, Object> object(Object x, String key) {
        if (!(x instanceof Map<?, ?>)) throw new IllegalArgumentException(key + " must be an object");
        return (Map<String, Object>) x;
    }
    private static List<?> list(Map<String, Object> o, String key) {
        Object x = o.get(key);
        if (x == null) return List.of();
        if (!(x instanceof List<?> l)) throw new IllegalArgumentException(key + " must be a list");
        return l;
    }
    private static double number(Object x, String key) {
        if (!(x instanceof Number n) || !Double.isFinite(n.doubleValue())) throw new IllegalArgumentException(key + " must be a number");
        return n.doubleValue();
    }
    private static String text(Object x, String key) {
        if (!(x instanceof String s) || s.isBlank()) throw new IllegalArgumentException(key + " must be text");
        return s.trim().toLowerCase(java.util.Locale.ROOT);
    }
    private static Integer whole(Map<String, Object> o, String key) {
        if (!o.containsKey(key)) return null;
        double d = number(o.get(key), key);
        if (d != Math.rint(d) || Math.abs(d) > 1e9) throw new IllegalArgumentException(key + " must be a whole number");
        return (int) d;
    }
    private static Boolean flag(Map<String, Object> o, String key) {
        Object x = o.get(key);
        if (x != null && !(x instanceof Boolean)) throw new IllegalArgumentException(key + " must be true or false");
        return (Boolean) x;
    }
    private static List<ModId> ids(Map<String, Object> o, String key, String namespace) {
        List<ModId> out = new ArrayList<>();
        for (Object x : list(o, key)) {
            if (!(x instanceof String s)) throw new IllegalArgumentException(key + " must be a list of ids");
            out.add(ModId.parseWithDefaultNamespace(s, namespace));
        }
        return out;
    }

    public static int parseColor(String hex, int fallback) {
        if (hex == null || hex.isBlank()) return fallback;
        String clean = hex.trim();
        if (clean.startsWith("#")) clean = clean.substring(1);
        if (clean.startsWith("0x") || clean.startsWith("0X")) clean = clean.substring(2);
        try {
            if (clean.length() == 6) {
                return (int) (0xFF000000L | Long.parseLong(clean, 16));
            }
            if (clean.length() == 8) {
                return (int) Long.parseLong(clean, 16);
            }
        } catch (NumberFormatException ignored) {}
        return fallback;
    }

    private static List<ModId> parseIdList(List<String> raw, String defaultNamespace) {
        List<ModId> out = new ArrayList<>(raw.size());
        for (String s : raw) {
            if (s != null && !s.isBlank()) {
                out.add(ModId.parseWithDefaultNamespace(s.trim(), defaultNamespace));
            }
        }
        return out;
    }

    private static Map<ModId, Double> parseIdDoubleMap(Map<String, Object> raw, String defaultNamespace) {
        Map<ModId, Double> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : raw.entrySet()) {
            if (e.getValue() instanceof Number n) {
                out.put(ModId.parseWithDefaultNamespace(e.getKey(), defaultNamespace), n.doubleValue());
            }
        }
        return out;
    }

    private static Map<ModifierKey, Double> legacy(Map<String, Object> o) {
        for (String k : part(o, "legacy").keySet()) {
            try {
                ModifierKey.valueOf(k.trim().toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException unknown) {
                throw new IllegalArgumentException("Unknown modifier " + k + " in legacy (expected one of " + List.of(ModifierKey.values()) + ")");
            }
        }
        return parseModifiers(part(o, "legacy"));
    }

    private static Map<ModifierKey, Double> parseModifiers(Map<String, Object> raw) {
        Map<ModifierKey, Double> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : raw.entrySet()) {
            if (e.getValue() instanceof Number n) {
                try {
                    out.put(ModifierKey.valueOf(e.getKey().trim().toUpperCase()), n.doubleValue());
                } catch (IllegalArgumentException ignored) {}
            }
        }
        return out;
    }
}
