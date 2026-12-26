package net.notaglitch.solarsim.api;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * What a platform can do for a mod. A mod that can't do without something names it in {@code mod.json}'s
 * {@code capabilities}; a platform that lacks it then refuses the mod and says why, rather than running part of it.
 * What a mod can do without is better asked for in the game: {@code supports("screens")} in a script.
 */
public enum ModCapability {
    /** {@code data/**}{@code /*.json}: content, rules, quests, civilizations, game modes and overrides */
    DATA("JSON content", true, true),
    /** pictures, sounds, models and translations */
    ASSETS("pictures and sounds", true, true),
    /** {@code scripts/*.solar} */
    SCRIPTS("scripts", true, true),
    /** scripts that take ten times as many steps: more than a Wii or Vita can keep up with */
    HEAVY_SCRIPTS("scripts that need a fast processor", true, false),
    /** an entrypoint in Java */
    JAVA("Java code", false, false),
    /** screens, panels and displays made by a mod */
    SCREENS("screens of its own", true, false),
    /** chat and console commands */
    COMMANDS("commands", false, false),
    /** packets of a mod's own */
    NETWORK("network messages of its own", false, false),
    /** code that changes a galaxy while it is made */
    WORLD_GENERATOR_CODE("Java code that makes galaxies", false, false);

    private final String about;
    private final boolean appleAndXbox, homebrew;

    ModCapability(String about, boolean appleAndXbox, boolean homebrew) {
        this.about = about;
        this.appleAndXbox = appleAndXbox;
        this.homebrew = homebrew;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    /** what it is, to put after "needs" */
    public String about() { return about; }

    public boolean on(ModPlatform p) {
        switch (p) {
            case ANDROID: case DESKTOP: return true;
            case SERVER: return this != SCREENS;
            case IOS: case TVOS: case XBOX: return appleAndXbox;
            default: return homebrew;
        }
    }

    /** null for one this version doesn't know */
    public static ModCapability find(String id) {
        for (ModCapability c : values()) if (c.id().equals(id)) return c;
        return null;
    }

    public static boolean supports(ModPlatform p, String id) {
        ModCapability c = find(id);
        return c != null && c.on(p);
    }

    /**
     * What of these the platform lacks, in words for the player. Empty when the mod can run. A dedicated server shows
     * no screens, but doesn't refuse a mod that has some: its players see them.
     */
    public static List<String> missing(Collection<String> wanted, ModPlatform p) {
        List<String> out = new ArrayList<>();
        for (String id : wanted) {
            ModCapability c = find(id);
            if (c == null) out.add("\"" + id + "\", which this version doesn't know");
            else if (!c.on(p) && !(p == ModPlatform.SERVER && c == SCREENS)) out.add(c.about);
        }
        return out;
    }
}
