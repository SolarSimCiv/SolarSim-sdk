package net.notaglitch.solarsim.api.registry;

/** Container for all extensible SolarSim game content registries. */
public interface ContentRegistries {
    Registry<ResourceTypeDef> resources();
    Registry<TechDef> techs();
    Registry<CraftDef> craft();
    Registry<SpeciesDef> species();
    Registry<RandomEventDef> events();
    Registry<LoreDef> lore();
    Registry<RuleDef> rules();
    /** Ways to start and play a galaxy, chosen when it's created. Also loaded from {@code data/gamemodes/*.json}. */
    default Registry<GameModeDef> gameModes() { throw new UnsupportedOperationException("Needs a newer game"); }
}
