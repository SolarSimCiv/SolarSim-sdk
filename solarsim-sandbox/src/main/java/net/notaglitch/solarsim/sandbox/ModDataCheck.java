package net.notaglitch.solarsim.sandbox;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.json.ModJson;
import net.notaglitch.solarsim.api.registry.CraftDef;
import net.notaglitch.solarsim.api.registry.GameModeDef;
import net.notaglitch.solarsim.api.registry.NativeDef;
import net.notaglitch.solarsim.api.registry.RegistryJsonLoader;
import net.notaglitch.solarsim.api.registry.SpeciesDef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * Reads a mod's {@code data/} files as the game would, before anyone plays it: the build tool and the site's upload check use it.
 * Visuals and overrides have checks of their own.
 */
public final class ModDataCheck {
    private static final Map<String, BiFunction<String, String, Object>> KINDS = new HashMap<>();
    static {
        KINDS.put("resources", RegistryJsonLoader::parseResource);
        KINDS.put("techs", RegistryJsonLoader::parseTech);
        KINDS.put("craft", RegistryJsonLoader::parseCraft);
        KINDS.put("buildings", ModDataCheck::building);
        KINDS.put("species", RegistryJsonLoader::parseSpecies);
        KINDS.put("events", RegistryJsonLoader::parseRandomEvent);
        KINDS.put("lore", RegistryJsonLoader::parseLore);
        KINDS.put("rules", RegistryJsonLoader::parseRule);
        KINDS.put("gamemodes", RegistryJsonLoader::parseGameMode);
        KINDS.put("worldgen", RegistryJsonLoader::parseWorldGen);
        KINDS.put("roles", RegistryJsonLoader::parseRole);
        KINDS.put("civilizations", RegistryJsonLoader::parseCivilization);
        KINDS.put("natives", RegistryJsonLoader::parseNative);
        KINDS.put("quests", RegistryJsonLoader::parseQuest);
        KINDS.put("ages", RegistryJsonLoader::parseAge);
        KINDS.put("choices", RegistryJsonLoader::parseChoice);
        KINDS.put("people", RegistryJsonLoader::parsePerson);
        KINDS.put("atlas", RegistryJsonLoader::parseAtlas);
        KINDS.put("research", RegistryJsonLoader::parseResearchGalaxy);
    }

    private ModDataCheck() {}

    /** Whether {@link #problems} reads the file with this path in the archive. */
    public static boolean reads(String path) {
        String[] at = path.split("/");
        return at.length > 2 && at[0].equals("data") && path.endsWith(".json") && KINDS.containsKey(at[1]);
    }

    /**
     * @param files the text of each file by its path in the archive; those {@link #reads} doesn't know are left alone
     * @return one line for each mistake, with the file it is in; none if the game can use them all
     */
    public static List<String> problems(Map<String, String> files, String modId) {
        List<String> out = new ArrayList<>();
        Map<String, Object> read = new java.util.TreeMap<>();
        for (Map.Entry<String, String> f : files.entrySet()) if (reads(f.getKey())) try {
            read.put(f.getKey(), KINDS.get(f.getKey().split("/")[1]).apply(f.getValue(), modId));
        } catch (RuntimeException e) {
            out.add(f.getKey() + ": " + (e.getMessage() == null ? "can't be read" : e.getMessage()));
        }
        if (!out.isEmpty()) return out; // what is missing below might be in those
        Set<ModId> people = new HashSet<>(), ages = new HashSet<>();
        for (Object o : read.values()) {
            if (o instanceof net.notaglitch.solarsim.api.registry.PersonDef) people.add(((net.notaglitch.solarsim.api.registry.PersonDef) o).id());
            if (o instanceof net.notaglitch.solarsim.api.registry.AgeDef) ages.add(((net.notaglitch.solarsim.api.registry.AgeDef) o).id());
        }
        for (Map.Entry<String, Object> e : read.entrySet()) {
            Object o = e.getValue();
            ModId look = o instanceof SpeciesDef ? ((SpeciesDef) o).people() : o instanceof NativeDef ? ((NativeDef) o).people() : null;
            if (missing(look, people, modId)) out.add(e.getKey() + ": there is no people " + look + " in data/people");
            GameModeDef.Home h = o instanceof GameModeDef ? ((GameModeDef) o).home() : null;
            if (h != null) for (ModId a : h.ages()) if (missing(a, ages, modId)) out.add(e.getKey() + ": there is no age " + a + " in data/ages");
        }
        return out;
    }

    /** only what should be in this mod: another mod's may come with that mod */
    private static boolean missing(ModId id, Set<ModId> all, String modId) { return id != null && modId.equals(id.namespace()) && !all.contains(id); }

    private static Object building(String json, String modId) {
        Map<String, Object> o = ModJson.parseObject(json);
        CraftDef c = RegistryJsonLoader.parseCraft(json, modId); // it reads like a craft that stays on the ground
        double max = ModJson.getDouble(o, "maxLevel", 1);
        if (!(max >= 1 && max <= 20) || max != Math.rint(max)) throw new IllegalArgumentException("maxLevel must be a whole number from 1 to 20");
        RegistryJsonLoader.parseMapRules(o, modId);
        return c;
    }
}
