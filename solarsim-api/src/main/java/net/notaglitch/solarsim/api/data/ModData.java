package net.notaglitch.solarsim.api.data;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.asset.VisualDef;
import net.notaglitch.solarsim.api.json.ModJson;
import net.notaglitch.solarsim.api.registry.*;
import net.notaglitch.solarsim.api.script.Script;

/** The files a {@link ModDataGenerator} makes. What the game couldn't read back exactly as it was given is refused. */
public final class ModData {
    private final String modId;
    private final Map<String, byte[]> files = new TreeMap<>();
    private final Map<String, String> scripts = new TreeMap<>();

    public ModData(String modId) { this.modId = modId; }

    public String modId() { return modId; }
    /** an id of this mod */
    public ModId id(String path) { return ModId.of(modId, path); }
    /** what has been made so far, by path in the mod's archive */
    public Map<String, byte[]> files() { return Collections.unmodifiableMap(files); }

    /** Any other file, such as a picture made with maths. */
    public ModData file(String path, byte[] content) {
        if (path == null || path.isBlank() || path.startsWith("/") || path.contains("\\") || path.contains(":") || List.of(path.split("/", -1)).stream().anyMatch(p -> p.isEmpty() || p.equals(".") || p.equals("..")))
            throw new IllegalArgumentException("Bad path " + path);
        if (files.putIfAbsent(path, content.clone()) != null) throw new IllegalArgumentException("Made twice: " + path);
        return this;
    }
    public ModData file(String path, String text) { return file(path, text.getBytes(StandardCharsets.UTF_8)); }

    /** A JSON file under {@code data/} for which there is no method here, such as {@code visuals/ships} or {@code overrides/tech/lasers}. */
    public ModData json(String path, Object json) { return file("data/" + path + ".json", ModJson.stringifyPretty(json) + "\n"); }

    /** A script, {@code scripts/<name>.solar}. All of a mod's scripts are read together when the last one is there. */
    public ModData script(String name, String text) {
        String path = Script.FOLDER + name + Script.SUFFIX;
        file(path, text);
        scripts.put(path, text);
        return this;
    }

    /** The mod's words in a language: {@code assets/lang/en_us.json}. */
    public ModData texts(String language, Map<String, String> texts) {
        return file("assets/lang/" + language + ".json", ModJson.stringifyPretty(new TreeMap<>(texts)) + "\n");
    }

    /** throws when the scripts made here can't be read; for those that use functions from files not made here, the build checks them all */
    public void checkScripts() { if (!scripts.isEmpty()) Script.compile(scripts); }

    private <T> ModData add(String folder, ModId id, T def, Map<String, Object> json, BiFunction<String, String, T> parse) {
        String text = ModJson.stringifyPretty(json) + "\n";
        T back;
        try {
            back = parse.apply(text, modId);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("The game can't read " + id + ": " + e.getMessage(), e);
        }
        if (!def.equals(back)) throw new IllegalArgumentException("The game would read " + id + " differently:\n  given " + def + "\n  read  " + back);
        return file("data/" + folder + "/" + (id.namespace().equals(modId) ? "" : id.namespace() + "/") + id.path() + ".json", text);
    }

    public ModData resource(ResourceTypeDef d) {
        Map<String, Object> o = start(d.id(), d.displayName());
        o.put("shortCode", d.shortCode());
        o.put("color", color(d.argbColor()));
        put(o, "icon", d.iconPath());
        o.put("startingAmount", d.startingAmount());
        o.put("tradeValue", d.tradeBaseValue());
        o.put("hudVisible", d.hudVisible());
        o.put("defaultDailyPerColony", d.defaultDailyPerColony());
        put(o, "requiredTech", d.requiredTech());
        return add("resources", d.id(), d, o, RegistryJsonLoader::parseResource);
    }

    public ModData tech(TechDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("description", d.description());
        o.put("era", d.era());
        o.put("scienceCost", d.scienceCost());
        put(o, "prerequisites", ids(d.prerequisites()));
        put(o, "modifiers", map(d.modifiers()));
        put(o, "unlocksCraft", ids(d.unlocksCraft()));
        put(o, "icon", d.iconPath());
        put(o, "age", d.age());
        put(o, "home", map(d.home()));
        return add("techs", d.id(), d, o, RegistryJsonLoader::parseTech);
    }

