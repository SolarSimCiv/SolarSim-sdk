package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

/** Canonical built-in SolarSim IDs pre-registered in {@link ContentRegistries}. */
public final class VanillaIds {
    public static final String NAMESPACE = "solarsim";

    // Resources (matching Civ.CR..Civ.SCI)
    public static final ModId RES_CREDITS = ModId.of(NAMESPACE, "credits");
    public static final ModId RES_FOOD = ModId.of(NAMESPACE, "food");
    public static final ModId RES_STRUCTURALS = ModId.of(NAMESPACE, "structurals");
    public static final ModId RES_VOLATILES = ModId.of(NAMESPACE, "volatiles");
    public static final ModId RES_EXOTICS = ModId.of(NAMESPACE, "exotics");
    public static final ModId RES_SCIENCE = ModId.of(NAMESPACE, "science");

    // Species (matching Civ.SP_AQUATIC..SP_ROBOTIC)
    public static final ModId SP_AQUATIC = ModId.of(NAMESPACE, "aquatic");
    public static final ModId SP_TERRESTRIAL = ModId.of(NAMESPACE, "terrestrial");
    public static final ModId SP_ROBOTIC = ModId.of(NAMESPACE, "robotic");

    // Craft kinds (matching Civ.K_STATION..K_DEFENSE)
    public static final ModId CRAFT_STATION = ModId.of(NAMESPACE, "station");
    public static final ModId CRAFT_SURVEY = ModId.of(NAMESPACE, "survey");
    public static final ModId CRAFT_LAB = ModId.of(NAMESPACE, "lab");
    public static final ModId CRAFT_RELAY = ModId.of(NAMESPACE, "relay");
    public static final ModId CRAFT_HARVEST = ModId.of(NAMESPACE, "harvester");
    public static final ModId CRAFT_MIRROR = ModId.of(NAMESPACE, "solar_mirror");
    public static final ModId CRAFT_RING = ModId.of(NAMESPACE, "ring_habitat");
    public static final ModId CRAFT_TERRA = ModId.of(NAMESPACE, "terraformer");
    public static final ModId CRAFT_DYSON = ModId.of(NAMESPACE, "dyson_collector");
    public static final ModId CRAFT_GATE = ModId.of(NAMESPACE, "ascension_gate");
    public static final ModId CRAFT_STARSHIP = ModId.of(NAMESPACE, "starship");
    public static final ModId CRAFT_STARBASE = ModId.of(NAMESPACE, "starbase");
    public static final ModId CRAFT_DEFENSE = ModId.of(NAMESPACE, "defense_platform");

    private VanillaIds() {}

    public static ModId resourceByIndex(int index) {
        return switch (index) {
            case 0 -> RES_CREDITS;
            case 1 -> RES_FOOD;
            case 2 -> RES_STRUCTURALS;
            case 3 -> RES_VOLATILES;
            case 4 -> RES_EXOTICS;
            case 5 -> RES_SCIENCE;
            default -> null;
        };
    }

    public static int resourceIndex(ModId id) {
        if (RES_CREDITS.equals(id)) return 0;
        if (RES_FOOD.equals(id)) return 1;
        if (RES_STRUCTURALS.equals(id)) return 2;
        if (RES_VOLATILES.equals(id)) return 3;
        if (RES_EXOTICS.equals(id)) return 4;
        if (RES_SCIENCE.equals(id)) return 5;
        return -1;
    }

    public static ModId speciesByIndex(int index) {
        return switch (index) {
            case 0 -> SP_AQUATIC;
            case 1 -> SP_TERRESTRIAL;
            case 2 -> SP_ROBOTIC;
            default -> SP_TERRESTRIAL;
        };
    }

    public static int speciesIndex(ModId id) {
        if (SP_AQUATIC.equals(id)) return 0;
        if (SP_TERRESTRIAL.equals(id)) return 1;
        if (SP_ROBOTIC.equals(id)) return 2;
        return -1;
    }
}
