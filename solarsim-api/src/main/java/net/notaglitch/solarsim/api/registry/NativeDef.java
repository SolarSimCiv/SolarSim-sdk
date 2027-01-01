package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

/**
 * A people without space travel, with a name and a start of its own, from {@code data/natives/*.json}. New galaxies that
 * have native peoples may place it on a world that suits its species.
 *
 * @param name       its people, as in "the Velari"
 * @param speciesId  one of the game's species, or any mod's
 * @param age        0, the Stone Age, to just below 8, the end of the Modern Age; or null to leave it to chance
 * @param population millions, or 0 for as many as its age can feed
 * @param attitude   what they think of the player, -100 to 100, or null to leave it to chance
 * @param chance     how likely it is to be in a galaxy, 0 to 1
 * @param minStars   not in galaxies with fewer stars
 * @param people     optional appearance id from {@code data/people/*.json}, or null for the species' default look
 */
public record NativeDef(ModId id, String name, ModId speciesId, Double age, double population, Double attitude, double chance, int minStars, ModId people) {
    /** the ages, in order */
    public static final java.util.List<String> AGES = java.util.List.of("stone", "copper", "bronze", "iron", "ancient", "medieval", "early_modern", "modern");

    /** A native people using its species' default look. */
    public NativeDef(ModId id, String name, ModId speciesId, Double age, double population, Double attitude, double chance, int minStars) {
        this(id, name, speciesId, age, population, attitude, chance, minStars, null);
    }

    public NativeDef {
        if (id == null) throw new IllegalArgumentException("A native people needs an id");
        WorldGenDef.label(name);
        if (speciesId == null) throw new IllegalArgumentException("A native people needs a species: " + id);
        if (age != null) WorldGenDef.range(age, 0, 7.99, "age");
        WorldGenDef.range(population, 0, 1e6, "population");
        if (attitude != null) WorldGenDef.range(attitude, -100, 100, "attitude");
        WorldGenDef.range(chance, 0, 1, "chance");
        WorldGenDef.range(minStars, 0, 2000, "minStars");
    }
}