    public ModData researchGalaxy(ResearchGalaxyDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("color", color(d.color()));
        return add("research", d.id(), d, o, RegistryJsonLoader::parseResearchGalaxy);
    }

    public ModData craft(CraftDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("description", d.description());
        put(o, "costs", map(d.buildCosts()));
        put(o, "upkeep", map(d.dailyUpkeep()));
        put(o, "requiredTech", d.requiredTech());
        o.put("hull", d.hull());
        o.put("speed", d.speed());
        if (d.orbitalStation()) o.put("orbitalStation", true);
        put(o, "dailyProduction", map(d.dailyProduction()));
        put(o, "icon", d.iconPath());
        return add("craft", d.id(), d, o, RegistryJsonLoader::parseCraft);
    }

    public ModData species(SpeciesDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("description", d.description());
        Map<String, Object> zones = new LinkedHashMap<>();
        zones.put("ocean", d.oceanFit());
        zones.put("land", d.landFit());
        zones.put("rock", d.rockFit());
        o.put("zoneFit", zones);
        put(o, "worldTypeFit", map(d.worldTypeFit()));
        if (!d.homeworld().equals("bio")) o.put("homeworld", d.homeworld());
        put(o, "modifiers", map(d.passiveModifiers()));
        put(o, "resourceNameOverrides", map(d.resourceNameOverrides()));
        o.put("accentColor", color(d.accentArgb()));
        put(o, "people", d.people());
        return add("species", d.id(), d, o, RegistryJsonLoader::parseSpecies);
    }

