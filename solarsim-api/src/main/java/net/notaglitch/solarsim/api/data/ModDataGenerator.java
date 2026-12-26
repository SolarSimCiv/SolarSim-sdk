package net.notaglitch.solarsim.api.data;

/**
 * Writes a mod's files when the mod is built, as data generators do for Fabric and NeoForge. It is Java that never ships:
 * what every platform gets are the JSON files, scripts and texts it wrote. It lives in {@code src/datagen/java}, needs a
 * constructor without parameters, and is named in {@code solarsim { dataGenerator.set("...") }}.
 */
public interface ModDataGenerator {
    void generate(ModData out);
}
