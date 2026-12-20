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
        return new ResourceTypeDef(
                id,
                ModJson.getString(o, "name", id.path()),
                ModJson.getString(o, "shortCode", id.path().substring(0, Math.min(4, id.path().length())).toUpperCase()),
                color,
                ModJson.getString(o, "icon", null),
                ModJson.getDouble(o, "startingAmount", 0.0),
                ModJson.getDouble(o, "tradeValue", 1.0),
                ModJson.getBoolean(o, "hudVisible", true),
                ModJson.getDouble(o, "defaultDailyPerColony", 0.0)
        );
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
                ModJson.getString(o, "icon", null)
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
                accent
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
                        tech
                ));
            }
        }
        return new RandomEventDef(
                id,
                ModJson.getString(o, "title", id.path()),
                ModJson.getString(o, "body", ""),
                ModJson.getDouble(o, "weight", 1.0),
                ModJson.getInt(o, "minDay", 0),
                choices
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