    public ModData event(RandomEventDef d) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("id", d.id());
        o.put("title", d.title());
        o.put("body", d.body());
        o.put("weight", d.weight());
        o.put("minDay", d.minDay());
        List<Object> choices = new ArrayList<>();
        for (RandomEventDef.EventChoiceDef c : d.choices()) {
            Map<String, Object> m = new LinkedHashMap<>();
            put(m, "id", c.id());
            put(m, "label", c.label());
            put(m, "outcomeText", c.outcomeText());
            put(m, "resourceDeltas", map(c.resourceDeltas()));
            put(m, "unlockTech", c.unlockTech());
            put(m, "effects", effects(c.effects()));
            put(m, "requires", c.requires());
            choices.add(m);
        }
        put(o, "choices", choices);
        RandomEventDef.Spawn s = d.spawn();
        if (s != null) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("on", s.on());
            m.put("chance", s.chance());
            put(m, "maxDay", s.maxDay());
            put(m, "conditions", conditions(s.conditions()));
            put(m, "repeatEvery", s.repeatEvery());
            o.put("spawn", m);
        }
        return add("events", d.id(), d, o, RegistryJsonLoader::parseRandomEvent);
    }

    public ModData lore(LoreDef d) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("id", d.id());
        o.put("category", d.category());
        o.put("title", d.title());
        o.put("body", d.body());
        return add("lore", d.id(), d, o, RegistryJsonLoader::parseLore);
    }

    public ModData rule(RuleDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("trigger", d.trigger());
        Map<String, Object> c = new LinkedHashMap<>();
        put(c, "everyDays", d.condition().everyDays());
        put(c, "minDay", d.condition().minDay());
        put(c, "techId", d.condition().techId());
        put(c, "craftId", d.condition().craftId());
        put(c, "speciesId", d.condition().speciesId());
        put(o, "condition", c);
        List<Object> actions = new ArrayList<>();
        for (RuleDef.Action a : d.actions()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("type", a.type());
            put(m, "targetId", a.targetId());
            put(m, "amount", a.amount());
            put(m, "modifierKey", a.modifierKey());
            put(m, "message", a.message());
            actions.add(m);
        }
        o.put("actions", actions);
        return add("rules", d.id(), d, o, RegistryJsonLoader::parseRule);
    }

    public ModData gameMode(GameModeDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("description", d.description());
        Map<String, Object> s = new LinkedHashMap<>(), b = new LinkedHashMap<>(), r = new LinkedHashMap<>();
        GameModeDef.Setup u = d.setup();
        any(s, "stars", u.stars());
        any(s, "habitable", u.habitable());
        any(s, "shape", u.shape());
        any(s, "lanes", u.lanes());
        any(s, "hazards", u.hazards());
        any(s, "seed", u.seed());
        any(s, "rivals", u.rivals());
        any(s, "reveal", u.reveal());
        put(s, "species", u.speciesId());
        put(s, "worldgen", u.worldgen());
        put(o, "setup", s);
        put(b, "resources", map(d.start().resources()));
        put(b, "techs", ids(d.start().techs()));
        List<Object> worlds = new ArrayList<>();
        for (GameModeDef.World w : d.start().worlds()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("jumps", w.jumps());
            put(m, "population", w.population());
            put(m, "mine", w.mine());
            put(m, "farm", w.farm());
            if (w.spaceport()) m.put("spaceport", true);
            worlds.add(m);
        }
        put(b, "worlds", worlds);
        put(b, "warships", d.start().warships());
        put(o, "start", b);
        put(r, "modifiers", map(d.rules().modifiers()));
        put(r, "off", new ArrayList<>(d.rules().off()));
        put(r, "lockedTechs", ids(d.rules().lockedTechs()));
        put(r, "only", ids(d.rules().only()));
        if (d.rules().overrides()) r.put("overrides", true);
        put(o, "rules", r);
        put(o, "victory", conditions(d.victory()));
        put(o, "defeat", conditions(d.defeat()));
        if (d.home() != null) o.put("home", home(d.home()));
        return add("gamemodes", d.id(), d, o, RegistryJsonLoader::parseGameMode);
    }

    public ModData worldGen(WorldGenDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("description", d.description());
        put(o, "stars", map(d.stars()));
        put(o, "worlds", map(d.worlds()));
        if (d.planets() != null) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("min", d.planets().min());
            m.put("max", d.planets().max());
            o.put("planets", m);
        }
        o.put("moons", d.moons());
        put(o, "resources", map(d.resources()));
        List<Object> systems = new ArrayList<>();
        for (WorldGenDef.Place p : d.systems()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", p.name());
            put(m, "star", p.star());
            m.put("where", p.where());
            m.put("count", p.count());
            m.put("chance", p.chance());
            put(m, "worlds", RegistryJsonLoader.worldsJson(p.worlds()));
            systems.add(m);
        }
        put(o, "systems", systems);
        put(o, "names", d.names());
        return add("worldgen", d.id(), d, o, RegistryJsonLoader::parseWorldGen);
    }

    public ModData role(RoleDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("description", d.description());
        put(o, "species", ids(d.species()));
        o.put("weight", d.weight());
        put(o, "policy", map(d.policy()));
        put(o, "worlds", map(d.worlds()));
        return add("roles", d.id(), d, o, RegistryJsonLoader::parseRole);
    }

    public ModData civilization(CivilizationDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        put(o, "polity", d.polity());
        put(o, "species", d.speciesId());
        if (d.argbColor() != 0) o.put("color", color(d.argbColor()));
        put(o, "role", d.role());
        Map<String, Object> b = new LinkedHashMap<>(), s = new LinkedHashMap<>();
        put(b, "population", d.start().population());
        b.put("techAge", d.start().techAge());
        put(b, "warships", d.start().warships());
        any(b, "attitude", d.start().attitude());
        o.put("start", b);
        s.put("chance", d.spawn().chance());
        put(s, "day", d.spawn().day());
        put(s, "minStars", d.spawn().minStars());
        s.put("distance", d.spawn().distance());
        if (d.spawn().only()) s.put("only", true);
        o.put("spawn", s);
        return add("civilizations", d.id(), d, o, RegistryJsonLoader::parseCivilization);
    }

    private static Map<String, Object> home(GameModeDef.Home h) {
        Map<String, Object> o = new LinkedHashMap<>(), c = new LinkedHashMap<>(), t = new LinkedHashMap<>(), words = new TreeMap<>();
        o.put("ages", ids(h.ages()));
        o.put("people", h.people());
        o.put("food", h.food());
        o.put("materials", h.materials());
        put(c, "from", h.countries());
        put(c, "least", h.least());
        put(c, "most", h.most());
        put(c, "names", h.names());
        put(o, "countries", c);
        put(t, "count", h.tribes());
        put(t, "names", h.tribeNames());
        put(o, "tribes", t);
        put(o, "zones", h.zones());
        if (h.family() != null) {
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("heirsPerAge", h.family().heirs());
            put(f, "names", new LinkedHashMap<>(h.family().names()));
            o.put("family", f);
        }
        for (Map.Entry<String, Map<String, String>> e : h.words().entrySet()) words.put(e.getKey(), map(e.getValue()));
        put(o, "words", words);
        return o;
    }

    /** an age before space travel */
    public ModData age(AgeDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("description", d.description());
        o.put("from", d.from());
        o.put("to", d.to());
        o.put("minutes", d.minutes());
        put(o, "goals", conditions(d.goals()));
        o.put("sky", color(d.sky()));
        o.put("accent", color(d.accent()));
        return add("ages", d.id(), d, o, RegistryJsonLoader::parseAge);
    }

    /** a government, a belief or another choice of those ages */
    public ModData choice(ChoiceDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("group", d.group());
        o.put("description", d.description());
        put(o, "age", d.age());
        put(o, "lastAge", d.lastAge());
        put(o, "requires", d.requires());
        put(o, "home", map(d.home()));
        put(o, "legacy", map(d.legacy()));
        return add("choices", d.id(), d, o, RegistryJsonLoader::parseChoice);
    }

    /** the look of the mod's technology tree */
    public ModData atlas(AtlasDef d) {
        Map<String, Object> o = start(d.id(), d.name()), places = new TreeMap<>();
        o.put("layout", d.layout());
        List<Object> parts = new ArrayList<>();
        for (AtlasDef.Part p : d.parts()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", p.name());
            put(m, "age", p.age());
            put(m, "techs", ids(p.techs()));
            m.put("top", color(p.top()));
            m.put("bottom", color(p.bottom()));
            m.put("pattern", p.pattern());
            m.put("ink", color(p.ink()));
            m.put("shape", p.shape());
            put(m, "outline", p.outline());
            m.put("fill", color(p.fill()));
            m.put("edge", color(p.edge()));
            m.put("line", p.line());
            m.put("lineColor", color(p.lineColor()));
            if (p.dashed()) m.put("dashed", true);
            List<Object> art = new ArrayList<>();
            for (VisualDef.IconShape s : p.art()) art.add(shape(s));
            put(m, "art", art);
            parts.add(m);
        }
        o.put("parts", parts);
        for (Map.Entry<ModId, AtlasDef.Place> e : d.places().entrySet()) places.put(e.getKey().toString(), List.of(e.getValue().x(), e.getValue().y()));
        put(o, "places", places);
        return add("atlas", d.id(), d, o, RegistryJsonLoader::parseAtlas);
    }

    private static Map<String, Object> shape(VisualDef.IconShape s) {
        Map<String, Object> o = new LinkedHashMap<>();
        List<Double> at = new ArrayList<>(s.points());
        if (s.form() != VisualDef.IconShape.Form.CURVE && s.form() != VisualDef.IconShape.Form.POLYGON) at.add(s.radius());
        o.put(s.form().name().toLowerCase(java.util.Locale.ROOT), at);
        o.put("width", s.width());
        o.put("from", s.from());
        o.put("to", s.to());
        o.put("power", s.power());
        o.put("color", color(s.color()));
        return o;
    }

    public ModData nativePeople(NativeDef d) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("id", d.id());
        o.put("name", d.name());
        o.put("species", d.speciesId());
        any(o, "age", d.age());
        put(o, "population", d.population());
        any(o, "attitude", d.attitude());
        o.put("chance", d.chance());
        put(o, "minStars", d.minStars());
        put(o, "people", d.people());
        return add("natives", d.id(), d, o, RegistryJsonLoader::parseNative);
    }

    /** A custom people definition from {@code data/people/*.json}. */
    public ModData person(PersonDef d) {
        Map<String, Object> o = start(d.id(), d.name());
        o.put("kind", d.kind());
        put(o, "sub", d.sub());
        PersonDef.Body b = d.body();
        if (!b.equals(PersonDef.Body.DEFAULT)) {
            Map<String, Object> bm = new LinkedHashMap<>();
            if (b.tallMin() != PersonDef.Body.DEFAULT.tallMin()) bm.put("tallMin", b.tallMin());
            if (b.tallMax() != PersonDef.Body.DEFAULT.tallMax()) bm.put("tallMax", b.tallMax());
            if (b.wideMin() != PersonDef.Body.DEFAULT.wideMin()) bm.put("wideMin", b.wideMin());
            if (b.wideMax() != PersonDef.Body.DEFAULT.wideMax()) bm.put("wideMax", b.wideMax());
            any(bm, "digitigrade", b.digitigrade());
            any(bm, "scaly", b.scaly());
            any(bm, "eggs", b.eggs());
            any(bm, "shoes", b.shoes());
            any(bm, "extraArms", b.extraArms());
            put(o, "body", bm);
        }
        List<Object> pals = new ArrayList<>();
        for (PersonDef.Palette pal : d.palettes()) pals.add(paletteJson(pal));
        put(o, "palettes", pals);
        Map<String, Object> clothes = new TreeMap<>();
        for (Map.Entry<String, PersonDef.Outfit> e : d.clothes().entrySet()) {
            PersonDef.Outfit f = e.getValue();
            Map<String, Object> fm = new LinkedHashMap<>();
            put(fm, "tops", f.tops());
            put(fm, "bottoms", f.bottoms());
            put(fm, "extras", f.extras());
            put(fm, "items", f.items());
            put(fm, "hats", f.hats());
            put(fm, "colors", hexColors(f.colors()));
            put(fm, "trimColors", hexColors(f.trimColors()));
            clothes.put(e.getKey(), fm);
        }
        put(o, "clothes", clothes);
        List<Object> variants = new ArrayList<>();
        for (PersonDef.Variant v : d.variants()) {
            Map<String, Object> vm = new LinkedHashMap<>();
            vm.put("id", v.id());
            vm.put("name", v.name());
            List<Object> options = new ArrayList<>();
            for (PersonDef.Option x : v.options()) {
                Map<String, Object> xm = new LinkedHashMap<>();
                xm.put("id", x.id());
                xm.put("name", x.name());
                if (x.weight() != 1) xm.put("weight", x.weight());
                options.add(xm);
            }
            vm.put("options", options);
            variants.add(vm);
        }
        put(o, "variants", variants);
        put(o, "parts", personPartsJson(d.parts()));
        List<Object> named = new ArrayList<>();
        for (PersonDef.Named n : d.named()) {
            Map<String, Object> nm = new LinkedHashMap<>();
            nm.put("name", n.name());
            if (n.oneIn() != 0) nm.put("oneIn", n.oneIn());
            put(nm, "look", n.look());
            if (n.palette() != null) nm.put("palette", paletteJson(n.palette()));
            put(nm, "extraParts", personPartsJson(n.extraParts()));
            named.add(nm);
        }
        put(o, "named", named);
        return add("people", d.id(), d, o, RegistryJsonLoader::parsePerson);
    }

    private static Map<String, Object> paletteJson(PersonDef.Palette p) {
        Map<String, Object> m = new LinkedHashMap<>();
        if (p.skin() != 0) m.put("skin", color(p.skin()));
        if (p.belly() != 0) m.put("belly", color(p.belly()));
        if (p.mark() != 0) m.put("mark", color(p.mark()));
        if (p.hair() != 0) m.put("hair", color(p.hair()));
        if (p.eye() != 0) m.put("eye", color(p.eye()));
        if (p.glow() != 0) m.put("glow", color(p.glow()));
        return m;
    }

    private static List<String> hexColors(List<Integer> list) {
        List<String> out = new ArrayList<>(list.size());
        for (int c : list) out.add(color(c));
        return out;
    }

    private static List<Object> personPartsJson(List<PersonDef.Part> parts) {
        List<Object> out = new ArrayList<>(parts.size());
        for (PersonDef.Part pt : parts) {
            Map<String, Object> pm = new LinkedHashMap<>();
            pm.put("slot", pt.slot());
            put(pm, "variant", pt.variant());
            if (pt.replace()) pm.put("replace", true);
            if (!"always".equals(pt.detail())) pm.put("detail", pt.detail());
            if (pt.sway() != 0.0) pm.put("sway", pt.sway());
            List<Object> shapes = new ArrayList<>(pt.shapes().size());
            for (PersonDef.Shape s : pt.shapes()) {
                Map<String, Object> sm = new LinkedHashMap<>();
                sm.put(s.form().name().toLowerCase(java.util.Locale.ROOT), s.points());
                if (s.width() != 0.25) sm.put("width", s.width());
                if (s.from() != 0.0) sm.put("from", s.from());
                if (s.sweep() != 180.0) sm.put("sweep", s.sweep());
                if (s.alpha() != 1.0) sm.put("alpha", s.alpha());
                if (!"skin".equals(s.color())) sm.put("color", s.color());
                if (s.unlit()) sm.put("unlit", true);
                shapes.add(sm);
            }
            pm.put("shapes", shapes);
            out.add(pm);
        }
        return out;
    }

    public ModData quest(QuestDef d) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("id", d.id());
        o.put("title", d.title());
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("day", d.start().day());
        s.put("chance", d.start().chance());
        put(s, "conditions", conditions(d.start().conditions()));
        put(s, "after", ids(d.start().after()));
        put(s, "repeatEvery", d.start().repeatEvery());
        o.put("start", s);
        List<Object> stages = new ArrayList<>();
        for (QuestDef.Stage g : d.stages()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", g.id());
            m.put("text", g.text());
            put(m, "goals", conditions(g.goals()));
            List<Object> choices = new ArrayList<>();
            for (QuestDef.Choice c : g.choices()) {
                Map<String, Object> x = new LinkedHashMap<>();
                x.put("label", c.label());
                put(x, "effects", effects(c.effects()));
                put(x, "next", c.next());
                choices.add(x);
            }
            put(m, "choices", choices);
            put(m, "days", g.days());
            put(m, "begin", effects(g.begin()));
            put(m, "effects", effects(g.effects()));
            put(m, "next", g.next());
            put(m, "late", effects(g.late()));
            put(m, "onLate", g.onLate());
            stages.add(m);
        }
        o.put("stages", stages);
        return add("quests", d.id(), d, o, RegistryJsonLoader::parseQuest);
    }

    private static Map<String, Object> start(ModId id, String name) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("id", id);
        o.put("name", name);
        return o;
    }

    private static List<Object> conditions(List<GameModeDef.Condition> in) {
        List<Object> out = new ArrayList<>();
        for (GameModeDef.Condition c : in) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("type", c.type());
            put(m, "amount", c.amount());
            put(m, "target", c.target());
            out.add(m);
        }
        return out;
    }

    private static List<Object> effects(List<Effect> in) {
        List<Object> out = new ArrayList<>();
        for (Effect e : in) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("type", e.type());
            put(m, "target", e.target());
            put(m, "amount", e.amount());
            put(m, "key", e.key());
            put(m, "text", e.text());
            out.add(m);
        }
        return out;
    }

    private static void any(Map<String, Object> o, String key, Object v) { if (v != null) o.put(key, v); }

    /** leaves out what the game takes for granted: nothing, 0 and what is empty */
    private static void put(Map<String, Object> o, String key, Object v) {
        if (v == null || v instanceof Number n && n.doubleValue() == 0 || v instanceof Collection<?> c && c.isEmpty() || v instanceof Map<?, ?> m && m.isEmpty()) return;
        o.put(key, v);
    }

    private static List<String> ids(List<ModId> in) {
        List<String> out = new ArrayList<>();
        for (ModId id : in) out.add(id.toString());
        return out;
    }

    /** in order of name, so the file is the same each time */
    private static Map<String, Object> map(Map<?, ?> in) {
        Map<String, Object> out = new TreeMap<>();
        for (Map.Entry<?, ?> e : in.entrySet()) out.put(e.getKey().toString(), e.getValue());
        return out;
    }

    private static String color(int argb) {
        String s = Integer.toHexString(argb).toUpperCase(java.util.Locale.ROOT);
        return "#" + "00000000".substring(s.length()) + s;
    }
}
